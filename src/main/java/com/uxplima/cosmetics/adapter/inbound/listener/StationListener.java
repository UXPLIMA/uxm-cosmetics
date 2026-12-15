package com.uxplima.cosmetics.adapter.inbound.listener;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

import com.uxplima.cosmetics.adapter.inbound.gui.RouletteMenu;
import com.uxplima.cosmetics.adapter.inbound.gui.WardrobeMenus;
import com.uxplima.cosmetics.adapter.outbound.StationClick;
import com.uxplima.cosmetics.adapter.outbound.StationFiles;
import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.domain.box.BoxId;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.uxmlib.particle.ParticleOptions;
import com.uxplima.uxmlib.particle.Particles;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;

public final class StationListener implements Listener {

    private static final int USE_COUNT = 12;

    private final StationFiles stations;
    private final Catalogues catalogues;
    private final RouletteMenu roulette;
    private final WardrobeMenus menus;
    private final Messages messages;
    private final Supplier<Set<StationClick>> clicks;

    public StationListener(
            StationFiles stations,
            Catalogues catalogues,
            RouletteMenu roulette,
            WardrobeMenus menus,
            Messages messages,
            Supplier<Set<StationClick>> clicks) {
        this.stations = Objects.requireNonNull(stations, "stations");
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.roulette = Objects.requireNonNull(roulette, "roulette");
        this.menus = Objects.requireNonNull(menus, "menus");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.clicks = Objects.requireNonNull(clicks, "clicks");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        Optional<StationClick> click = clickOf(event.getAction());
        if (click.isEmpty() || !clicks.get().contains(click.get())) {
            return;
        }
        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        Player player = event.getPlayer();
        Optional<StationFiles.Station> station = stations.covering(
                Objects.requireNonNull(block.getWorld(), "world").getName(), block.getX(), block.getY(), block.getZ());
        if (station.isEmpty()) {
            return;
        }
        event.setCancelled(true);
        answer(player, station.get(), block);

        if (station.get().opensEveryBox()) {
            menus.openBoxes(player);
            return;
        }

        String boxId = station.get().box();
        Optional<MysteryBox> box = BoxId.parse(boxId).flatMap(catalogues.boxes()::find);
        if (box.isEmpty()) {
            messages.send(player, Keys.UNKNOWN_BOX, Text.placeholder("id", boxId));
            return;
        }
        roulette.open(player, box.get());
    }

    private static Optional<StationClick> clickOf(Action action) {
        return switch (action) {
            case RIGHT_CLICK_BLOCK -> Optional.of(StationClick.RIGHT);
            case LEFT_CLICK_BLOCK -> Optional.of(StationClick.LEFT);
            default -> Optional.empty();
        };
    }

    private static void answer(Player player, StationFiles.Station station, Block block) {
        StationFiles.Station.Effect effect = station.effect();
        Location centre = block.getLocation().add(0.5d, 0.5d, 0.5d);
        if (!effect.sound().isBlank()) {
            player.playSound(centre, effect.sound(), SoundCategory.MASTER, 1f, 1f);
        }
        if (effect.useParticle().isBlank()) {
            return;
        }
        burst(block.getWorld(), centre, effect.useParticle());
    }

    static void burst(World world, Location centre, String written) {
        ParticleOptions.parse(written, centre)
                .ifPresent(options -> Particles.spawn(world, centre, options, USE_COUNT, 0.3d, 0.3d, 0.3d, 0.02d));
    }
}
