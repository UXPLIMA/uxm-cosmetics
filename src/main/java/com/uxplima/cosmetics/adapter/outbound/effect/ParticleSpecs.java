package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.Objects;

import org.bukkit.Color;
import org.bukkit.Particle;

import com.uxplima.cosmetics.domain.shape.ParticleSpec;
import com.uxplima.uxmlib.particle.ParticleOptions;
import org.jspecify.annotations.Nullable;

public final class ParticleSpecs {

    private static final Color DEFAULT_DUST = Color.WHITE;

    private ParticleSpecs() {}

    public static ParticleOptions resolve(ParticleSpec spec) {
        Objects.requireNonNull(spec, "spec");
        Particle particle = Particle.valueOf(spec.particle());
        Class<?> data = particle.getDataType();

        if (Particle.DustTransition.class.equals(data)) {
            Color from = colour(spec.colorFrom());
            Color to = spec.colorTo() == null ? from : colour(spec.colorTo());
            return ParticleOptions.dustTransition(from, to, spec.size());
        }
        if (Particle.DustOptions.class.equals(data)) {
            return ParticleOptions.dust(colour(spec.colorFrom()), spec.size());
        }
        if (Void.class.equals(data)) {
            return ParticleOptions.of(particle);
        }
        throw new IllegalArgumentException("the particle " + particle + " needs " + data.getSimpleName()
                + ", which this plugin does not configure; use a plain or a dust particle");
    }

    public static void resolveLive(ParticleSpec spec) {
        Objects.requireNonNull(spec, "spec");
        Particle particle = Particle.valueOf(spec.particle());
        if (spec.isTimed()) {
            return;
        }
        Class<?> data = particle.getDataType();
        if (!Particle.DustOptions.class.equals(data) && !Particle.DustTransition.class.equals(data)) {
            throw new IllegalArgumentException("the particle " + particle
                    + " carries no colour, so it cannot be a rainbow; use DUST or a life-ticks point");
        }
    }

    public static ParticleOptions live(ParticleSpec spec, int rgb) {
        Objects.requireNonNull(spec, "spec");
        Particle particle = Particle.valueOf(spec.particle());
        Color now = Color.fromRGB(rgb);
        if (Particle.DustTransition.class.equals(particle.getDataType())) {
            return ParticleOptions.dustTransition(now, now, spec.size());
        }
        return ParticleOptions.dust(now, spec.size());
    }

    private static Color colour(@Nullable Integer packed) {
        return packed == null ? DEFAULT_DUST : Color.fromRGB(packed & 0xFFFFFF);
    }
}
