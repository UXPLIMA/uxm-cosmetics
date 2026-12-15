package com.uxplima.cosmetics.application.port;

import java.util.UUID;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;

public interface OneShotEffects {

    void equip(UUID player, Cosmetic cosmetic, CosmeticShape.Burst shape);

    void unequip(UUID player, Category category);

    void unequipAll(UUID player);

    void play(UUID player, Category category, CosmeticShape.Burst shape);
}
