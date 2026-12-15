package com.uxplima.cosmetics.application;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.uxmlib.common.KeyedCooldowns;

public final class TriggerBurst {

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final Unlocks unlocks;
    private final CosmeticEffects effects;
    private final KeyedCooldowns<Category> cooldowns;

    public TriggerBurst(
            Catalogues catalogues,
            WardrobeRepository wardrobes,
            Unlocks unlocks,
            CosmeticEffects effects,
            KeyedCooldowns<Category> cooldowns) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.unlocks = Objects.requireNonNull(unlocks, "unlocks");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
    }

    public sealed interface Outcome {

        record Fired(Cosmetic cosmetic) implements Outcome {}

        record NothingEquipped(Category category) implements Outcome {}

        record OnCooldown(Cosmetic cosmetic, Duration remaining) implements Outcome {}

        record NotAllowed(Cosmetic cosmetic) implements Outcome {}
    }

    public Outcome run(UUID owner, Category category) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(category, "category");

        Wardrobe wardrobe = wardrobes.of(owner);
        Optional<CosmeticId> worn = wardrobe.equippedIn(category);
        if (worn.isEmpty()) {
            return new Outcome.NothingEquipped(category);
        }
        Cosmetic cosmetic = catalogues.cosmetics().find(worn.get()).orElse(null);
        if (cosmetic == null) {
            return new Outcome.NothingEquipped(category);
        }
        if (!unlocks.has(owner, wardrobe, cosmetic)) {
            return new Outcome.NotAllowed(cosmetic);
        }
        if (!(cosmetic.shape() instanceof CosmeticShape.Burst burst)) {
            return new Outcome.NothingEquipped(category);
        }

        Duration wait = cooldowns.take(owner, category, burst.cooldown());
        if (!wait.isZero()) {
            return new Outcome.OnCooldown(cosmetic, wait);
        }

        effects.fire(owner, cosmetic);
        return new Outcome.Fired(cosmetic);
    }
}
