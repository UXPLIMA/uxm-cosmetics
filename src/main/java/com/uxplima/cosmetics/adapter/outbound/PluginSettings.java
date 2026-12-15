package com.uxplima.cosmetics.adapter.outbound;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import org.bukkit.Color;
import org.bukkit.entity.Display;
import org.bukkit.entity.TextDisplay;

import com.uxplima.cosmetics.domain.shape.ParticlePattern;
import com.uxplima.uxmlib.config.HoconConfig;
import com.uxplima.uxmlib.storage.sql.StorageSettings;
import com.uxplima.uxmlib.storage.sync.DataSynchronizers;
import com.uxplima.uxmlib.text.language.LanguageSettings;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.ConfigurationNode;

public final class PluginSettings {

    public static boolean bringUpToDate(Path file, ClassLoader resources) {
        Objects.requireNonNull(file, "file");
        Objects.requireNonNull(resources, "resources");
        if (!Files.isRegularFile(file)) {
            return false;
        }
        return HoconConfig.load(file).mergeDefaults("config.conf", resources);
    }

    public record Animation(Duration tick, double followerSpeed, int maxParticlesPerFrame) {

        public Animation {
            Objects.requireNonNull(tick, "tick");
            if (tick.isZero() || tick.isNegative()) {
                throw new IllegalArgumentException("animation.tick-ms must be positive, got: " + tick);
            }
            if (followerSpeed <= 0d || followerSpeed > 1d) {
                throw new IllegalArgumentException(
                        "animation.follower-speed must be between 0 and 1, got: " + followerSpeed);
            }
            if (maxParticlesPerFrame < 1) {
                throw new IllegalArgumentException(
                        "animation.max-particles-per-frame must be at least 1, got: " + maxParticlesPerFrame);
            }
        }
    }

    public record Economy(
            boolean purchaseEnabled,
            double duplicateRefundFraction,
            String currency,
            String format,
            Duration treasuryWait) {

        public Economy {
            Objects.requireNonNull(currency, "currency");
            Objects.requireNonNull(format, "format");
            Objects.requireNonNull(treasuryWait, "treasuryWait");
            if (duplicateRefundFraction < 0d || duplicateRefundFraction > 1d) {
                throw new IllegalArgumentException(
                        "economy.duplicate-refund-fraction must be between 0 and 1, got: " + duplicateRefundFraction);
            }
            if (currency.isBlank()) {
                throw new IllegalArgumentException("economy.currency names the balance this plugin trades in");
            }
            if (treasuryWait.isZero() || treasuryWait.isNegative()) {
                throw new IllegalArgumentException("economy.treasury-wait-ms must be positive, got: " + treasuryWait);
            }
        }

        public java.text.DecimalFormat formatter() {
            return new java.text.DecimalFormat(format, new java.text.DecimalFormatSymbols(java.util.Locale.ROOT));
        }
    }

    public record Opener(
            boolean enabled, boolean giveOnJoin, int slot, String material, boolean keepOnDeath, String colour) {

        public Opener {
            Objects.requireNonNull(material, "material");
            Objects.requireNonNull(colour, "colour");
            if (slot < 0 || slot > 8) {
                throw new IllegalArgumentException("opener.slot must be a hotbar slot, 0 to 8, got: " + slot);
            }
        }
    }

    public record Roulette(int spins, Duration startInterval, Duration endInterval, String tickSound, String winSound) {

        public Roulette {
            Objects.requireNonNull(startInterval, "startInterval");
            Objects.requireNonNull(endInterval, "endInterval");
            Objects.requireNonNull(tickSound, "tickSound");
            Objects.requireNonNull(winSound, "winSound");
            if (spins < 1) {
                throw new IllegalArgumentException("menu.roulette.spins must be at least 1, got: " + spins);
            }
            if (startInterval.isZero() || startInterval.isNegative()) {
                throw new IllegalArgumentException("menu.roulette.start-interval-ms must be positive");
            }
            if (endInterval.compareTo(startInterval) < 0) {
                throw new IllegalArgumentException(
                        "menu.roulette.end-interval-ms must not be shorter than the start interval");
            }
        }
    }

    public record Menus(Roulette roulette) {

        public Menus {
            Objects.requireNonNull(roulette, "roulette");
        }
    }

    public record HologramLook(
            Display.Billboard billboard,
            TextDisplay.TextAlignment alignment,
            boolean seeThrough,
            boolean textShadow,
            @Nullable Color background,
            @Nullable Color glow,
            int lineWidth,
            float viewRange,
            float scale) {

        public HologramLook {
            Objects.requireNonNull(billboard, "billboard");
            Objects.requireNonNull(alignment, "alignment");
            if (lineWidth < 1) {
                throw new IllegalArgumentException("a sign line width must be positive, got: " + lineWidth);
            }
            if (viewRange <= 0f) {
                throw new IllegalArgumentException("a sign view range must be positive, got: " + viewRange);
            }
            if (scale <= 0f) {
                throw new IllegalArgumentException("a sign scale must be positive, got: " + scale);
            }
        }
    }

    public record Stations(
            double radius,
            StationFiles.Station.Effect effect,
            double hologramHeight,
            HologramLook sign,
            List<String> hologramLines,
            Set<StationClick> clicks) {

        public Stations {
            clicks = Set.copyOf(Objects.requireNonNull(clicks, "clicks"));
            Objects.requireNonNull(effect, "effect");
            Objects.requireNonNull(sign, "sign");
            Objects.requireNonNull(hologramLines, "hologramLines");
            hologramLines = List.copyOf(hologramLines);
            if (radius <= 0d) {
                throw new IllegalArgumentException("station.radius must be positive, got: " + radius);
            }
        }
    }

    public record Effects(
            List<String> equipped,
            List<String> unequipped,
            List<String> unequippedAll,
            List<String> bought,
            List<String> boxWon) {

        public Effects {
            equipped = List.copyOf(Objects.requireNonNull(equipped, "equipped"));
            unequipped = List.copyOf(Objects.requireNonNull(unequipped, "unequipped"));
            unequippedAll = List.copyOf(Objects.requireNonNull(unequippedAll, "unequippedAll"));
            bought = List.copyOf(Objects.requireNonNull(bought, "bought"));
            boxWon = List.copyOf(Objects.requireNonNull(boxWon, "boxWon"));
        }
    }

    public record Snapshot(
            LanguageSettings language,
            StorageSettings storage,
            Duration syncEvery,
            Animation animation,
            Economy economy,
            Opener opener,
            Menus menus,
            Stations stations,
            int gadgetSlot,
            boolean sweepOnStart,
            boolean wildcardPermission,
            Effects effects) {

        public Snapshot {
            Objects.requireNonNull(language, "language");
            Objects.requireNonNull(storage, "storage");
            Objects.requireNonNull(syncEvery, "syncEvery");
            Objects.requireNonNull(animation, "animation");
            Objects.requireNonNull(economy, "economy");
            Objects.requireNonNull(opener, "opener");
            Objects.requireNonNull(menus, "menus");
            Objects.requireNonNull(stations, "stations");
            Objects.requireNonNull(effects, "effects");
            if (gadgetSlot < 0 || gadgetSlot > 8) {
                throw new IllegalArgumentException("gadget.slot must be a hotbar slot, 0 to 8, got: " + gadgetSlot);
            }
        }
    }

    private final Path file;

    private volatile Snapshot current;

    public PluginSettings(Path file) {
        this.file = Objects.requireNonNull(file, "file");
        this.current = read();
    }

    public Snapshot current() {
        return current;
    }

    private final List<Runnable> afterReload = new ArrayList<>();

    public void afterReload(Runnable action) {
        afterReload.add(Objects.requireNonNull(action, "action"));
    }

    public void reload() {
        this.current = read();
        for (Runnable action : afterReload) {
            action.run();
        }
    }

    private Snapshot read() {
        HoconConfig config = HoconConfig.load(file);
        return new Snapshot(
                language(config),
                readStorage(config),
                DataSynchronizers.every(config, "storage"),
                readAnimation(config),
                readEconomy(config),
                readOpener(config),
                readMenus(config),
                readStations(config),
                config.getInt("gadget.slot", 4),
                config.getBoolean("cleanup.sweep-on-start", true),
                config.getBoolean("permissions.wildcard", true),
                readEffects(config));
    }

    private static final String ON_SOUND = "[sound] block.amethyst_block_chime 0.6 1.4";

    private static Effects readEffects(HoconConfig config) {
        return new Effects(
                readActions(config, "equipped", List.of("[message] @equip.done", ON_SOUND)),
                readActions(config, "unequipped", List.of("[message] @unequip.done")),
                readActions(config, "unequipped-all", List.of("[message] @unequip.all")),
                readActions(config, "bought", List.of("[message] @buy.done", "[sound] entity.player.levelup 0.7 1.2")),
                readActions(config, "box-won", List.of("[message] @box.won", "[sound] entity.player.levelup 0.7 1.4")));
    }

    private static List<String> readActions(HoconConfig config, String name, List<String> shipped) {
        if (config.nodeAt("effects", name).virtual()) {
            return shipped;
        }
        return List.copyOf(config.getList("effects." + name, String.class));
    }

    private static StorageSettings readStorage(HoconConfig config) {
        return StorageSettings.read(config, "storage", "cosmetics.db", "uxmcosmetics_");
    }

    private static Animation readAnimation(HoconConfig config) {
        return new Animation(
                Duration.ofMillis(config.getLong("animation.tick-ms", 100L)),
                config.getDouble("animation.follower-speed", 0.35d),
                config.getInt("animation.max-particles-per-frame", 64));
    }

    private static Economy readEconomy(HoconConfig config) {
        return new Economy(
                config.getBoolean("economy.purchase-enabled", true),
                config.getDouble("economy.duplicate-refund-fraction", 0.25d),
                config.getString("economy.currency", "exp"),
                config.getString("economy.format", "#,##0.## 'exp'"),
                Duration.ofMillis(config.getLong("economy.treasury-wait-ms", 250L)));
    }

    private static Opener readOpener(HoconConfig config) {
        return new Opener(
                config.getBoolean("opener.enabled", true),
                config.getBoolean("opener.give-on-join", true),
                config.getInt("opener.slot", 8),
                config.getString("opener.material", "NETHER_STAR"),
                config.getBoolean("opener.keep-on-death", true),
                config.getString("opener.colour", "3"));
    }

    private static Menus readMenus(HoconConfig config) {
        return new Menus(new Roulette(
                config.getInt("menu.roulette.spins", 26),
                Duration.ofMillis(config.getLong("menu.roulette.start-interval-ms", 60L)),
                Duration.ofMillis(config.getLong("menu.roulette.end-interval-ms", 400L)),
                config.getString("menu.roulette.tick-sound", "minecraft:ui.button.click"),
                config.getString("menu.roulette.win-sound", "minecraft:entity.player.levelup")));
    }

    private static Set<StationClick> stationClicks(HoconConfig config) {
        ConfigurationNode node = config.nodeAt("station", "clicks");
        if (node.virtual()) {
            return Set.of(StationClick.RIGHT);
        }
        List<String> words = new ArrayList<>();
        for (ConfigurationNode word : node.childrenList()) {
            String text = word.getString();
            if (text != null) {
                words.add(text);
            }
        }
        return StationClick.read(words);
    }

    private static Stations readStations(HoconConfig config) {
        List<String> lines = new ArrayList<>();
        for (ConfigurationNode line :
                config.nodeAt("station", "hologram", "lines").childrenList()) {
            String text = line.getString();
            if (text != null) {
                lines.add(text);
            }
        }
        return new Stations(
                config.getDouble("station.radius", 1.5d),
                new StationFiles.Station.Effect(
                        config.getString("station.effect.particle", "ELECTRIC_SPARK"),
                        stationPattern(config.getString("station.effect.pattern", "HALO")),
                        config.getDouble("station.effect.radius", 0.6d),
                        config.getDouble("station.effect.height", 0.75d),
                        Duration.ofMillis(config.getLong("station.effect.period-ms", 150L)),
                        config.getString("station.effect.sound", ""),
                        config.getString("station.effect.use-particle", "")),
                config.getDouble("station.hologram.height", 1.6d),
                readSign(config),
                lines,
                stationClicks(config));
    }

    private static HologramLook readSign(HoconConfig config) {
        String path = "station.hologram.appearance.";
        return new HologramLook(
                billboard(config.getString(path + "billboard", "CENTER")),
                alignment(config.getString(path + "alignment", "CENTER")),
                config.getBoolean(path + "seeThrough", false),
                config.getBoolean(path + "textShadow", true),
                colour(config.getString(path + "background", "")),
                colour(config.getString(path + "glow", "")),
                config.getInt(path + "lineWidth", 200),
                (float) config.getDouble(path + "viewRange", 1.0d),
                (float) config.getDouble(path + "scale", 1.0d));
    }

    private static Display.Billboard billboard(String written) {
        try {
            return Display.Billboard.valueOf(written.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            return Display.Billboard.CENTER;
        }
    }

    private static TextDisplay.TextAlignment alignment(String written) {
        try {
            return TextDisplay.TextAlignment.valueOf(written.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            return TextDisplay.TextAlignment.CENTER;
        }
    }

    private static @Nullable Color colour(String written) {
        String hex = written.trim();
        if (hex.isBlank() || "none".equalsIgnoreCase(hex)) {
            return null;
        }
        if ("transparent".equalsIgnoreCase(hex)) {
            return Color.fromARGB(0, 0, 0, 0);
        }
        if (hex.startsWith("#")) {
            hex = hex.substring(1);
        }
        try {
            int packed = (int) Long.parseLong(hex, 16);
            if (hex.length() <= 6) {
                return Color.fromRGB(packed & 0xFFFFFF);
            }
            return Color.fromARGB((packed >> 24) & 0xFF, (packed >> 16) & 0xFF, (packed >> 8) & 0xFF, packed & 0xFF);
        } catch (NumberFormatException notHex) {
            throw new IllegalArgumentException("a station sign colour must be a hex value, got: " + written);
        }
    }

    private static ParticlePattern stationPattern(String written) {
        try {
            return ParticlePattern.valueOf(written.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            return ParticlePattern.HALO;
        }
    }

    private static LanguageSettings language(HoconConfig config) {
        return new LanguageSettings(
                localeOf(config.getString("language.default", "en"), Locale.ENGLISH),
                config.getBoolean("language.follow-client", true),
                forcedLocale(config.getString("language.force", "")));
    }

    private static @Nullable Locale forcedLocale(String tag) {
        return tag.isBlank() ? null : localeOf(tag, Locale.ENGLISH);
    }

    private static Locale localeOf(String tag, Locale fallback) {
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        return locale.getLanguage().isEmpty() ? fallback : locale;
    }
}
