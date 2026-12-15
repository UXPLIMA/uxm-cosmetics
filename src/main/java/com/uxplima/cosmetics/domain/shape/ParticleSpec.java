package com.uxplima.cosmetics.domain.shape;

import org.jspecify.annotations.Nullable;

public record ParticleSpec(
        String particle,
        @Nullable Integer colorFrom,
        @Nullable Integer colorTo,
        float size,
        int count,
        double spread,
        double speed,
        int lifeTicks,
        boolean rainbow) {

    public ParticleSpec {
        if (particle == null || particle.isBlank()) {
            throw new IllegalArgumentException("particle must not be blank");
        }
        if (size <= 0f) {
            throw new IllegalArgumentException("size must be positive, got: " + size);
        }
        if (count < 1) {
            throw new IllegalArgumentException("count must be at least 1, got: " + count);
        }
        if (spread < 0d) {
            throw new IllegalArgumentException("spread must not be negative, got: " + spread);
        }
        if (speed < 0d) {
            throw new IllegalArgumentException("speed must not be negative, got: " + speed);
        }
        if (lifeTicks < 0) {
            throw new IllegalArgumentException("life-ticks must not be negative, got: " + lifeTicks);
        }
        if (colorTo != null && colorFrom == null) {
            throw new IllegalArgumentException("color-to needs a color-from to fade away from");
        }
    }

    public boolean isColoured() {
        return colorFrom != null || rainbow;
    }

    public boolean isFading() {
        return colorFrom != null && colorTo != null;
    }

    public boolean isLive() {
        return rainbow;
    }

    public boolean isTimed() {
        return lifeTicks > 0;
    }
}
