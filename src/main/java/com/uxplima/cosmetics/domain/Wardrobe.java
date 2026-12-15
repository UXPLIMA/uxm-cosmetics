package com.uxplima.cosmetics.domain;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public final class Wardrobe {

    private final UUID owner;
    private final Set<CosmeticId> owned;
    private final Map<Category, CosmeticId> equipped;

    public Wardrobe(UUID owner, Set<CosmeticId> owned, Map<Category, CosmeticId> equipped) {
        this.owner = Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(owned, "owned");
        Objects.requireNonNull(equipped, "equipped");
        this.owned = Collections.unmodifiableSet(new LinkedHashSet<>(owned));
        EnumMap<Category, CosmeticId> worn = new EnumMap<>(Category.class);
        worn.putAll(equipped);
        this.equipped = Collections.unmodifiableMap(worn);
    }

    public static Wardrobe empty(UUID owner) {
        return new Wardrobe(owner, Set.of(), Map.of());
    }

    public UUID owner() {
        return owner;
    }

    public Set<CosmeticId> owned() {
        return owned;
    }

    public Map<Category, CosmeticId> equipped() {
        return equipped;
    }

    public boolean owns(CosmeticId id) {
        Objects.requireNonNull(id, "id");
        return owned.contains(id);
    }

    public Optional<CosmeticId> equippedIn(Category category) {
        Objects.requireNonNull(category, "category");
        return Optional.ofNullable(equipped.get(category));
    }

    public int ownedCount() {
        return owned.size();
    }

    public int ownedCount(Catalogue catalogue, Category category) {
        Objects.requireNonNull(catalogue, "catalogue");
        Objects.requireNonNull(category, "category");
        return (int) catalogue.of(category).stream()
                .map(Cosmetic::id)
                .filter(owned::contains)
                .count();
    }

    public Wardrobe granting(CosmeticId id) {
        Objects.requireNonNull(id, "id");
        if (owned.contains(id)) {
            return this;
        }
        Set<CosmeticId> next = new LinkedHashSet<>(owned);
        next.add(id);
        return new Wardrobe(owner, next, equipped);
    }

    public Wardrobe revoking(CosmeticId id) {
        Objects.requireNonNull(id, "id");
        if (!owned.contains(id)) {
            return this;
        }
        Set<CosmeticId> nextOwned = new LinkedHashSet<>(owned);
        nextOwned.remove(id);
        Map<Category, CosmeticId> nextEquipped = wornCopy();
        nextEquipped.values().removeIf(worn -> worn.equals(id));
        return new Wardrobe(owner, nextOwned, nextEquipped);
    }

    public Wardrobe equipping(Category category, CosmeticId id) {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(id, "id");
        Map<Category, CosmeticId> next = wornCopy();
        next.put(category, id);
        return new Wardrobe(owner, owned, next);
    }

    public Wardrobe unequipping(Category category) {
        Objects.requireNonNull(category, "category");
        if (!equipped.containsKey(category)) {
            return this;
        }
        Map<Category, CosmeticId> next = wornCopy();
        next.remove(category);
        return new Wardrobe(owner, owned, next);
    }

    private Map<Category, CosmeticId> wornCopy() {
        EnumMap<Category, CosmeticId> copy = new EnumMap<>(Category.class);
        copy.putAll(equipped);
        return copy;
    }

    public Wardrobe unequippingAll() {
        return equipped.isEmpty() ? this : new Wardrobe(owner, owned, Map.of());
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Wardrobe wardrobe
                && owner.equals(wardrobe.owner)
                && owned.equals(wardrobe.owned)
                && equipped.equals(wardrobe.equipped);
    }

    @Override
    public int hashCode() {
        return Objects.hash(owner, owned, equipped);
    }

    @Override
    public String toString() {
        return "Wardrobe[owner=" + owner + ", owned=" + owned.size() + ", equipped=" + equipped + "]";
    }
}
