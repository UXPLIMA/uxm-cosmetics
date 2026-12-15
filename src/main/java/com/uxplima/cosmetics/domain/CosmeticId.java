package com.uxplima.cosmetics.domain;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

public record CosmeticId(String value) {

    private static final Pattern ALLOWED = Pattern.compile("^[a-z0-9_-]{1,48}$");

    public CosmeticId {
        if (value == null) {
            throw new IllegalArgumentException("value must not be null");
        }
        value = value.toLowerCase(Locale.ROOT);
        if (!ALLOWED.matcher(value).matches()) {
            throw new IllegalArgumentException("a cosmetic id must match " + ALLOWED.pattern() + ", got: " + value);
        }
    }

    public static Optional<CosmeticId> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String lower = value.toLowerCase(Locale.ROOT);
        return ALLOWED.matcher(lower).matches() ? Optional.of(new CosmeticId(lower)) : Optional.empty();
    }

    @Override
    public String toString() {
        return value;
    }
}
