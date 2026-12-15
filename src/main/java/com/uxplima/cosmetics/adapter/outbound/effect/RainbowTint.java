package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;

import com.uxplima.cosmetics.domain.shape.Rainbow;

public final class RainbowTint {

    private static final double CYCLE_MS = 8000d;

    private RainbowTint() {}

    public static int at(long frame, Duration tick) {
        return at(frame, tick, 0d);
    }

    public static int at(long frame, Duration tick, double turnsAhead) {
        return Rainbow.rgbAt(frame * tick.toMillis() / CYCLE_MS + turnsAhead);
    }
}
