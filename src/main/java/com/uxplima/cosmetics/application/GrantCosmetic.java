package com.uxplima.cosmetics.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.cosmetics.domain.event.CosmeticEvent;

public final class GrantCosmetic {

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;

    public GrantCosmetic(Catalogues catalogues, WardrobeRepository wardrobes) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
    }

    public sealed interface Outcome {

        record Granted(CosmeticEvent.Granted fact, Cosmetic cosmetic) implements Outcome {}

        record AlreadyOwned(Cosmetic cosmetic) implements Outcome {}

        record Unknown(CosmeticId id) implements Outcome {}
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
        if (wardrobe.owns(id)) {
            return new Outcome.AlreadyOwned(cosmetic);
        }

        wardrobes.save(wardrobe.granting(id));
        return new Outcome.Granted(new CosmeticEvent.Granted(owner, id), cosmetic);
    }
}
