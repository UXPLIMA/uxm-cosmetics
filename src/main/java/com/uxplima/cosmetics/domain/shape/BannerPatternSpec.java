package com.uxplima.cosmetics.domain.shape;

public record BannerPatternSpec(String pattern, String color) {

    public BannerPatternSpec {
        if (pattern == null || pattern.isBlank()) {
            throw new IllegalArgumentException("pattern must not be blank");
        }
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("color must not be blank");
        }
    }
}
