package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Player;

import net.kyori.adventure.text.Component;

import com.uxplima.cosmetics.adapter.outbound.PluginSettings;
import com.uxplima.cosmetics.adapter.outbound.StationFiles;
import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.application.message.CosmeticText;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.domain.box.BoxId;
import com.uxplima.uxmlib.packet.display.HologramAppearance;
import com.uxplima.uxmlib.packet.display.HologramPackets;
import com.uxplima.uxmlib.packet.display.PacketHologram;
import com.uxplima.uxmlib.scheduler.Scheduler;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import org.slf4j.Logger;

public final class StationHolograms implements AnimationClock.Participant, AutoCloseable {

    private static final long CHECK_FRAMES = 100L;

    private static final String BOX_TOKEN = "{box}";

    private final Server server;
    private final Scheduler scheduler;
    private final HologramPackets packets;
    private final Supplier<List<StationFiles.Station>> stations;
    private final Supplier<Styler> styler;
    private final Supplier<Messages> messages;
    private final Catalogues catalogues;
    private final Supplier<PluginSettings.HologramLook> look;
    private final Logger logger;
    private final Map<String, PacketHologram> shown = new ConcurrentHashMap<>();

    public StationHolograms(
            Server server,
            Scheduler scheduler,
            HologramPackets packets,
            Supplier<List<StationFiles.Station>> stations,
            Supplier<Styler> styler,
            Supplier<Messages> messages,
            Catalogues catalogues,
            Supplier<PluginSettings.HologramLook> look,
            Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.packets = Objects.requireNonNull(packets, "packets");
        this.stations = Objects.requireNonNull(stations, "stations");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.look = Objects.requireNonNull(look, "look");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public void tick(long frame) {
        if (frame % CHECK_FRAMES != 0L) {
            return;
        }
        ensure();
    }

    public void ensure() {
        HologramAppearance appearance = appearanceOf(look.get());
        for (StationFiles.Station station : stations.get()) {
            if (station.hologram().lines().isEmpty() || shown.containsKey(station.id())) {
                continue;
            }
            World world = server.getWorld(station.world());
            if (world == null) {
                continue;
            }
            shown.computeIfAbsent(
                    station.id(),
                    id -> PacketHologram.show(
                            packets,
                            scheduler,
                            anchorOf(world, station),
                            appearance,
                            viewer -> List.of(textOf(station, viewer))));
        }
    }

    public void forget(String id) {
        Objects.requireNonNull(id, "id");
        PacketHologram hologram = shown.remove(id);
        if (hologram == null) {
            return;
        }
        try {
            hologram.remove();
        } catch (RuntimeException refused) {
            logger.warn("Could not remove the sign of the station {}", id, refused);
        }
    }

    @Override
    public void close() {
        for (String id : List.copyOf(shown.keySet())) {
            forget(id);
        }
    }

    private static Location anchorOf(World world, StationFiles.Station station) {
        return new Location(
                world, station.centreX(), station.centreY() + station.hologram().height(), station.centreZ());
    }

    private static HologramAppearance appearanceOf(PluginSettings.HologramLook style) {
        HologramAppearance appearance = HologramAppearance.defaults()
                .withBillboard(style.billboard())
                .withAlignment(style.alignment())
                .withSeeThrough(style.seeThrough())
                .withTextShadow(style.textShadow())
                .withLineWidth(style.lineWidth())
                .withViewRange(style.viewRange())
                .withScale(style.scale());
        Color background = style.background();
        if (background != null) {
            appearance = appearance.withBackground(background);
        }
        Color glow = style.glow();
        if (glow != null) {
            appearance = appearance.withGlow(glow);
        }
        return appearance;
    }

    private Component textOf(StationFiles.Station station, Player viewer) {
        Messages words = messages.get();
        Locale language = words.localeOf(viewer);
        return signText(
                station.hologram().lines(),
                nameOf(station, language),
                styler.get(),
                language,
                line -> words.expandLine(viewer, line));
    }

    static Component signText(
            List<String> lines, String name, Styler style, Locale language, UnaryOperator<String> expand) {
        Component text = Component.empty();
        for (int index = 0; index < lines.size(); index++) {
            if (index > 0) {
                text = text.append(Component.newline());
            }
            String line = expand.apply(lines.get(index)).replace(BOX_TOKEN, name);
            text = text.append(Text.mini(style.apply(line, language)));
        }
        return text;
    }

    private String nameOf(StationFiles.Station station, Locale language) {
        if (station.opensEveryBox()) {
            return messages.get().catalog().template(Keys.STATION_ALL_BOXES, language);
        }
        return BoxId.parse(station.box())
                .flatMap(catalogues.boxes()::find)
                .map(box -> messages.get().catalog().template(CosmeticText.of(box), language))
                .orElse(station.box());
    }
}
