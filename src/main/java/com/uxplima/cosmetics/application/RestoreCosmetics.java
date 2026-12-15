package com.uxplima.cosmetics.application;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiConsumer;

import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;

public final class RestoreCosmetics {

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final Unlocks unlocks;
    private final CosmeticEffects effects;

    public RestoreCosmetics(
            Catalogues catalogues, WardrobeRepository wardrobes, Unlocks unlocks, CosmeticEffects effects) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.unlocks = Objects.requireNonNull(unlocks, "unlocks");
        this.effects = Objects.requireNonNull(effects, "effects");
    }

    public int run(UUID owner) {
        Objects.requireNonNull(owner, "owner");
        return each(owner, effects::apply);
    }

    private int each(UUID owner, BiConsumer<UUID, Cosmetic> what) {
        Wardrobe wardrobe = wardrobes.of(owner);
        int done = 0;
        for (Map.Entry<Category, CosmeticId> entry : wardrobe.equipped().entrySet()) {
            Cosmetic cosmetic = catalogues.cosmetics().find(entry.getValue()).orElse(null);
            if (cosmetic == null || !unlocks.has(owner, wardrobe, cosmetic)) {
                continue;
            }
            what.accept(owner, cosmetic);
            done++;
        }
        return done;
    }
}
