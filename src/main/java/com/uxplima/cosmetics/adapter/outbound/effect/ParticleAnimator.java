package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;

import com.uxplima.cosmetics.application.port.ParticleEmitters;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.cosmetics.domain.shape.Geometry;
import com.uxplima.cosmetics.domain.shape.Offset;
import com.uxplima.cosmetics.domain.shape.ParticleSpec;
import com.uxplima.uxmlib.particle.ParticleOptions;
import com.uxplima.uxmlib.particle.Particles;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class ParticleAnimator implements ParticleEmitters, PlayerFrame {

    private record Emitter(
            CosmeticShape.Particles shape, @Nullable ParticleOptions options, long periodFrames) {}

    private static final double MAX_DRIFT = 0.5d;

    private static final double TICK_MS = 50d;

    private static final Offset NO_DRIFT = new Offset(0d, 0d, 0d);

    private final Map<UUID, Map<Category, Emitter>> active = new ConcurrentHashMap<>();
    private final Map<UUID, Location> lastSeen = new ConcurrentHashMap<>();
    private final Duration tick;
    private final int maxPerFrame;
    private final Logger logger;

    public ParticleAnimator(Duration tick, int maxPerFrame, Logger logger) {
        this.tick = Objects.requireNonNull(tick, "tick");
        this.logger = Objects.requireNonNull(logger, "logger");
        if (maxPerFrame < 1) {
            throw new IllegalArgumentException("maxPerFrame must be at least 1, got: " + maxPerFrame);
        }
        this.maxPerFrame = maxPerFrame;
    }

    @Override
    public void start(UUID player, Category category, CosmeticShape.Particles shape) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(shape, "shape");

        ParticleOptions options = null;
        try {
            if (!shape.particle().isTimed() && !shape.particle().isLive()) {
                options = ParticleSpecs.resolve(shape.particle());
            } else if (shape.particle().isLive()) {
                ParticleSpecs.resolveLive(shape.particle());
            }
        } catch (IllegalArgumentException unusable) {
            logger.warn("Cannot draw the {} of {}: {}", category.id(), player, unusable.getMessage());
            return;
        }
        active.computeIfAbsent(player, key -> new ConcurrentHashMap<>())
                .put(category, new Emitter(shape, options, framesIn(shape.period())));
    }

    @Override
    public void stop(UUID player, Category category) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(category, "category");
        Map<Category, Emitter> emitters = active.get(player);
        if (emitters == null) {
            return;
        }
        emitters.remove(category);
        if (emitters.isEmpty()) {
            active.remove(player);
            lastSeen.remove(player);
        }
    }

    @Override
    public void stopAll(UUID player) {
        Objects.requireNonNull(player, "player");
        active.remove(player);
        lastSeen.remove(player);
    }

    @Override
    public Set<UUID> activePlayers() {
        return Set.copyOf(active.keySet());
    }

    @Override
    public void render(Player player, long frame) {
        Map<Category, Emitter> emitters = active.get(player.getUniqueId());
        if (emitters == null || emitters.isEmpty()) {
            return;
        }
        Location feet = Players.feetOf(player);
        double yaw = Math.toRadians(feet.getYaw());
        Offset drift = driftOf(player.getUniqueId(), feet);
        int budget = maxPerFrame;

        for (Emitter emitter : emitters.values()) {
            if (frame % emitter.periodFrames() != 0L) {
                continue;
            }
            budget = draw(player, feet, yaw, drift, frame, emitter, budget);
            if (budget <= 0) {
                return;
            }
        }
    }

    private Offset driftOf(UUID player, Location feet) {
        Location before = lastSeen.put(player, feet.clone());
        if (before == null || !Objects.equals(before.getWorld(), feet.getWorld())) {
            return new Offset(0d, 0d, 0d);
        }
        double ticks = Math.max(1d, tick.toMillis() / TICK_MS);
        return new Offset(
                clamp((feet.getX() - before.getX()) / ticks),
                clamp((feet.getY() - before.getY()) / ticks),
                clamp((feet.getZ() - before.getZ()) / ticks));
    }

    private static double clamp(double blocksPerTick) {
        return Math.max(-MAX_DRIFT, Math.min(MAX_DRIFT, blocksPerTick));
    }

    private int draw(Player player, Location feet, double yaw, Offset drift, long frame, Emitter emitter, int budget) {
        CosmeticShape.Particles shape = emitter.shape();
        long step = frame / emitter.periodFrames();
        double phase = (double) Math.floorMod(step, shape.points()) / shape.points();

        List<Offset> offsets =
                Geometry.pattern(shape.pattern(), shape.radius(), shape.points(), shape.height(), phase, yaw);

        int left = budget;
        int at = 0;
        for (Offset offset : offsets) {
            if (left <= 0) {
                break;
            }
            Location where = feet.clone().add(offset.x(), offset.y(), offset.z());
            double round = (double) at / offsets.size();
            spawn(where, emitter.options(), shape, drift, RainbowTint.at(frame, tick, round));
            at++;
            left--;
        }
        if (offsets.size() > budget) {
            logger.debug("Capped the {} frame of {} at {} points", shape.pattern(), player.getName(), budget);
        }
        return left;
    }

    private void spawn(
            Location where,
            @Nullable ParticleOptions options,
            CosmeticShape.Particles shape,
            Offset drift,
            int rainbow) {
        World world = Objects.requireNonNull(where.getWorld(), "world");
        ParticleSpec particle = shape.particle();
        if (particle.isTimed()) {
            timed(world, where, particle, shape.follow() ? drift : NO_DRIFT, rainbow);
            return;
        }
        ParticleOptions drawn = particle.isLive() ? ParticleSpecs.live(particle, rainbow) : options;
        Objects.requireNonNull(drawn, "options");
        if (!shape.follow() || (drift.x() == 0d && drift.y() == 0d && drift.z() == 0d)) {
            Particles.spawn(
                    world,
                    where,
                    drawn,
                    particle.count(),
                    particle.spread(),
                    particle.spread(),
                    particle.spread(),
                    particle.speed());
            return;
        }
        for (int made = 0; made < particle.count(); made++) {
            Particles.spawn(world, scattered(where, particle.spread()), drawn, 0, drift.x(), drift.y(), drift.z(), 1d);
        }
    }

    private void timed(World world, Location where, ParticleSpec particle, Offset drift, int rainbow) {
        int ticks = particle.lifeTicks();
        double travels = Math.min(ticks, Math.max(1d, tick.toMillis() / TICK_MS));
        Color colour = colourOf(particle, rainbow);
        for (int made = 0; made < particle.count(); made++) {
            Location from = scattered(where, particle.spread());
            Location to = from.clone().add(drift.x() * travels, drift.y() * travels, drift.z() * travels);
            world.spawnParticle(Particle.TRAIL, from, 1, 0d, 0d, 0d, 0d, new Particle.Trail(to, colour, ticks));
        }
    }

    private static Color colourOf(ParticleSpec particle, int rainbow) {
        if (particle.isLive()) {
            return Color.fromRGB(rainbow);
        }
        return particle.colorFrom() == null ? Color.WHITE : Color.fromRGB(particle.colorFrom() & 0xFFFFFF);
    }

    private static Location scattered(Location where, double spread) {
        if (spread <= 0d) {
            return where;
        }
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return where.clone()
                .add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread);
    }

    private long framesIn(Duration period) {
        return Math.max(1L, Math.round((double) period.toMillis() / tick.toMillis()));
    }
}
