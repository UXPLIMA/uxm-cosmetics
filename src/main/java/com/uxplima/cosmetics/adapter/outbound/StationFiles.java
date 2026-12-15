package com.uxplima.cosmetics.adapter.outbound;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import com.uxplima.cosmetics.domain.shape.ParticlePattern;
import com.uxplima.uxmlib.config.HoconConfig;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurationNode;

public final class StationFiles {

    public static final String FILE = "stations.conf";

    public record Station(
            String id, String box, String world, int x, int y, int z, double radius, Effect effect, Hologram hologram) {

        public static final String EVERY_BOX = "all";

        public Station {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(box, "box");
            Objects.requireNonNull(world, "world");
            Objects.requireNonNull(effect, "effect");
            Objects.requireNonNull(hologram, "hologram");
            if (id.isBlank()) {
                throw new IllegalArgumentException("a station needs an id");
            }
            if (radius <= 0d) {
                throw new IllegalArgumentException("a station radius must be positive, got: " + radius);
            }
        }

        public boolean opensEveryBox() {
            return EVERY_BOX.equalsIgnoreCase(box);
        }

        public double centreX() {
            return x + 0.5d;
        }

        public double centreY() {
            return y + 0.5d;
        }

        public double centreZ() {
            return z + 0.5d;
        }

        public Station withBox(String otherBox) {
            return new Station(id, otherBox, world, x, y, z, radius, effect, hologram);
        }

        public Station at(String otherWorld, int blockX, int blockY, int blockZ) {
            return new Station(id, box, otherWorld, blockX, blockY, blockZ, radius, effect, hologram);
        }

        public Station withRadius(double otherRadius) {
            return new Station(id, box, world, x, y, z, otherRadius, effect, hologram);
        }

        public Station withEffect(Effect otherEffect) {
            return new Station(id, box, world, x, y, z, radius, otherEffect, hologram);
        }

        public Station withHologram(Hologram otherHologram) {
            return new Station(id, box, world, x, y, z, radius, effect, otherHologram);
        }

        public boolean covers(String otherWorld, int blockX, int blockY, int blockZ) {
            if (!world.equals(otherWorld)) {
                return false;
            }
            double dx = blockX - (double) x;
            double dy = blockY - (double) y;
            double dz = blockZ - (double) z;
            return dx * dx + dy * dy + dz * dz <= radius * radius;
        }

        public record Effect(
                String particle,
                ParticlePattern pattern,
                double radius,
                double height,
                Duration period,
                String sound,
                String useParticle) {

            public Effect {
                Objects.requireNonNull(particle, "particle");
                Objects.requireNonNull(pattern, "pattern");
                Objects.requireNonNull(period, "period");
                Objects.requireNonNull(sound, "sound");
                Objects.requireNonNull(useParticle, "useParticle");
                if (radius <= 0d) {
                    throw new IllegalArgumentException("a station effect radius must be positive, got: " + radius);
                }
                if (period.isZero() || period.isNegative()) {
                    throw new IllegalArgumentException("a station period must be positive, got: " + period);
                }
            }

            public Effect withParticle(String other) {
                return new Effect(other, pattern, radius, height, period, sound, useParticle);
            }

            public Effect withPattern(ParticlePattern other) {
                return new Effect(particle, other, radius, height, period, sound, useParticle);
            }

            public Effect withRadius(double other) {
                return new Effect(particle, pattern, other, height, period, sound, useParticle);
            }

            public Effect withHeight(double other) {
                return new Effect(particle, pattern, radius, other, period, sound, useParticle);
            }

            public Effect withPeriod(Duration other) {
                return new Effect(particle, pattern, radius, height, other, sound, useParticle);
            }

            public Effect withSound(String other) {
                return new Effect(particle, pattern, radius, height, period, other, useParticle);
            }

            public Effect withUseParticle(String other) {
                return new Effect(particle, pattern, radius, height, period, sound, other);
            }
        }

        public record Hologram(List<String> lines, double height) {

            public Hologram {
                Objects.requireNonNull(lines, "lines");
                lines = List.copyOf(lines);
            }

            public Hologram withLines(List<String> other) {
                return new Hologram(other, height);
            }

            public Hologram withHeight(double other) {
                return new Hologram(lines, other);
            }
        }
    }

    private final Path file;
    private final Logger logger;
    private volatile List<Station> stations = List.of();

    public StationFiles(Path file, Logger logger) {
        this.file = Objects.requireNonNull(file, "file");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public List<Station> current() {
        return stations;
    }

    public void reload() {
        stations = read();
    }

    public Optional<Station> covering(String world, int x, int y, int z) {
        Objects.requireNonNull(world, "world");
        for (Station station : stations) {
            if (station.covers(world, x, y, z)) {
                return Optional.of(station);
            }
        }
        return Optional.empty();
    }

    public Optional<Station> byId(String id) {
        Objects.requireNonNull(id, "id");
        String wanted = id.trim().toLowerCase(Locale.ROOT);
        for (Station station : stations) {
            if (station.id().equals(wanted)) {
                return Optional.of(station);
            }
        }
        return Optional.empty();
    }

    public boolean add(Station station) {
        Objects.requireNonNull(station, "station");
        if (byId(station.id()).isPresent()) {
            return false;
        }
        List<Station> next = new ArrayList<>(stations);
        next.add(station);
        write(next);
        return true;
    }

    public boolean replace(Station station) {
        Objects.requireNonNull(station, "station");
        Station found = byId(station.id()).orElse(null);
        if (found == null) {
            return false;
        }
        List<Station> next = new ArrayList<>(stations);
        next.set(next.indexOf(found), station);
        write(next);
        return true;
    }

    public boolean remove(String id) {
        Objects.requireNonNull(id, "id");
        Station found = byId(id).orElse(null);
        if (found == null) {
            return false;
        }
        List<Station> next = new ArrayList<>(stations);
        next.remove(found);
        write(next);
        return true;
    }

    public String freeId(String box) {
        Objects.requireNonNull(box, "box");
        String base = box.trim().toLowerCase(Locale.ROOT);
        for (int suffix = 1; ; suffix++) {
            String candidate = base + "-" + suffix;
            if (byId(candidate).isEmpty()) {
                return candidate;
            }
        }
    }

    private List<Station> read() {
        List<Station> loaded = new ArrayList<>();
        HoconConfig config = HoconConfig.load(file);
        for (ConfigurationNode node : config.nodeAt("stations").childrenList()) {
            String id = node.node("id").getString("");
            try {
                loaded.add(readStation(node));
            } catch (RuntimeException broken) {
                logger.warn(
                        "Dropping the station {} in {}: {}", id.isBlank() ? "(no id)" : id, FILE, broken.getMessage());
            }
        }
        logger.info("Loaded {} box stations", loaded.size());
        return List.copyOf(loaded);
    }

    private static Station readStation(ConfigurationNode node) {
        ConfigurationNode hologram = node.node("hologram");
        ConfigurationNode effect = node.node("effect");
        return new Station(
                node.node("id").getString("").trim().toLowerCase(Locale.ROOT),
                node.node("box").getString(""),
                node.node("world").getString("world"),
                node.node("x").getInt(0),
                node.node("y").getInt(64),
                node.node("z").getInt(0),
                node.node("radius").getDouble(1.0d),
                readEffect(effect, node),
                new Station.Hologram(
                        lines(hologram.node("lines")), hologram.node("height").getDouble(1.6d)));
    }

    private static Station.Effect readEffect(ConfigurationNode effect, ConfigurationNode station) {
        return new Station.Effect(
                effect.node("particle").getString(station.node("particle").getString("ELECTRIC_SPARK")),
                pattern(effect.node("pattern").getString("HALO")),
                effect.node("radius").getDouble(0.6d),
                effect.node("height").getDouble(0.75d),
                Duration.ofMillis(effect.node("period-ms")
                        .getLong(station.node("period-ms").getLong(150L))),
                effect.node("sound").getString(""),
                effect.node("use-particle").getString(""));
    }

    private static ParticlePattern pattern(String written) {
        try {
            return ParticlePattern.valueOf(written.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            return ParticlePattern.HALO;
        }
    }

    private static List<String> lines(ConfigurationNode node) {
        List<String> lines = new ArrayList<>();
        for (ConfigurationNode line : node.childrenList()) {
            String text = line.getString();
            if (text != null) {
                lines.add(text);
            }
        }
        return lines;
    }

    private void write(List<Station> next) {
        StringBuilder out = new StringBuilder(header());
        out.append("stations = [");
        for (Station station : next) {
            out.append(System.lineSeparator());
            append(out, station);
        }
        out.append(next.isEmpty() ? "]" : System.lineSeparator() + "]").append(System.lineSeparator());
        try {
            Files.createDirectories(Objects.requireNonNull(file.getParent(), "the data folder"));
            Files.writeString(file, out.toString(), StandardCharsets.UTF_8);
        } catch (IOException unwritable) {
            throw new IllegalStateException("cannot write " + file, unwritable);
        }
        stations = List.copyOf(next);
    }

    private String header() {
        if (!Files.isRegularFile(file)) {
            return "";
        }
        StringBuilder head = new StringBuilder();
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String trimmed = line.strip();
                if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                    break;
                }
                head.append(line).append(System.lineSeparator());
            }
        } catch (IOException unreadable) {
            logger.warn("Cannot read the header of {}; it is written without one", FILE, unreadable);
            return "";
        }
        return head.toString();
    }

    private static void append(StringBuilder out, Station station) {
        String eol = System.lineSeparator();
        out.append("  {").append(eol);
        out.append("    id        = ").append(quoted(station.id())).append(eol);
        out.append("    box       = ").append(quoted(station.box())).append(eol);
        out.append("    world     = ").append(quoted(station.world())).append(eol);
        out.append("    x         = ").append(station.x()).append(eol);
        out.append("    y         = ").append(station.y()).append(eol);
        out.append("    z         = ").append(station.z()).append(eol);
        out.append("    radius    = ").append(station.radius()).append(eol);
        Station.Effect effect = station.effect();
        out.append("    effect {").append(eol);
        out.append("      particle     = ").append(quoted(effect.particle())).append(eol);
        out.append("      pattern      = ")
                .append(quoted(effect.pattern().name()))
                .append(eol);
        out.append("      radius       = ").append(effect.radius()).append(eol);
        out.append("      height       = ").append(effect.height()).append(eol);
        out.append("      period-ms    = ").append(effect.period().toMillis()).append(eol);
        out.append("      sound        = ").append(quoted(effect.sound())).append(eol);
        out.append("      use-particle = ").append(quoted(effect.useParticle())).append(eol);
        out.append("    }").append(eol);
        out.append("    hologram {").append(eol);
        out.append("      height = ").append(station.hologram().height()).append(eol);
        out.append("      lines = [").append(eol);
        for (String line : station.hologram().lines()) {
            out.append("        ").append(quoted(line)).append(eol);
        }
        out.append("      ]").append(eol);
        out.append("    }").append(eol);
        out.append("  }");
    }

    private static String quoted(String value) {
        return '"' + value.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }
}
