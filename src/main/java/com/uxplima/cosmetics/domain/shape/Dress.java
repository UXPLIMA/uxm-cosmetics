package com.uxplima.cosmetics.domain.shape;

import org.jspecify.annotations.Nullable;

public record Dress(
        @Nullable String color,
        @Nullable String style,
        @Nullable String armor,
        boolean rainbow) {

    public boolean isPlain() {
        return color == null && style == null && armor == null && !rainbow;
    }
}
