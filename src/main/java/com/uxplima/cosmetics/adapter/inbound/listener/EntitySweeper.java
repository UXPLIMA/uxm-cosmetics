package com.uxplima.cosmetics.adapter.inbound.listener;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntConsumer;

import org.bukkit.Chunk;
import org.bukkit.Server;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.EntitiesLoadEvent;

import com.uxplima.cosmetics.adapter.inbound.EntityCleanup;
import com.uxplima.cosmetics.adapter.outbound.effect.CosmeticEntities;
import com.uxplima.cosmetics.domain.CosmeticTag;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.slf4j.Logger;

public final class EntitySweeper implements Listener, EntityCleanup {

    private final Server server;
    private final Scheduler scheduler;
    private final Logger logger;

    public EntitySweeper(Server server, Scheduler scheduler, Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onEntitiesLoad(EntitiesLoadEvent event) {
        int removed = removeOrphans(event.getEntities());
        if (removed > 0) {
            logger.info("Removed {} leftover cosmetic entities from a chunk that loaded", removed);
        }
    }

    @Override
    public void sweep(IntConsumer whenDone) {
        Objects.requireNonNull(whenDone, "whenDone");
        AtomicInteger removed = new AtomicInteger();
        AtomicInteger pending = new AtomicInteger(1);

        for (World world : server.getWorlds()) {
            for (Chunk chunk : world.getLoadedChunks()) {
                pending.incrementAndGet();
                scheduler.region(chunk.getBlock(8, 0, 8).getLocation(), () -> {
                    try {
                        removed.addAndGet(removeOrphans(List.of(chunk.getEntities())));
                    } finally {
                        finish(pending, removed, whenDone);
                    }
                });
            }
        }
        finish(pending, removed, whenDone);
    }

    private static void finish(AtomicInteger pending, AtomicInteger removed, IntConsumer whenDone) {
        if (pending.decrementAndGet() == 0) {
            whenDone.accept(removed.get());
        }
    }

    private int removeOrphans(List<Entity> entities) {
        int removed = 0;
        for (Entity entity : entities) {
            CosmeticTag tag = CosmeticEntities.tagOf(entity).orElse(null);
            if (tag == null) {
                continue;
            }
            if (server.getPlayer(tag.owner()) != null) {
                continue;
            }
            entity.remove();
            removed++;
        }
        return removed;
    }
}
