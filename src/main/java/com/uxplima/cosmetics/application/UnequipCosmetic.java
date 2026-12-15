package com.uxplima.cosmetics.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.cosmetics.domain.event.CosmeticEvent;
import org.jspecify.annotations.Nullable;

public final class UnequipCosmetic {

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final CosmeticEffects effects;

    public UnequipCosmetic(Catalogues catalogues, WardrobeRepository wardrobes, CosmeticEffects effects) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.effects = Objects.requireNonNull(effects, "effects");
    }

    public sealed interface Outcome {

        record Unequipped(
                CosmeticEvent.Unequipped fact, @Nullable Cosmetic cosmetic) implements Outcome {}

        record NothingEquipped(Category category) implements Outcome {}
    }

    public Outcome run(UUID owner, Category category) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");
        return wardrobes.exclusively(owner, () -> change(owner, category));
    }

    private Outcome change(UUID owner, Category category) {
        Wardrobe wardrobe = wardrobes.forUpdate(owner);
        Optional<CosmeticId> worn = wardrobe.equippedIn(category);
        if (worn.isEmpty()) {
            return new Outcome.NothingEquipped(category);
        }

        CosmeticId id = worn.get();
        Optional<Cosmetic> cosmetic = catalogues.cosmetics().find(id);

        wardrobes.save(wardrobe.unequipping(category));
        cosmetic.ifPresent(found -> effects.clear(owner, found));
        return new Outcome.Unequipped(new CosmeticEvent.Unequipped(owner, category, id), cosmetic.orElse(null));
    }
}
