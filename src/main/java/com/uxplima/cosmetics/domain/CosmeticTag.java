package com.uxplima.cosmetics.domain;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record CosmeticTag(UUID owner, Category category) {

    private static final char SEPARATOR = '|';

    public CosmeticTag {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");
    }

    public String encode() {
        return owner + String.valueOf(SEPARATOR) + category.id();
    }

    public static Optional<CosmeticTag> decode(String stored) {
        if (stored == null) {
            return Optional.empty();
        }
        int separator = stored.indexOf(SEPARATOR);
        if (separator <= 0 || separator == stored.length() - 1) {
            return Optional.empty();
        }
        Optional<Category> category = Category.byId(stored.substring(separator + 1));
        if (category.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new CosmeticTag(UUID.fromString(stored.substring(0, separator)), category.get()));
        } catch (IllegalArgumentException notAUuid) {
            return Optional.empty();
        }
    }
}
