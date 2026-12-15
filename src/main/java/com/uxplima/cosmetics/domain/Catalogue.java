package com.uxplima.cosmetics.domain;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public final class Catalogue {

    private final Map<CosmeticId, Cosmetic> byId;
    private final Map<Category, List<Cosmetic>> byCategory;

    public Catalogue(List<Cosmetic> cosmetics) {
        Objects.requireNonNull(cosmetics, "cosmetics");
        Map<CosmeticId, Cosmetic> index = new LinkedHashMap<>();
        Map<Category, List<Cosmetic>> grouped = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            grouped.put(category, new ArrayList<>());
        }

        for (Cosmetic cosmetic : cosmetics) {
            Objects.requireNonNull(cosmetic, "cosmetic");
            Cosmetic clash = index.putIfAbsent(cosmetic.id(), cosmetic);
            if (clash != null) {
                throw new IllegalArgumentException("two cosmetics share the id " + cosmetic.id() + ": one in "
                        + clash.category().id() + " and one in "
                        + cosmetic.category().id());
            }
            grouped.computeIfAbsent(cosmetic.category(), category -> new ArrayList<>())
                    .add(cosmetic);
        }

        this.byId = java.util.Collections.unmodifiableMap(index);
        Map<Category, List<Cosmetic>> immutable = new EnumMap<>(Category.class);
        grouped.forEach((category, list) -> immutable.put(category, List.copyOf(list)));
        this.byCategory = immutable;
    }

    public static Catalogue empty() {
        return new Catalogue(List.of());
    }

    public Optional<Cosmetic> find(CosmeticId id) {
        Objects.requireNonNull(id, "id");
        return Optional.ofNullable(byId.get(id));
    }

    public List<Cosmetic> of(Category category) {
        Objects.requireNonNull(category, "category");
        return byCategory.getOrDefault(category, List.of());
    }

    public List<Cosmetic> all() {
        return List.copyOf(byId.values());
    }

    public int size() {
        return byId.size();
    }
}
