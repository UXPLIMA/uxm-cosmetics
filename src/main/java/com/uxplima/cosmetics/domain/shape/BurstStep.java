package com.uxplima.cosmetics.domain.shape;

import java.time.Duration;

public record BurstStep(ParticleSpec particle, BurstFigure figure, double radius, double height, Duration delay) {

    public BurstStep {
        if (particle == null) {
            throw new IllegalArgumentException("particle must not be null");
        }
        if (figure == null) {
            throw new IllegalArgumentException("figure must not be null");
        }
        if (radius < 0d) {
            throw new IllegalArgumentException("radius must not be negative, got: " + radius);
        }
        if (delay == null || delay.isNegative()) {
            throw new IllegalArgumentException("delay must not be negative, got: " + delay);
        }
    }
}
