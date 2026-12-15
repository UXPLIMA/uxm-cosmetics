package com.uxplima.cosmetics.domain.shape;

import java.util.Locale;
import java.util.Optional;

public enum GadgetAction {
    MAGIC_BALL,

    FORTUNE_COOKIE,

    TETHERBALL,

    DIVING_BOARD,

    TRAMPOLINE,

    FLOWER_GIVER,

    SAND_CASTLE,

    BBQ_GRILL,

    POCKET_BEACH,

    CATAPULT,

    WHEN_PIGS_FLY,

    CREEPER_ASTRONAUT,

    EXPLODING_SHEEP,

    BAT_LAUNCHER,

    FIRE_TRAIL,

    GRAPPLING_HOOK,

    PAINT_TRAIL,

    ROCKET,

    LET_IT_SNOW,

    RADIO,

    DISCO_BALL,

    DJ_BOOTH,

    MOB_GUN,

    RAILGUN,

    EXPLOSIVE_BOW,

    PAINTBALL_GUN,

    COOKIE_FOUNTAIN,

    PYROMANIAC,

    DIAMOND_SHOWER,

    GOLD_FOUNTAIN,

    GHOSTS,

    PARTY_POPPER,

    POOP_BOMB,

    TNT_FOUNTAIN,

    COIN_PARTY_BOMB,

    ETHEREAL_PEARL,

    FLAME_THROWER,

    HOT_TUB,

    MERRY_GO_ROUND,

    SHOWER,

    SLIDE,

    WATER_GUN,

    WITHER_MISSILE,

    CANNON;

    public String id() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public static Optional<GadgetAction> byId(String id) {
        String wanted = id.trim().toUpperCase(Locale.ROOT).replace('-', '_');
        for (GadgetAction action : values()) {
            if (action.name().equals(wanted)) {
                return Optional.of(action);
            }
        }
        return Optional.empty();
    }
}
