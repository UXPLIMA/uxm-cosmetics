package com.uxplima.cosmetics.adapter.outbound.effect;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;

import com.uxplima.cosmetics.adapter.outbound.StationFiles;
import com.uxplima.cosmetics.domain.shape.Geometry;
import com.uxplima.cosmetics.domain.shape.Offset;
import com.uxplima.cosmetics.domain.shape.ParticleSpec;
import com.uxplima.uxmlib.particle.ParticleOptions;
import com.uxplima.uxmlib.particle.Particles;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class StationAnimator implements AnimationClock.Participant {

    private static final int POINTS = 20;

    private final StationFiles stations;
    private final Server server;
    private final Scheduler scheduler;
    private final Duration tick;
    private final Logger logger;
    private final Map<String, ParticleOptions> resolved = new ConcurrentHashMap<>();
    private final Set<String> broken = ConcurrentHashMap.newKeySet();

    public StationAnimator(StationFiles stations, Server server, Scheduler scheduler, Duration tick, Logger logger) {
        this.stations = Objects.requireNonNull(stations, "stations");
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.tick = Objects.requireNonNull(tick, "tick");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public void tick(long frame) {
        for (StationFiles.Station station : stations.current()) {
            StationFiles.Station.Effect effect = station.effect();
            long period = framesIn(effect.period());
            if (frame % period != 0L) {
                continue;
            }
            World world = server.getWorld(station.world());
            if (world == null) {
                continue;
            }
            ParticleOptions options = optionsFor(effect.particle());
            if (options == null) {
                continue;
            }
            Location centre = new Location(world, station.centreX(), station.centreY(), station.centreZ());
            double phase = (double) Math.floorMod(frame / period, POINTS) / POINTS;
            scheduler.region(centre, () -> draw(world, centre, options, effect, phase));
        }
    }

    private static void draw(
            World world, Location centre, ParticleOptions options, StationFiles.Station.Effect effect, double phase) {
        List<Offset> offsets = Geometry.pattern(effect.pattern(), effect.radius(), POINTS, effect.height(), phase, 0d);
        for (Offset offset : offsets) {
            Location where = centre.clone().add(offset.x(), offset.y(), offset.z());
            Particles.spawn(world, where, options, 1, 0d, 0d, 0d, 0d);
        }
    }

    private @Nullable ParticleOptions optionsFor(String particle) {
        ParticleOptions cached = resolved.get(particle);
        if (cached != null) {
            return cached;
        }
        if (broken.contains(particle)) {
            return null;
        }
        try {
            ParticleOptions options =
                    ParticleSpecs.resolve(new ParticleSpec(particle, null, null, 1f, 1, 0d, 0d, 0, false));
            resolved.put(particle, options);
            return options;
        } catch (IllegalArgumentException unusable) {
            broken.add(particle);
            logger.warn("A box station names the particle {}, which does not exist", particle);
            return null;
        }
    }

    private long framesIn(Duration period) {
        return Math.max(1L, Math.round((double) period.toMillis() / tick.toMillis()));
    }
}
