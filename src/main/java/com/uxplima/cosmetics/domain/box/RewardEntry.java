package com.uxplima.cosmetics.domain.box;

import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Money;

public record RewardEntry(CosmeticId cosmetic, int weight, Money duplicateCoins) {

    public RewardEntry {
        if (cosmetic == null) {
            throw new IllegalArgumentException("cosmetic must not be null");
        }
        if (duplicateCoins == null) {
            throw new IllegalArgumentException("duplicateCoins must not be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("a weight must not be negative, got: " + weight);
        }
    }

    public boolean isDrawable() {
        return weight > 0;
    }
}
