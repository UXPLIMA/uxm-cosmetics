package com.uxplima.cosmetics.domain.shape;

import java.util.Locale;
import java.util.Optional;

public enum WornSlot {
    HEAD("head"),

    CHEST("chest"),

    LEGS("legs"),

    FEET("feet"),

    OFF_HAND("off-hand");

    private final String id;

    WornSlot(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<WornSlot> byId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String wanted = id.trim().toLowerCase(Locale.ROOT);
        for (WornSlot slot : values()) {
            if (slot.id.equals(wanted)) {
                return Optional.of(slot);
            }
        }
        return Optional.empty();
    }
}
