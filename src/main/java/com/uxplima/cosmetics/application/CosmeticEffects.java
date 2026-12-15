package com.uxplima.cosmetics.application;

import java.util.Objects;
import java.util.UUID;

import com.uxplima.cosmetics.application.port.EntityFollowers;
import com.uxplima.cosmetics.application.port.OneShotEffects;
import com.uxplima.cosmetics.application.port.ParticleEmitters;
import com.uxplima.cosmetics.application.port.WornItems;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;

public final class CosmeticEffects {

    private final ParticleEmitters emitters;
    private final EntityFollowers followers;
    private final WornItems worn;
    private final OneShotEffects oneShots;

    public CosmeticEffects(
            ParticleEmitters emitters, EntityFollowers followers, WornItems worn, OneShotEffects oneShots) {
        this.emitters = Objects.requireNonNull(emitters, "emitters");
        this.followers = Objects.requireNonNull(followers, "followers");
        this.worn = Objects.requireNonNull(worn, "worn");
        this.oneShots = Objects.requireNonNull(oneShots, "oneShots");
    }

    public void apply(UUID player, Cosmetic cosmetic) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(cosmetic, "cosmetic");
        Category category = cosmetic.category();

        switch (cosmetic.shape()) {
            case CosmeticShape.Particles particles -> emitters.start(player, category, particles);
            case CosmeticShape.Follower follower -> followers.spawn(player, category, follower);
            case CosmeticShape.Worn pieces -> worn.wear(player, category, pieces);
            case CosmeticShape.Burst burst -> oneShots.equip(player, cosmetic, burst);
        }
    }

    public void clear(UUID player, Cosmetic cosmetic) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(cosmetic, "cosmetic");
        Category category = cosmetic.category();

        switch (cosmetic.shape()) {
            case CosmeticShape.Particles ignored -> emitters.stop(player, category);
            case CosmeticShape.Follower ignored -> followers.despawn(player, category);
            case CosmeticShape.Worn ignored -> worn.takeOff(player, category);
            case CosmeticShape.Burst ignored -> oneShots.unequip(player, category);
        }
    }

    public void clearAll(UUID player) {
        Objects.requireNonNull(player, "player");
        emitters.stopAll(player);
        followers.despawnAll(player);
        worn.takeOffAll(player);
        oneShots.unequipAll(player);
    }

    public boolean fire(UUID player, Cosmetic cosmetic) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(cosmetic, "cosmetic");
        if (!(cosmetic.shape() instanceof CosmeticShape.Burst burst)) {
            return false;
        }
        oneShots.play(player, cosmetic.category(), burst);
        return true;
    }
}
