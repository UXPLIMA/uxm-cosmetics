package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

import com.uxplima.cosmetics.application.port.WornItems;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.cosmetics.domain.shape.WornSlot;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.slf4j.Logger;

public final class BukkitWornItems implements WornItems, PlayerFrame {

    private record Replaced(ItemStack placed, ItemStack previous, boolean rainbow) {}

    private final Server server;
    private final Scheduler scheduler;
    private final Duration tick;
    private final Logger logger;
    private final Map<UUID, Map<Category, Map<WornSlot, Replaced>>> worn = new ConcurrentHashMap<>();

    public BukkitWornItems(Server server, Scheduler scheduler, Duration tick, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.tick = Objects.requireNonNull(tick, "tick");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public void wear(UUID owner, Category category, CosmeticShape.Worn shape) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(shape, "shape");

        Player player = server.getPlayer(owner);
        if (player == null) {
            return;
        }
        scheduler.entity(player, () -> {
            takeOffNow(player, category);
            Map<WornSlot, Replaced> replaced = new EnumMap<>(WornSlot.class);
            EntityEquipment equipment = player.getEquipment();

            for (Map.Entry<WornSlot, ItemSpec> piece : shape.pieces().entrySet()) {
                ItemStack built;
                try {
                    built = CosmeticItems.marked(ItemSpecs.build(piece.getValue()), category.id());
                } catch (IllegalArgumentException unusable) {
                    logger.warn("Cannot build the {} of {}: {}", category.id(), owner, unusable.getMessage());
                    continue;
                }
                ItemStack before = read(equipment, piece.getKey());
                write(equipment, piece.getKey(), built);
                replaced.put(
                        piece.getKey(),
                        new Replaced(
                                built,
                                before,
                                piece.getValue().rainbow() && piece.getValue().isDyeable()));
            }
            if (!replaced.isEmpty()) {
                worn.computeIfAbsent(owner, key -> new ConcurrentHashMap<>()).put(category, replaced);
            }
        });
    }

    @Override
    public void takeOff(UUID owner, Category category) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");
        Player player = server.getPlayer(owner);
        if (player == null) {
            forget(owner, category);
            return;
        }
        scheduler.entity(player, () -> takeOffNow(player, category));
    }

    @Override
    public void takeOffAll(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        Map<Category, Map<WornSlot, Replaced>> byCategory = worn.get(owner);
        if (byCategory == null) {
            return;
        }
        for (Category category : Map.copyOf(byCategory).keySet()) {
            takeOff(owner, category);
        }
        worn.remove(owner);
    }

    private void takeOffNow(Player player, Category category) {
        UUID owner = player.getUniqueId();
        Map<Category, Map<WornSlot, Replaced>> byCategory = worn.get(owner);
        if (byCategory == null) {
            return;
        }
        Map<WornSlot, Replaced> replaced = byCategory.remove(category);
        if (byCategory.isEmpty()) {
            worn.remove(owner);
        }
        if (replaced == null) {
            return;
        }

        EntityEquipment equipment = player.getEquipment();
        for (Map.Entry<WornSlot, Replaced> entry : replaced.entrySet()) {
            ItemStack current = read(equipment, entry.getKey());
            if (current.isSimilar(entry.getValue().placed())) {
                write(equipment, entry.getKey(), entry.getValue().previous());
            }
        }
    }

    private void forget(UUID owner, Category category) {
        Map<Category, Map<WornSlot, Replaced>> byCategory = worn.get(owner);
        if (byCategory == null) {
            return;
        }
        byCategory.remove(category);
        if (byCategory.isEmpty()) {
            worn.remove(owner);
        }
    }

    @Override
    public Set<UUID> activePlayers() {
        Set<UUID> painted = new HashSet<>();
        for (Map.Entry<UUID, Map<Category, Map<WornSlot, Replaced>>> owner : worn.entrySet()) {
            for (Map<WornSlot, Replaced> slots : owner.getValue().values()) {
                if (slots.values().stream().anyMatch(Replaced::rainbow)) {
                    painted.add(owner.getKey());
                    break;
                }
            }
        }
        return painted;
    }

    @Override
    public void render(Player player, long frame) {
        Map<Category, Map<WornSlot, Replaced>> byCategory = worn.get(player.getUniqueId());
        if (byCategory == null) {
            return;
        }
        EntityEquipment equipment = player.getEquipment();
        for (Map<WornSlot, Replaced> slots : byCategory.values()) {
            for (Map.Entry<WornSlot, Replaced> entry : slots.entrySet()) {
                Replaced piece = entry.getValue();
                if (!piece.rainbow()) {
                    continue;
                }
                ItemStack current = read(equipment, entry.getKey());
                if (!current.isSimilar(piece.placed())) {
                    continue;
                }
                ItemStack painted = ItemSpecs.tinted(piece.placed(), RainbowTint.at(frame, tick, down(entry.getKey())));
                write(equipment, entry.getKey(), painted);
                entry.setValue(new Replaced(painted, piece.previous(), true));
            }
        }
    }

    private static double down(WornSlot slot) {
        return switch (slot) {
            case HEAD -> 0d;
            case CHEST -> 0.1d;
            case LEGS -> 0.2d;
            case FEET -> 0.3d;
            case OFF_HAND -> 0.15d;
        };
    }

    private static ItemStack read(EntityEquipment equipment, WornSlot slot) {
        ItemStack found =
                switch (slot) {
                    case HEAD -> equipment.getHelmet();
                    case CHEST -> equipment.getChestplate();
                    case LEGS -> equipment.getLeggings();
                    case FEET -> equipment.getBoots();
                    case OFF_HAND -> equipment.getItemInOffHand();
                };
        return found == null ? new ItemStack(Material.AIR) : found;
    }

    private static void write(EntityEquipment equipment, WornSlot slot, ItemStack item) {
        switch (slot) {
            case HEAD -> equipment.setHelmet(item);
            case CHEST -> equipment.setChestplate(item);
            case LEGS -> equipment.setLeggings(item);
            case FEET -> equipment.setBoots(item);
            case OFF_HAND -> equipment.setItemInOffHand(item);
        }
    }
}
