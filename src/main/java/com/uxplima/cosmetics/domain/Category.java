package com.uxplima.cosmetics.domain;

import java.util.Locale;
import java.util.Optional;

public enum Category {
    TRAIL("trail", Family.PARTICLE),

    HALO("halo", Family.PARTICLE),

    CLOAK("cloak", Family.PARTICLE),

    BALLOON("balloon", Family.FOLLOWER),

    PET("pet", Family.FOLLOWER),

    MOUNT("mount", Family.FOLLOWER),

    MORPH("morph", Family.FOLLOWER),

    HAT("hat", Family.WORN),

    SUIT("suit", Family.WORN),

    BANNER("banner", Family.WORN),

    EMOTE("emote", Family.BURST),

    GADGET("gadget", Family.BURST);

    private final String id;
    private final Family family;

    Category(String id, Family family) {
        this.id = id;
        this.family = family;
    }

    public String id() {
        return id;
    }

    public Family family() {
        return family;
    }

    public static Optional<Category> byId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String wanted = id.trim().toLowerCase(Locale.ROOT);
        for (Category category : values()) {
            if (category.id.equals(wanted)) {
                return Optional.of(category);
            }
        }
        return Optional.empty();
    }
}
