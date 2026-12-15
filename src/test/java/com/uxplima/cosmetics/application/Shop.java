package com.uxplima.cosmetics.application;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

import com.uxplima.cosmetics.application.port.CosmeticPermissions;
import com.uxplima.cosmetics.application.port.Economy;
import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Money;
import com.uxplima.cosmetics.domain.Rarity;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.cosmetics.domain.shape.WornSlot;

final class Shop implements WardrobeRepository, Economy, CosmeticPermissions {

    final Map<UUID, Wardrobe> wardrobes = new HashMap<>();
    final Map<UUID, Double> balances = new HashMap<>();
    final Set<String> granted = new HashSet<>();
    boolean economyUp = true;
    boolean failNextSave;

    static Cosmetic hat(String id, double price) {
        return new Cosmetic(
                new CosmeticId(id),
                Category.HAT,
                id,
                "",
                ItemSpec.of("DIAMOND_HELMET"),
                Rarity.RARE,
                new Money(price),
                "uxmcosmetics.cosmetic." + id,
                new CosmeticShape.Worn(Map.of(WornSlot.HEAD, ItemSpec.of("DIAMOND_HELMET"))));
    }

    double coins(UUID player) {
        return balances.getOrDefault(player, 0d);
    }

    @Override
    public Wardrobe of(UUID owner) {
        return wardrobes.getOrDefault(owner, Wardrobe.empty(owner));
    }

    @Override
    public Wardrobe load(UUID owner) {
        return of(owner);
    }

    @Override
    public Wardrobe forUpdate(UUID owner) {
        return of(owner);
    }

    @Override
    public void save(Wardrobe wardrobe) {
        if (failNextSave) {
            failNextSave = false;
            throw new IllegalStateException("the database is gone");
        }
        wardrobes.put(wardrobe.owner(), wardrobe);
    }

    @Override
    public <T> T exclusively(UUID owner, Supplier<T> change) {
        return change.get();
    }

    @Override
    public void unload(UUID owner) {}

    @Override
    public boolean isAvailable() {
        return economyUp;
    }

    @Override
    public Money balance(UUID player) {
        return new Money(coins(player));
    }

    @Override
    public boolean withdraw(UUID player, Money amount) {
        if (coins(player) < amount.amount()) {
            return false;
        }
        balances.put(player, coins(player) - amount.amount());
        return true;
    }

    @Override
    public boolean deposit(UUID player, Money amount) {
        balances.put(player, coins(player) + amount.amount());
        return true;
    }

    @Override
    public String format(Money amount) {
        return Double.toString(amount.amount());
    }

    @Override
    public boolean mayUse(UUID player, Cosmetic cosmetic) {
        return granted.contains(cosmetic.permission());
    }

    @Override
    public boolean mayOpen(UUID player, MysteryBox box) {
        return granted.contains(box.permission());
    }
}
