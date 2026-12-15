package com.uxplima.cosmetics.adapter.inbound.gui;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

final class RouletteEnding {

    private final AtomicBoolean ended = new AtomicBoolean();
    private final Runnable stop;
    private final Runnable tell;

    RouletteEnding(Runnable stop, Runnable tell) {
        this.stop = Objects.requireNonNull(stop, "stop");
        this.tell = Objects.requireNonNull(tell, "tell");
    }

    void end() {
        if (ended.compareAndSet(false, true)) {
            stop.run();
            tell.run();
        }
    }

    boolean ended() {
        return ended.get();
    }
}
