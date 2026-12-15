package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.scheduler.TaskHandle;
import org.slf4j.Logger;

public final class AnimationClock implements AutoCloseable {

    @FunctionalInterface
    public interface Participant {

        void tick(long frame);
    }

    private final Map<Object, Participant> participants = new ConcurrentHashMap<>();
    private final Duration tick;
    private final TaskHandle task;
    private final Logger logger;
    private long frame;

    public AnimationClock(Scheduler scheduler, Duration tick, Logger logger) {
        Objects.requireNonNull(scheduler, "scheduler");
        this.tick = Objects.requireNonNull(tick, "tick");
        this.logger = Objects.requireNonNull(logger, "logger");
        if (tick.isZero() || tick.isNegative()) {
            throw new IllegalArgumentException("the animation tick must be positive, got: " + tick);
        }
        this.task = scheduler.globalTimer(tick, tick, handle -> advance());
    }

    public void add(Object key, Participant participant) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(participant, "participant");
        participants.put(key, participant);
    }

    public void remove(Object key) {
        Objects.requireNonNull(key, "key");
        participants.remove(key);
    }

    public Duration tick() {
        return tick;
    }

    public int size() {
        return participants.size();
    }

    public long frame() {
        return frame;
    }

    @Override
    public void close() {
        task.cancel();
        participants.clear();
    }

    private void advance() {
        long current = ++frame;
        List<Object> dropped = null;
        for (Map.Entry<Object, Participant> entry : participants.entrySet()) {
            try {
                entry.getValue().tick(current);
            } catch (RuntimeException broken) {
                if (dropped == null) {
                    dropped = new ArrayList<>(1);
                }
                dropped.add(entry.getKey());
                logger.warn("Dropping the animation participant {}; it threw", entry.getKey(), broken);
            }
        }
        if (dropped != null) {
            dropped.forEach(participants::remove);
        }
    }
}
