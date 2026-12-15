package com.uxplima.cosmetics.domain;

import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.cosmetics.domain.shape.ItemSpec;

public record Cosmetic(
        CosmeticId id,
        Category category,
        String displayName,
        String description,
        ItemSpec icon,
        Rarity rarity,
        Money price,
        String permission,
        CosmeticShape shape) {

    public Cosmetic {
        requireNotNull(id, "id");
        requireNotNull(category, "category");
        requireNotNull(displayName, "displayName");
        requireNotNull(description, "description");
        requireNotNull(icon, "icon");
        requireNotNull(rarity, "rarity");
        requireNotNull(price, "price");
        requireNotNull(permission, "permission");
        requireNotNull(shape, "shape");
        if (displayName.isBlank()) {
            throw new IllegalArgumentException("displayName must not be blank");
        }
        if (permission.isBlank()) {
            throw new IllegalArgumentException("permission must not be blank");
        }
        if (shape.family() != category.family()) {
            throw new IllegalArgumentException("cosmetic " + id + " is a " + category.id() + ", which needs a "
                    + category.family() + " shape, but it was given a " + shape.family() + " one");
        }
    }

    public boolean isForSale() {
        return !price.isFree();
    }

    public boolean hasDescription() {
        return !description.isBlank();
    }

    public boolean isPlayed() {
        return shape instanceof CosmeticShape.Burst burst && burst.item() == null;
    }

    public String messagePath() {
        return "cosmetic." + category.id() + "." + id.value();
    }

    private static void requireNotNull(Object value, String name) {
        if (value == null) {
            throw new IllegalArgumentException(name + " must not be null");
        }
    }
}
