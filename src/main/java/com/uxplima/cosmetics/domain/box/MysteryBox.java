package com.uxplima.cosmetics.domain.box;

import com.uxplima.cosmetics.domain.Money;
import com.uxplima.cosmetics.domain.Rarity;
import com.uxplima.cosmetics.domain.shape.ItemSpec;

public record MysteryBox(BoxId id, Rarity tier, ItemSpec icon, Money price, String permission, RewardTable rewards) {

    public MysteryBox {
        if (id == null) {
            throw new IllegalArgumentException("id must not be null");
        }
        if (tier == null) {
            throw new IllegalArgumentException("tier must not be null");
        }
        if (icon == null) {
            throw new IllegalArgumentException("icon must not be null");
        }
        if (price == null) {
            throw new IllegalArgumentException("price must not be null");
        }
        if (rewards == null) {
            throw new IllegalArgumentException("rewards must not be null");
        }
        if (permission == null || permission.isBlank()) {
            throw new IllegalArgumentException("permission must not be blank");
        }
    }

    public String messagePath() {
        return "box." + id.value();
    }
}
