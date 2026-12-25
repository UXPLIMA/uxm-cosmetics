package com.uxplima.cosmetics.adapter.inbound.command;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.StringTokenizer;
import java.util.UUID;
import java.util.function.Supplier;

import org.bukkit.OfflinePlayer;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import com.uxplima.cosmetics.adapter.inbound.EntityCleanup;
import com.uxplima.cosmetics.adapter.inbound.Replies;
import com.uxplima.cosmetics.adapter.outbound.StationFiles;
import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.application.GrantCosmetic;
import com.uxplima.cosmetics.application.RevokeCosmetic;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.box.BoxId;
import com.uxplima.cosmetics.domain.shape.ParticlePattern;
import com.uxplima.uxmlib.command.Sender;
import com.uxplima.uxmlib.command.annotation.SuggestUsing;
import com.uxplima.uxmlib.command.annotation.annotations.Arg;
import com.uxplima.uxmlib.command.annotation.annotations.FromConfig;
import com.uxplima.uxmlib.command.annotation.annotations.Permission;
import com.uxplima.uxmlib.command.annotation.annotations.Subcommand;
import com.uxplima.uxmlib.health.HealthCheck;
import com.uxplima.uxmlib.health.HealthLines;
import com.uxplima.uxmlib.health.HealthReport;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.Nullable;

@FromConfig(value = AdminCommand.KEY, fallbackName = "uxmcosmetics", description = "Manage the cosmetics")
public final class AdminCommand {

    public static final String KEY = "uxmcosmetics";

    private static final int REACH = 6;

    private static final String HERE = "here";

    public interface Stations {

        StationFiles.Station place(String box, String world, int x, int y, int z);

        Optional<StationFiles.Station> byId(String id);

        boolean replace(StationFiles.Station station);

        boolean remove(String id);

        List<StationFiles.Station> current();
    }

    private final Reload reload;
    private final Stations stations;
    private final Catalogues catalogues;
    private final GrantCosmetic grant;
    private final RevokeCosmetic revoke;
    private final EntityCleanup sweeper;
    private final Replies replies;
    private final Messages messages;
    private final Scheduler scheduler;
    private final String version;

    @FunctionalInterface
    public interface Reload {

        void run();
    }

    private final Supplier<List<HealthCheck>> health;

    public AdminCommand(
            Reload reload,
            Stations stations,
            Catalogues catalogues,
            GrantCosmetic grant,
            RevokeCosmetic revoke,
            EntityCleanup sweeper,
            Replies replies,
            Messages messages,
            Scheduler scheduler,
            String version,
            Supplier<List<HealthCheck>> health) {
        this.reload = Objects.requireNonNull(reload, "reload");
        this.stations = Objects.requireNonNull(stations, "stations");
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.grant = Objects.requireNonNull(grant, "grant");
        this.revoke = Objects.requireNonNull(revoke, "revoke");
        this.sweeper = Objects.requireNonNull(sweeper, "sweeper");
        this.replies = Objects.requireNonNull(replies, "replies");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.version = Objects.requireNonNull(version, "version");
        this.health = Objects.requireNonNull(health, "health");
    }

    @Subcommand("")
    @Permission("uxmcosmetics.admin.version")
    public void root(Sender sender) {
        messages.send(sender.bukkit(), Keys.USAGE);
    }

    @FromConfig(value = "grant", fallbackName = "grant", description = "Give a cosmetic to a player, online or not")
    @Permission("uxmcosmetics.admin.grant")
    public void grant(
            Sender sender,
            @Arg("player") OfflinePlayer target,
            @Arg("cosmetic") @SuggestUsing(CosmeticSuggestions.ALL) String id) {
        UUID owner = knownPlayer(sender, target);
        CosmeticId cosmetic = parsed(sender, id);
        if (owner == null || cosmetic == null) {
            return;
        }
        String name = nameOf(target);
        scheduler.async(() -> replies.guarded(
                sender.bukkit(), () -> replies.reportGrant(sender.bukkit(), name, grant.run(owner, cosmetic))));
    }

    @FromConfig(value = "revoke", fallbackName = "revoke", description = "Take a cosmetic from a player")
    @Permission("uxmcosmetics.admin.revoke")
    public void revoke(
            Sender sender,
            @Arg("player") OfflinePlayer target,
            @Arg("cosmetic") @SuggestUsing(CosmeticSuggestions.ALL) String id) {
        UUID owner = knownPlayer(sender, target);
        CosmeticId cosmetic = parsed(sender, id);
        if (owner == null || cosmetic == null) {
            return;
        }
        String name = nameOf(target);
        scheduler.async(() -> replies.guarded(
                sender.bukkit(), () -> replies.reportRevoke(sender.bukkit(), name, revoke.run(owner, cosmetic))));
    }

    @FromConfig(value = "reload", fallbackName = "reload", description = "Reload the config and content files")
    @Permission("uxmcosmetics.admin.reload")
    public void reload(Sender sender) {
        long startedAt = System.nanoTime();
        try {
            reload.run();
        } catch (RuntimeException reloadFailed) {
            messages.send(sender.bukkit(), Keys.RELOAD_FAILED);
            throw reloadFailed;
        }
        long millis = (System.nanoTime() - startedAt) / 1_000_000L;
        messages.send(sender.bukkit(), Keys.RELOADED, Text.placeholder("ms", String.valueOf(millis)));
    }

    @FromConfig(
            value = "cleanup",
            fallbackName = "cleanup",
            description = "Remove followers left behind by their owner")
    @Permission("uxmcosmetics.admin.cleanup")
    public void cleanup(Sender sender) {
        sweeper.sweep(removed ->
                messages.send(sender.bukkit(), Keys.ADMIN_CLEANED, Text.placeholder("count", String.valueOf(removed))));
    }

    @FromConfig(value = "version", fallbackName = "version", description = "Show the plugin version")
    @Permission("uxmcosmetics.admin.version")
    public void version(Sender sender) {
        messages.send(
                sender.bukkit(),
                Keys.VERSION,
                Text.placeholder("version", version),
                Text.placeholder("count", String.valueOf(catalogues.cosmetics().size())));
    }

    @FromConfig(value = "station-add", fallbackName = "station add", description = "Make a block a box station")
    @Permission("uxmcosmetics.admin.station")
    public void stationAdd(
            Sender sender,
            @Arg("box") @SuggestUsing(BoxSuggestions.KEY) String box,
            @Arg(value = "block", optional = true, greedy = true) String block) {
        @Nullable String bound = boxOf(sender, box);
        if (bound == null) {
            return;
        }
        @Nullable StationPlace place = placeOf(sender, block);
        if (place == null) {
            return;
        }
        StationFiles.Station station = stations.place(bound, place.world(), place.x(), place.y(), place.z());
        messages.send(
                sender.bukkit(),
                Keys.STATION_ADDED,
                Text.placeholder("id", station.id()),
                Text.placeholder("box", station.box()),
                Text.placeholder("x", String.valueOf(station.x())),
                Text.placeholder("y", String.valueOf(station.y())),
                Text.placeholder("z", String.valueOf(station.z())));
    }

    @FromConfig(value = "station-set", fallbackName = "station set", description = "Change one setting of a station")
    @Permission("uxmcosmetics.admin.station")
    public void stationSet(
            Sender sender,
            @Arg("station") @SuggestUsing(StationSuggestions.KEY) String id,
            @Arg("piece") @SuggestUsing(StationPieceSuggestions.KEY) String piece,
            @Arg(value = "value", greedy = true) String value) {

        StationFiles.Station station = stations.byId(id).orElse(null);
        if (station == null) {
            messages.send(sender.bukkit(), Keys.STATION_UNKNOWN, Text.placeholder("id", id));
            return;
        }
        String written = value.strip();
        StationFiles.@Nullable Station changed = withPiece(sender, station, piece.toLowerCase(Locale.ROOT), written);
        if (changed == null) {
            return;
        }
        if (!stations.replace(changed)) {
            messages.send(sender.bukkit(), Keys.STATION_UNKNOWN, Text.placeholder("id", station.id()));
            return;
        }
        messages.send(sender.bukkit(), Keys.STATION_UPDATED, Text.placeholder("id", station.id()));
    }

    @FromConfig(value = "station-show", fallbackName = "station show", description = "Show every setting of a station")
    @Permission("uxmcosmetics.admin.station")
    public void stationShow(Sender sender, @Arg("station") @SuggestUsing(StationSuggestions.KEY) String id) {
        StationFiles.Station station = stations.byId(id).orElse(null);
        if (station == null) {
            messages.send(sender.bukkit(), Keys.STATION_UNKNOWN, Text.placeholder("id", id));
            return;
        }
        messages.send(sender.bukkit(), Keys.STATION_SHOW_HEADER, Text.placeholder("id", station.id()));
        line(sender, "box", station.box());
        line(sender, "world", station.world());
        line(sender, "position", station.x() + " " + station.y() + " " + station.z());
        line(sender, "radius", String.valueOf(station.radius()));
        StationFiles.Station.Effect effect = station.effect();
        line(sender, "particle", effect.particle());
        line(sender, "pattern", effect.pattern().name());
        line(sender, "effect-radius", String.valueOf(effect.radius()));
        line(sender, "effect-height", String.valueOf(effect.height()));
        line(sender, "period", effect.period().toMillis() + "ms");
        line(sender, "sound", effect.sound());
        line(sender, "use-particle", effect.useParticle());
        line(sender, "hologram-height", String.valueOf(station.hologram().height()));
        line(sender, "hologram", String.join(" | ", station.hologram().lines()));
    }

    @FromConfig(value = "station-remove", fallbackName = "station remove", description = "Remove a box station")
    @Permission("uxmcosmetics.admin.station")
    public void stationRemove(Sender sender, @Arg("station") String id) {
        if (!stations.remove(id)) {
            messages.send(sender.bukkit(), Keys.STATION_UNKNOWN, Text.placeholder("id", id));
            return;
        }
        messages.send(sender.bukkit(), Keys.STATION_REMOVED, Text.placeholder("id", id));
    }

    private @Nullable StationPlace placeOf(Sender sender, String written) {
        @Nullable Player player = sender.player().orElse(null);
        String wanted = written.strip();
        if (wanted.isBlank() || HERE.equalsIgnoreCase(wanted)) {
            if (player == null) {
                messages.send(sender.bukkit(), Keys.STATION_BLOCK_NEEDED);
                return null;
            }
            Block block = player.getTargetBlockExact(REACH);
            if (block == null || block.getType().isAir()) {
                messages.send(player, Keys.STATION_NO_BLOCK);
                return null;
            }
            return new StationPlace(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
        }

        List<String> words = new ArrayList<>();
        StringTokenizer tokens = new StringTokenizer(wanted);
        while (tokens.hasMoreTokens()) {
            words.add(tokens.nextToken());
        }
        if (words.size() != 3 && words.size() != 4) {
            messages.send(sender.bukkit(), Keys.STATION_INVALID_BLOCK, Text.placeholder("written", wanted));
            return null;
        }
        String world = words.size() == 4
                ? words.get(3)
                : (player == null ? "" : player.getWorld().getName());
        if (world.isBlank()) {
            messages.send(sender.bukkit(), Keys.STATION_WORLD_NEEDED);
            return null;
        }
        try {
            return new StationPlace(
                    world,
                    Integer.parseInt(words.get(0)),
                    Integer.parseInt(words.get(1)),
                    Integer.parseInt(words.get(2)));
        } catch (NumberFormatException notNumbers) {
            messages.send(sender.bukkit(), Keys.STATION_INVALID_BLOCK, Text.placeholder("written", wanted));
            return null;
        }
    }

    private StationFiles.@Nullable Station withPiece(
            Sender sender, StationFiles.Station station, String piece, String written) {
        switch (piece) {
            case "box" -> {
                @Nullable String box = boxOf(sender, written);
                return box == null ? null : station.withBox(box);
            }
            case "position" -> {
                @Nullable StationPlace place = placeOf(sender, written);
                return place == null ? null : station.at(place.world(), place.x(), place.y(), place.z());
            }
            case "radius" -> {
                @Nullable Double radius = positive(sender, written);
                return radius == null ? null : station.withRadius(radius);
            }
            case "period" -> {
                @Nullable Double millis =
                        positive(sender, written.toLowerCase(Locale.ROOT).replace("ms", ""));
                return millis == null
                        ? null
                        : station.withEffect(station.effect().withPeriod(Duration.ofMillis((long) (double) millis)));
            }
            case "particle" -> {
                return station.withEffect(station.effect().withParticle(written.toUpperCase(Locale.ROOT)));
            }
            case "pattern" -> {
                ParticlePattern pattern = figureOf(written);
                if (pattern == null) {
                    messages.send(sender.bukkit(), Keys.STATION_NO_SUCH_PIECE, Text.placeholder("piece", written));
                    return null;
                }
                return station.withEffect(station.effect().withPattern(pattern));
            }
            case "effect-radius" -> {
                @Nullable Double radius = positive(sender, written);
                return radius == null
                        ? null
                        : station.withEffect(station.effect().withRadius(radius));
            }
            case "effect-height" -> {
                @Nullable Double height = number(sender, written);
                return height == null
                        ? null
                        : station.withEffect(station.effect().withHeight(height));
            }
            case "sound" -> {
                return station.withEffect(station.effect().withSound(silent(written) ? "" : written.strip()));
            }
            case "use-particle" -> {
                return station.withEffect(station.effect()
                        .withUseParticle(silent(written) ? "" : written.strip().toUpperCase(Locale.ROOT)));
            }
            case "hologram-height" -> {
                @Nullable Double height = number(sender, written);
                return height == null
                        ? null
                        : station.withHologram(station.hologram().withHeight(height));
            }
            case "hologram" -> {
                return station.withHologram(station.hologram().withLines(hologramLines(written)));
            }
            default -> {
                messages.send(sender.bukkit(), Keys.STATION_NO_SUCH_PIECE, Text.placeholder("piece", piece));
                return null;
            }
        }
    }

    private @Nullable String boxOf(Sender sender, String written) {
        String wanted = written.strip();
        if (StationFiles.Station.EVERY_BOX.equalsIgnoreCase(wanted)) {
            return StationFiles.Station.EVERY_BOX;
        }
        BoxId box = BoxId.parse(wanted)
                .filter(parsed -> catalogues.boxes().find(parsed).isPresent())
                .orElse(null);
        if (box == null) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_BOX, Text.placeholder("id", wanted));
            return null;
        }
        return box.value();
    }

    private static @Nullable ParticlePattern figureOf(String written) {
        try {
            return ParticlePattern.valueOf(written.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException unknown) {
            return null;
        }
    }

    private static boolean silent(String written) {
        return written.isBlank() || "none".equalsIgnoreCase(written.strip());
    }

    private static List<String> hologramLines(String written) {
        if ("none".equalsIgnoreCase(written)) {
            return List.of();
        }
        List<String> lines = new ArrayList<>();
        StringTokenizer bars = new StringTokenizer(written, "|");
        while (bars.hasMoreTokens()) {
            String line = bars.nextToken().strip();
            if (!line.isEmpty()) {
                lines.add(line);
            }
        }
        return List.copyOf(lines);
    }

    private @Nullable Double number(Sender sender, String written) {
        try {
            return Double.parseDouble(written.strip());
        } catch (NumberFormatException notANumber) {
            messages.send(sender.bukkit(), Keys.STATION_NOT_A_NUMBER, Text.placeholder("written", written));
            return null;
        }
    }

    private @Nullable Double positive(Sender sender, String written) {
        @Nullable Double value = number(sender, written);
        if (value == null) {
            return null;
        }
        if (value <= 0.0d) {
            messages.send(sender.bukkit(), Keys.STATION_NOT_A_NUMBER, Text.placeholder("written", written));
            return null;
        }
        return value;
    }

    private void line(Sender sender, String piece, String value) {
        messages.send(
                sender.bukkit(),
                Keys.STATION_SHOW_LINE,
                Text.placeholder("piece", piece),
                Text.placeholder("setting", value));
    }

    private record StationPlace(String world, int x, int y, int z) {}

    @FromConfig(value = "station", fallbackName = "station", description = "List the box stations")
    @Permission("uxmcosmetics.admin.station")
    public void station(Sender sender) {
        stationList(sender);
    }

    @FromConfig(value = "station-list", fallbackName = "station list", description = "List the box stations")
    @Permission("uxmcosmetics.admin.station")
    public void stationList(Sender sender) {
        List<StationFiles.Station> all = stations.current();
        if (all.isEmpty()) {
            messages.send(sender.bukkit(), Keys.STATION_LIST_EMPTY);
            return;
        }
        messages.send(sender.bukkit(), Keys.STATION_LIST_HEADER);
        for (StationFiles.Station station : all) {
            messages.send(
                    sender.bukkit(),
                    Keys.STATION_LIST_LINE,
                    Text.placeholder("id", station.id()),
                    Text.placeholder("box", station.box()),
                    Text.placeholder("world", station.world()),
                    Text.placeholder("x", String.valueOf(station.x())),
                    Text.placeholder("y", String.valueOf(station.y())),
                    Text.placeholder("z", String.valueOf(station.z())));
        }
    }

    private @Nullable UUID knownPlayer(Sender sender, OfflinePlayer target) {
        if (!target.hasPlayedBefore() && !target.isOnline()) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_PLAYER);
            return null;
        }
        return target.getUniqueId();
    }

    private @Nullable CosmeticId parsed(Sender sender, String id) {
        CosmeticId cosmetic = CosmeticId.parse(id).orElse(null);
        if (cosmetic == null) {
            messages.send(sender.bukkit(), Keys.UNKNOWN_COSMETIC, Text.placeholder("id", id));
        }
        return cosmetic;
    }

    private static String nameOf(OfflinePlayer target) {
        String name = target.getName();
        return name == null ? target.getUniqueId().toString() : name;
    }

    @FromConfig(value = "doctor", fallbackName = "doctor", description = "Check the plugin and list any problem")
    @Permission("uxmcosmetics.admin.doctor")
    public void doctor(Sender sender) {
        messages.send(sender.bukkit(), Keys.DOCTOR_HEADER);
        scheduler.async(() -> say(sender, HealthReport.run(health.get())));
    }

    private void say(Sender sender, HealthReport report) {
        HealthLines lines = new HealthLines(messages, Keys.DOCTOR_CHECKS);
        for (HealthReport.Entry entry : report.entries()) {
            messages.send(
                    sender.bukkit(),
                    switch (entry.result().status()) {
                        case OK -> Keys.DOCTOR_OK;
                        case WARN -> Keys.DOCTOR_WARN;
                        case FAIL -> Keys.DOCTOR_FAIL;
                    },
                    Text.component("check", lines.name(sender.bukkit(), entry)),
                    Text.component("said", lines.said(sender.bukkit(), entry)));
        }
        messages.send(sender.bukkit(), report.hasFailure() ? Keys.DOCTOR_UNWELL : Keys.DOCTOR_WELL);
    }
}
