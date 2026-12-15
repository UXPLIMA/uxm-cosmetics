package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.Objects;
import java.util.logging.Level;

import org.bukkit.Server;
import org.bukkit.entity.Entity;

import com.uxplima.uxmlib.hud.team.EntryTeams;
import com.uxplima.uxmlib.hud.team.ScoreboardEntryTeams;
import com.uxplima.uxmlib.hud.team.TeamOptions;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.slf4j.Logger;

public final class CosmeticCollisions {

    private static final String PLUGIN = "uxmCosmetics";

    private final Scheduler scheduler;

    private final EntryTeams teams;

    public CosmeticCollisions(Server server, Scheduler scheduler, Logger logger) {
        Objects.requireNonNull(server, "server");
        Objects.requireNonNull(logger, "logger");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.teams = new ScoreboardEntryTeams(server.getScoreboardManager().getMainScoreboard(), bridged(logger));
    }

    public void keepClear(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        scheduler.global(() -> teams.join(PLUGIN, entity.getUniqueId(), TeamOptions.noCollision()));
    }

    public void release(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        scheduler.global(() -> teams.leave(PLUGIN, entity.getUniqueId()));
    }

    public void close() {
        teams.close();
    }

    private static java.util.logging.Logger bridged(Logger logger) {
        java.util.logging.Logger bridge = java.util.logging.Logger.getAnonymousLogger();
        bridge.setUseParentHandlers(false);
        bridge.addHandler(new java.util.logging.Handler() {

            @Override
            public void publish(java.util.logging.LogRecord record) {
                if (record.getLevel().intValue() >= Level.WARNING.intValue()) {
                    logger.warn(record.getMessage());
                    return;
                }
                logger.info(record.getMessage());
            }

            @Override
            public void flush() {}

            @Override
            public void close() {}
        });
        return bridge;
    }
}
