package com.uxplima.cosmetics.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.cosmetics.domain.event.CosmeticEvent;

public final class EquipCosmetic {

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final Unlocks unlocks;
    private final CosmeticEffects effects;

    public EquipCosmetic(
            Catalogues catalogues, WardrobeRepository wardrobes, Unlocks unlocks, CosmeticEffects effects) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.unlocks = Objects.requireNonNull(unlocks, "unlocks");
        this.effects = Objects.requireNonNull(effects, "effects");
    }

    public sealed interface Outcome {

        record Equipped(CosmeticEvent.Equipped fact, Cosmetic cosmetic) implements Outcome {}

        record Unknown(CosmeticId id) implements Outcome {}

        record NotOwned(Cosmetic cosmetic) implements Outcome {}

        record AlreadyEquipped(Cosmetic cosmetic) implements Outcome {}
    }

    public Outcome run(UUID owner, CosmeticId id) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(id, "id");
        return wardrobes.exclusively(owner, () -> change(owner, id));
    }

    private Outcome change(UUID owner, CosmeticId id) {
        Optional<Cosmetic> found = catalogues.cosmetics().find(id);
        if (found.isEmpty()) {
            return new Outcome.Unknown(id);
        }
        Cosmetic cosmetic = found.get();

        Wardrobe wardrobe = wardrobes.forUpdate(owner);
        if (!unlocks.has(owner, wardrobe, cosmetic)) {
            return new Outcome.NotOwned(cosmetic);
        }
        if (wardrobe.equippedIn(cosmetic.category()).filter(id::equals).isPresent()) {
            return new Outcome.AlreadyEquipped(cosmetic);
        }

        wardrobe.equippedIn(cosmetic.category())
                .flatMap(catalogues.cosmetics()::find)
                .ifPresent(previous -> effects.clear(owner, previous));

        wardrobes.save(wardrobe.equipping(cosmetic.category(), id));
        effects.apply(owner, cosmetic);
        return new Outcome.Equipped(new CosmeticEvent.Equipped(owner, cosmetic.category(), id), cosmetic);
    }
}
