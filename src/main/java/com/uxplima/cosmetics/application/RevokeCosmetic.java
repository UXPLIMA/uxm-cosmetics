package com.uxplima.cosmetics.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.cosmetics.domain.event.CosmeticEvent;

public final class RevokeCosmetic {

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final CosmeticEffects effects;

    public RevokeCosmetic(Catalogues catalogues, WardrobeRepository wardrobes, CosmeticEffects effects) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.effects = Objects.requireNonNull(effects, "effects");
    }

    public sealed interface Outcome {

        record Revoked(CosmeticEvent.Revoked fact, Cosmetic cosmetic) implements Outcome {}

        record NotOwned(Cosmetic cosmetic) implements Outcome {}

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
        if (!wardrobe.owns(id)) {
            return new Outcome.NotOwned(cosmetic);
        }

        if (wardrobe.equippedIn(cosmetic.category()).filter(id::equals).isPresent()) {
            effects.clear(owner, cosmetic);
        }
        wardrobes.save(wardrobe.revoking(id));
        return new Outcome.Revoked(new CosmeticEvent.Revoked(owner, id), cosmetic);
    }
}
