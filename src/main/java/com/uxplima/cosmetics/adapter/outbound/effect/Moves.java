package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import org.bukkit.Location;
import org.bukkit.entity.Entity;

final class Moves {

    private static final System.Logger LOG = System.getLogger(Moves.class.getName());

    private Moves() {}

    static void to(Entity entity, Location to) {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(to, "to");
        CompletableFuture<Boolean> unused = entity.teleportAsync(to).exceptionally(failure -> {
            LOG.log(System.Logger.Level.DEBUG, "A gadget prop could not be moved to " + to, failure);
            return false;
        });
    }
}
