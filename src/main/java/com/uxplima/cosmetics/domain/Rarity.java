package com.uxplima.cosmetics.domain;

import java.util.Locale;
import java.util.Optional;

public enum Rarity {
    COMMON("common"),

    UNCOMMON("uncommon"),

    RARE("rare"),

    EPIC("epic"),

    LEGENDARY("legendary");

    private final String id;

    Rarity(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<Rarity> byId(String id) {
        if (id == null) {
            return Optional.empty();
        }
        String wanted = id.trim().toLowerCase(Locale.ROOT);
        for (Rarity rarity : values()) {
            if (rarity.id.equals(wanted)) {
                return Optional.of(rarity);
            }
        }
        return Optional.empty();
    }
}
