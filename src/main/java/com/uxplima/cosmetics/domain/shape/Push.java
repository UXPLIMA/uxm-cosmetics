package com.uxplima.cosmetics.domain.shape;

public record Push(double forward, double up) {

    public static final double LIMIT = 3d;

    public Push {
        if (Math.abs(forward) > LIMIT || Math.abs(up) > LIMIT) {
            throw new IllegalArgumentException(
                    "a push must be between " + -LIMIT + " and " + LIMIT + ", got: forward " + forward + ", up " + up);
        }
    }

    public boolean isStill() {
        return forward == 0d && up == 0d;
    }
}
