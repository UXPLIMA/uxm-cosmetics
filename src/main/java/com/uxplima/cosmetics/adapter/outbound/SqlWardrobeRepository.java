package com.uxplima.cosmetics.adapter.outbound;

import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.uxmlib.storage.sql.Database;
import com.uxplima.uxmlib.storage.sync.DataSynchronizer;
import org.slf4j.Logger;

public final class SqlWardrobeRepository implements WardrobeRepository, Listener {

    private final String selectOwnedSql;
    private final String selectEquippedSql;
    private final String deleteOwnedSql;
    private final String deleteEquippedSql;
    private final String insertOwnedSql;
    private final String insertEquippedSql;

    private final Database database;
    private final Logger logger;
    private final Map<UUID, Wardrobe> online = new ConcurrentHashMap<>();
    private final DataSynchronizer sync;
    private volatile Consumer<UUID> changedElsewhere = player -> {};

    private final ReentrantLock[] stripes = newStripes(64);

    static final String CHANNEL = "uxmcosmetics:wardrobe";

    public SqlWardrobeRepository(
            Database database, String equippedTable, String ownedTable, Logger logger, DataSynchronizer sync) {
        this.sync = Objects.requireNonNull(sync, "sync");
        Objects.requireNonNull(equippedTable, "equippedTable");
        this.selectEquippedSql = "SELECT category, cosmetic FROM " + equippedTable + " WHERE player_id = ?";
        this.deleteEquippedSql = "DELETE FROM " + equippedTable + " WHERE player_id = ?";
        this.insertEquippedSql = "INSERT INTO " + equippedTable + " (player_id, category, cosmetic) VALUES (?, ?, ?)";
        Objects.requireNonNull(ownedTable, "ownedTable");
        this.selectOwnedSql = "SELECT cosmetic FROM " + ownedTable + " WHERE player_id = ?";
        this.deleteOwnedSql = "DELETE FROM " + ownedTable + " WHERE player_id = ?";
        this.insertOwnedSql = "INSERT INTO " + ownedTable + " (player_id, cosmetic) VALUES (?, ?)";
        this.database = Objects.requireNonNull(database, "database");
        this.logger = Objects.requireNonNull(logger, "logger");
        sync.subscribe(CHANNEL, this::heard);
    }

    @Override
    public Wardrobe of(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        return online.getOrDefault(owner, Wardrobe.empty(owner));
    }

    @Override
    public Wardrobe forUpdate(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        Wardrobe cached = online.get(owner);
        return cached != null ? cached : load(owner);
    }

    @Override
    public Wardrobe load(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        String key = owner.toString();
        return database.transaction(sql -> {
            Set<CosmeticId> owned = new LinkedHashSet<>();
            for (String id : sql.query(
                    selectOwnedSql, statement -> statement.setString(1, key), row -> row.getString("cosmetic"))) {
                readId(owner, id).ifPresent(owned::add);
            }

            Map<Category, CosmeticId> equipped = new EnumMap<>(Category.class);
            List<String[]> rows = sql.query(selectEquippedSql, statement -> statement.setString(1, key), row ->
                    new String[] {row.getString("category"), row.getString("cosmetic")});
            for (String[] row : rows) {
                Category category = Category.byId(row[0]).orElse(null);
                if (category == null) {
                    continue;
                }
                readId(owner, row[1]).ifPresent(id -> equipped.put(category, id));
            }
            return new Wardrobe(owner, owned, equipped);
        });
    }

    @Override
    public void save(Wardrobe wardrobe) {
        Objects.requireNonNull(wardrobe, "wardrobe");
        String key = wardrobe.owner().toString();

        database.inTransaction(sql -> {
            sql.update(deleteOwnedSql, statement -> statement.setString(1, key));
            sql.update(deleteEquippedSql, statement -> statement.setString(1, key));
            for (CosmeticId id : wardrobe.owned()) {
                sql.update(insertOwnedSql, statement -> {
                    statement.setString(1, key);
                    statement.setString(2, id.value());
                });
            }
            for (Map.Entry<Category, CosmeticId> entry : wardrobe.equipped().entrySet()) {
                sql.update(insertEquippedSql, statement -> {
                    statement.setString(1, key);
                    statement.setString(2, entry.getKey().id());
                    statement.setString(3, entry.getValue().value());
                });
            }
        });

        online.computeIfPresent(wardrobe.owner(), (owner, previous) -> wardrobe);
        tell(wardrobe.owner());
    }

    @Override
    public <T> T exclusively(UUID owner, Supplier<T> change) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(change, "change");
        ReentrantLock lock = stripes[Math.floorMod(owner.hashCode(), stripes.length)];
        lock.lock();
        try {
            return change.get();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void unload(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        online.remove(owner);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPreLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) {
            return;
        }
        UUID player = event.getUniqueId();
        try {
            online.put(player, load(player));
        } catch (RuntimeException readFailed) {
            logger.warn("Cannot read the wardrobe of {}; they start with nothing", player, readFailed);
        }
    }

    private Optional<CosmeticId> readId(UUID owner, String stored) {
        try {
            return Optional.of(new CosmeticId(stored));
        } catch (IllegalArgumentException unreadable) {
            logger.warn("Dropping the unreadable cosmetic id {} owned by {}", stored, owner);
            return Optional.empty();
        }
    }

    private void tell(UUID owner) {
        try {
            sync.publish(CHANNEL, owner.toString());
        } catch (RuntimeException notTold) {
            logger.warn("Cannot tell the network that the wardrobe of {} changed", owner, notTold);
        }
    }

    private void heard(String message) {
        UUID owner = UUID.fromString(message);
        if (!online.containsKey(owner)) {
            return;
        }
        exclusively(owner, () -> {
            var fresh = load(owner);
            return online.computeIfPresent(owner, (ignored, held) -> fresh);
        });
        changedElsewhere.accept(owner);
    }

    public void whenChangedElsewhere(Consumer<UUID> changed) {
        this.changedElsewhere = Objects.requireNonNull(changed, "changed");
    }

    private static ReentrantLock[] newStripes(int count) {
        ReentrantLock[] locks = new ReentrantLock[count];
        for (int i = 0; i < count; i++) {
            locks[i] = new ReentrantLock();
        }
        return locks;
    }
}
