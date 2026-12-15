package com.uxplima.cosmetics.application;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;

public final class UnequipAllCosmetics {

    private final WardrobeRepository wardrobes;
    private final CosmeticEffects effects;

    public UnequipAllCosmetics(WardrobeRepository wardrobes, CosmeticEffects effects) {
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.effects = Objects.requireNonNull(effects, "effects");
    }

    public int run(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        return wardrobes.exclusively(owner, () -> change(owner));
    }

    private int change(UUID owner) {
        Wardrobe wardrobe = wardrobes.forUpdate(owner);
        Map<Category, CosmeticId> worn = wardrobe.equipped();

        effects.clearAll(owner);
        if (worn.isEmpty()) {
            return 0;
        }
        wardrobes.save(wardrobe.unequippingAll());
        return worn.size();
    }
}
