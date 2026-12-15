package com.uxplima.cosmetics.domain.shape;

import java.time.Duration;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.uxplima.cosmetics.domain.Family;
import org.jspecify.annotations.Nullable;

public sealed interface CosmeticShape {

    Family family();

    record Particles(
            ParticleSpec particle,
            ParticlePattern pattern,
            double radius,
            int points,
            double height,
            Duration period,
            boolean follow)
            implements CosmeticShape {

        public Particles {
            if (particle == null) {
                throw new IllegalArgumentException("particle must not be null");
            }
            if (pattern == null) {
                throw new IllegalArgumentException("pattern must not be null");
            }
            if (radius < 0d) {
                throw new IllegalArgumentException("radius must not be negative, got: " + radius);
            }
            if (points < 1) {
                throw new IllegalArgumentException("points must be at least 1, got: " + points);
            }
            if (period == null || period.isZero() || period.isNegative()) {
                throw new IllegalArgumentException("period must be positive, got: " + period);
            }
        }

        @Override
        public Family family() {
            return Family.PARTICLE;
        }
    }

    record Follower(
            String entityType,
            Attachment attachment,
            double offsetSide,
            double offsetUp,
            double offsetBack,
            boolean baby,
            boolean glowing,
            boolean lead,
            @Nullable ItemSpec item,
            double scale,
            @Nullable Dress dress,
            @Nullable ParticleSpec aura)
            implements CosmeticShape {

        public Follower {
            if (entityType == null || entityType.isBlank()) {
                throw new IllegalArgumentException("entity-type must not be blank");
            }
            if (attachment == null) {
                throw new IllegalArgumentException("attachment must not be null");
            }
            if (scale <= 0d) {
                throw new IllegalArgumentException("scale must be positive, got: " + scale);
            }
        }

        @Override
        public Family family() {
            return Family.FOLLOWER;
        }
    }

    record Worn(Map<WornSlot, ItemSpec> pieces) implements CosmeticShape {

        public Worn {
            if (pieces == null || pieces.isEmpty()) {
                throw new IllegalArgumentException("a worn cosmetic must fill at least one slot");
            }
            pieces = Collections.unmodifiableMap(new EnumMap<>(pieces));
        }

        @Override
        public Family family() {
            return Family.WORN;
        }
    }

    record Bubble(ItemSpec item, Duration life, double height) {

        public Bubble {
            if (item == null) {
                throw new IllegalArgumentException("a bubble must show something");
            }
            if (life == null || life.isZero() || life.isNegative()) {
                throw new IllegalArgumentException("a bubble must last, got: " + life);
            }
        }
    }

    record Burst(
            List<BurstStep> steps,
            @Nullable String sound,
            float volume,
            float pitch,
            Duration cooldown,
            @Nullable ItemSpec item,
            @Nullable Push push,
            @Nullable Bubble bubble,
            @Nullable GadgetAction action)
            implements CosmeticShape {

        public Burst {
            if (steps == null || steps.isEmpty()) {
                throw new IllegalArgumentException("a burst must have at least one step");
            }
            steps = List.copyOf(steps);
            if (cooldown == null || cooldown.isNegative()) {
                throw new IllegalArgumentException("cooldown must not be negative, got: " + cooldown);
            }
            if (volume <= 0f) {
                throw new IllegalArgumentException("volume must be positive, got: " + volume);
            }
            if (pitch <= 0f) {
                throw new IllegalArgumentException("pitch must be positive, got: " + pitch);
            }
        }

        @Override
        public Family family() {
            return Family.BURST;
        }
    }
}
