package com.uxplima.cosmetics.domain.shape;

public record Offset(double x, double y, double z) {

    public double horizontalDistance() {
        return Math.hypot(x, z);
    }
}
