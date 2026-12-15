package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.uxmlib.scheduler.Scheduler;

public final class PlayerFrames implements AnimationClock.Participant {

    private final Server server;
    private final Scheduler scheduler;
    private final List<PlayerFrame> sinks;

    public PlayerFrames(Server server, Scheduler scheduler, List<PlayerFrame> sinks) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.sinks = List.copyOf(Objects.requireNonNull(sinks, "sinks"));
    }

    @Override
    public void tick(long frame) {
        Set<UUID> due = new HashSet<>();
        for (PlayerFrame sink : sinks) {
            due.addAll(sink.activePlayers());
        }
        if (due.isEmpty()) {
            return;
        }
        for (UUID id : due) {
            Player player = server.getPlayer(id);
            if (player == null) {
                continue;
            }
            scheduler.entity(player, () -> renderAll(player, frame));
        }
    }

    private void renderAll(Player player, long frame) {
        if (!player.isOnline()) {
            return;
        }
        for (PlayerFrame sink : sinks) {
            sink.render(player, frame);
        }
    }
}
