package com.uxplima.cosmetics.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.UnaryOperator;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.entity.EntityType;

import com.uxplima.cosmetics.adapter.outbound.effect.ParticleSpecs;
import com.uxplima.cosmetics.domain.Catalogue;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Money;
import com.uxplima.cosmetics.domain.Rarity;
import com.uxplima.cosmetics.domain.shape.Attachment;
import com.uxplima.cosmetics.domain.shape.BannerPatternSpec;
import com.uxplima.cosmetics.domain.shape.BurstFigure;
import com.uxplima.cosmetics.domain.shape.BurstStep;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.cosmetics.domain.shape.Dress;
import com.uxplima.cosmetics.domain.shape.GadgetAction;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.cosmetics.domain.shape.ParticlePattern;
import com.uxplima.cosmetics.domain.shape.ParticleSpec;
import com.uxplima.cosmetics.domain.shape.Push;
import com.uxplima.cosmetics.domain.shape.WornSlot;
import com.uxplima.uxmlib.config.HoconConfig;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.configurate.ConfigurationNode;

public final class CosmeticFiles {

    public static final String FOLDER = "categories";

    private final Path folder;
    private final UnaryOperator<String> style;
    private final Logger logger;

    public CosmeticFiles(Path folder, UnaryOperator<String> style, Logger logger) {
        this.folder = Objects.requireNonNull(folder, "folder");
        this.style = Objects.requireNonNull(style, "style");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    public Catalogue load() {
        List<Cosmetic> cosmetics = new ArrayList<>();
        for (Category category : Category.values()) {
            Path file = folder.resolve(category.id() + ".conf");
            if (!Files.isRegularFile(file)) {
                continue;
            }
            try {
                cosmetics.addAll(readCategory(category, HoconConfig.load(file)));
            } catch (RuntimeException unreadable) {
                logger.warn("Cannot read the cosmetics in {}; that category is empty", file, unreadable);
            }
        }
        Catalogue catalogue = new Catalogue(cosmetics);
        logger.info("Loaded {} cosmetics across {} categories", catalogue.size(), Category.values().length);
        return catalogue;
    }

    private List<Cosmetic> readCategory(Category category, HoconConfig config) {
        List<Cosmetic> loaded = new ArrayList<>();
        for (ConfigurationNode node : config.nodeAt("cosmetics").childrenList()) {
            String rawId = node.node("id").getString("");
            try {
                loaded.add(readCosmetic(category, node));
            } catch (RuntimeException broken) {
                logger.warn(
                        "Dropping the cosmetic {} in {}.conf: {}",
                        rawId.isBlank() ? "(no id)" : rawId,
                        category.id(),
                        broken.getMessage());
            }
        }
        return loaded;
    }

    private Cosmetic readCosmetic(Category category, ConfigurationNode node) {
        CosmeticId id = new CosmeticId(node.node("id").getString(""));
        String name = style.apply(node.node("name").getString(id.value()));
        String description = style.apply(node.node("description").getString(""));
        Rarity rarity = Rarity.byId(node.node("rarity").getString("common"))
                .orElseThrow(() -> new IllegalArgumentException(
                        "unknown rarity: " + node.node("rarity").getString("")));
        Money price = new Money(Math.max(0d, node.node("price").getDouble(0d)));
        String permission = node.node("permission").getString("uxmcosmetics." + category.id() + "." + id.value());

        CosmeticShape shape =
                switch (category.family()) {
                    case PARTICLE -> readParticles(category, node);
                    case FOLLOWER -> readFollower(category, node);
                    case WORN -> readWorn(node);
                    case BURST -> readBurst(node);
                };
        ConfigurationNode icon = node.node("icon");
        return new Cosmetic(
                id,
                category,
                name,
                description,
                icon.virtual() || icon.empty() ? preview(shape) : readItem(icon, "STONE"),
                rarity,
                price,
                permission,
                shape);
    }

    private static ItemSpec preview(CosmeticShape shape) {
        ItemSpec item =
                switch (shape) {
                    case CosmeticShape.Worn worn ->
                        worn.pieces().values().iterator().next();
                    case CosmeticShape.Burst burst -> burst.item();
                    case CosmeticShape.Follower follower -> follower.item();
                    case CosmeticShape.Particles ignored -> null;
                };
        return item == null ? ItemSpec.of("STONE") : item;
    }

    private static CosmeticShape.Particles readParticles(Category category, ConfigurationNode node) {
        ParticlePattern pattern = enumOf(
                ParticlePattern.class,
                node.node("pattern").getString(defaultPattern(category).name()));
        ParticleSpec particle = readParticle(node.node("particle"));
        return new CosmeticShape.Particles(
                particle,
                pattern,
                node.node("radius").getDouble(defaultRadius(pattern)),
                node.node("points").getInt(defaultPoints(pattern)),
                node.node("height").getDouble(defaultHeight(pattern)),
                Duration.ofMillis(node.node("period-ms").getLong(100L)),
                node.node("follow").getBoolean(particle.isTimed()));
    }

    private static CosmeticShape.Follower readFollower(Category category, ConfigurationNode node) {
        String entity = node.node("entity").getString("ALLAY").toUpperCase(Locale.ROOT);
        EntityType.valueOf(entity);

        Attachment attachment = enumOf(
                Attachment.class,
                node.node("attachment").getString(defaultAttachment(category).name()));
        ConfigurationNode offset = node.node("offset");
        ConfigurationNode item = node.node("item");
        ConfigurationNode dress = node.node("dress");
        ConfigurationNode aura = node.node("aura");
        return new CosmeticShape.Follower(
                entity,
                attachment,
                offset.node("side").getDouble(defaultOffsetSide(attachment)),
                offset.node("up").getDouble(defaultOffsetUp(attachment)),
                offset.node("back").getDouble(defaultOffsetBack(attachment)),
                node.node("baby").getBoolean(false),
                node.node("glowing").getBoolean(false),
                node.node("lead").getBoolean(attachment == Attachment.FLOAT),
                item.virtual() || item.empty() ? null : readItem(item, "STONE"),
                node.node("scale").getDouble(1.0d),
                dress.virtual() || dress.empty() ? null : readDress(dress),
                aura.virtual() || aura.empty() ? null : readParticle(aura));
    }

    private static Dress readDress(ConfigurationNode node) {
        return new Dress(
                text(node.node("color")),
                text(node.node("style")),
                text(node.node("armor")),
                node.node("rainbow").getBoolean(false));
    }

    private static @Nullable String text(ConfigurationNode node) {
        String written = node.getString("");
        return written.isBlank() ? null : written.toUpperCase(Locale.ROOT);
    }

    private static CosmeticShape.Worn readWorn(ConfigurationNode node) {
        Map<WornSlot, ItemSpec> pieces = new EnumMap<>(WornSlot.class);
        ConfigurationNode slots = node.node("pieces");
        for (WornSlot slot : WornSlot.values()) {
            ConfigurationNode piece = slots.node(slot.id());
            if (piece.virtual() || piece.empty()) {
                continue;
            }
            pieces.put(slot, readItem(piece, "LEATHER_HELMET"));
        }
        if (pieces.isEmpty()) {
            pieces.put(WornSlot.HEAD, readItem(node.node("item"), "LEATHER_HELMET"));
        }
        return new CosmeticShape.Worn(pieces);
    }

    private static CosmeticShape.Burst readBurst(ConfigurationNode node) {
        List<BurstStep> steps = new ArrayList<>();
        for (ConfigurationNode step : node.node("steps").childrenList()) {
            steps.add(new BurstStep(
                    readParticle(step.node("particle")),
                    enumOf(BurstFigure.class, step.node("figure").getString("RING")),
                    step.node("radius").getDouble(1.0d),
                    step.node("height").getDouble(1.0d),
                    Duration.ofMillis(step.node("delay-ms").getLong(0L))));
        }
        if (steps.isEmpty()) {
            steps.add(new BurstStep(readParticle(node.node("particle")), BurstFigure.RING, 1.0d, 1.0d, Duration.ZERO));
        }
        ConfigurationNode item = node.node("item");
        ConfigurationNode push = node.node("push");
        ConfigurationNode bubble = node.node("bubble");
        return new CosmeticShape.Burst(
                steps,
                node.node("sound").getString(),
                (float) node.node("volume").getDouble(1.0d),
                (float) node.node("pitch").getDouble(1.0d),
                Duration.ofMillis(node.node("cooldown-ms").getLong(0L)),
                item.virtual() || item.empty() ? null : readItem(item, "FIREWORK_ROCKET"),
                push.virtual() || push.empty() ? null : readPush(push),
                bubble.virtual() || bubble.empty() ? null : readBubble(bubble),
                readAction(node.node("action")));
    }

    private static @Nullable GadgetAction readAction(ConfigurationNode node) {
        String named = node.getString("").trim();
        if (named.isEmpty()) {
            return null;
        }
        return GadgetAction.byId(named)
                .orElseThrow(() -> new IllegalArgumentException("unknown gadget action: " + named));
    }

    private static CosmeticShape.Bubble readBubble(ConfigurationNode node) {
        return new CosmeticShape.Bubble(
                readItem(node.node("item"), "PAPER"),
                Duration.ofMillis(node.node("ms").getLong(4000L)),
                node.node("height").getDouble(2.4d));
    }

    private static Push readPush(ConfigurationNode node) {
        return new Push(node.node("forward").getDouble(0d), node.node("up").getDouble(0d));
    }

    private static ParticleSpec readParticle(ConfigurationNode node) {
        String type = node.node("type").getString("FLAME").toUpperCase(Locale.ROOT);
        Particle.valueOf(type);
        boolean rainbow = isRainbow(node.node("color-from"));
        return fed(new ParticleSpec(
                type,
                rainbow ? null : colour(node.node("color-from")),
                colour(node.node("color-to")),
                (float) node.node("size").getDouble(1.0d),
                node.node("count").getInt(1),
                node.node("spread").getDouble(0d),
                node.node("speed").getDouble(0d),
                node.node("life-ticks").getInt(0),
                rainbow));
    }

    private static ParticleSpec fed(ParticleSpec spec) {
        if (spec.isLive()) {
            ParticleSpecs.resolveLive(spec);
        } else if (!spec.isTimed()) {
            ParticleSpecs.resolve(spec);
        }
        return spec;
    }

    private static boolean isRainbow(ConfigurationNode node) {
        return "rainbow".equalsIgnoreCase(node.getString("").trim());
    }

    private static ItemSpec readItem(ConfigurationNode node, String fallbackMaterial) {
        if (node.virtual() || node.empty()) {
            return ItemSpec.of(requireMaterial(fallbackMaterial));
        }
        if (node.isMap()) {
            List<BannerPatternSpec> patterns = new ArrayList<>();
            for (ConfigurationNode pattern : node.node("patterns").childrenList()) {
                patterns.add(new BannerPatternSpec(
                        pattern.node("pattern").getString("BASE"),
                        pattern.node("color").getString("WHITE")));
            }
            boolean rainbow = isRainbow(node.node("color"));
            return new ItemSpec(
                    requireMaterial(node.node("material").getString(fallbackMaterial)),
                    rainbow ? null : colour(node.node("color")),
                    node.node("custom-model-data").virtual()
                            ? null
                            : node.node("custom-model-data").getInt(0),
                    node.node("skull-texture").getString(),
                    patterns,
                    rainbow);
        }
        return ItemSpec.of(requireMaterial(node.getString(fallbackMaterial)));
    }

    private static @Nullable Integer colour(ConfigurationNode node) {
        if (node.virtual() || node.empty()) {
            return null;
        }
        String raw = node.getString("").trim();
        if (raw.isEmpty()) {
            return null;
        }
        if (raw.startsWith("#")) {
            return Integer.parseInt(raw.substring(1), 16);
        }
        return Integer.decode(raw);
    }

    private static String requireMaterial(String name) {
        Material material = Material.matchMaterial(name);
        if (material == null) {
            throw new IllegalArgumentException("unknown material: " + name);
        }
        return material.name();
    }

    private static <E extends Enum<E>> E enumOf(Class<E> type, String name) {
        return Enum.valueOf(type, name.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
    }

    private static ParticlePattern defaultPattern(Category category) {
        return switch (category) {
            case HALO -> ParticlePattern.HALO;
            case CLOAK -> ParticlePattern.CLOAK;
            default -> ParticlePattern.TRAIL;
        };
    }

    private static Attachment defaultAttachment(Category category) {
        return switch (category) {
            case BALLOON -> Attachment.FLOAT;
            case MOUNT -> Attachment.RIDE;
            case MORPH -> Attachment.DISGUISE;
            default -> Attachment.FOLLOW;
        };
    }

    private static double defaultRadius(ParticlePattern pattern) {
        return switch (pattern) {
            case TRAIL -> 0d;
            case CLOAK -> 0.35d;
            case WINGS -> 0.45d;
            case HALO, ORBIT, HELIX -> 0.6d;
        };
    }

    private static int defaultPoints(ParticlePattern pattern) {
        return switch (pattern) {
            case TRAIL -> 1;
            case CLOAK -> 6;
            case WINGS -> 6;
            case HALO -> 12;
            case ORBIT, HELIX -> 16;
        };
    }

    private static double defaultHeight(ParticlePattern pattern) {
        return switch (pattern) {
            case TRAIL -> 0.1d;
            case CLOAK -> 1.4d;
            case WINGS -> 1.35d;
            case HALO -> 2.2d;
            case ORBIT -> 1.0d;
            case HELIX -> 0d;
        };
    }

    private static double defaultOffsetSide(Attachment attachment) {
        return attachment == Attachment.FOLLOW ? 0.6d : 0d;
    }

    private static double defaultOffsetUp(Attachment attachment) {
        return switch (attachment) {
            case FLOAT -> 2.4d;
            case FOLLOW, RIDE, DISGUISE -> 0d;
        };
    }

    private static double defaultOffsetBack(Attachment attachment) {
        return attachment == Attachment.FOLLOW ? 1.1d : 0d;
    }
}
