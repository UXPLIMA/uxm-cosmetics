package com.uxplima.cosmetics.adapter.inbound;

import java.util.function.IntConsumer;

@FunctionalInterface
public interface EntityCleanup {

    void sweep(IntConsumer whenDone);
}
