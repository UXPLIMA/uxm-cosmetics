package com.uxplima.cosmetics.adapter.outbound;

import java.util.Objects;
import java.util.UUID;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.cosmetics.application.port.CosmeticPermissions;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.box.MysteryBox;

public final class BukkitCosmeticPermissions implements CosmeticPermissions {

    private final Server server;
    private final boolean wildcardCounts;

    public BukkitCosmeticPermissions(Server server, boolean wildcardCounts) {
        this.server = Objects.requireNonNull(server, "server");
        this.wildcardCounts = wildcardCounts;
    }

    @Override
    public boolean mayUse(UUID player, Cosmetic cosmetic) {
        Objects.requireNonNull(cosmetic, "cosmetic");
        return holds(player, cosmetic.permission());
    }

    @Override
    public boolean mayOpen(UUID player, MysteryBox box) {
        Objects.requireNonNull(box, "box");
        return holds(player, box.permission());
    }

    private boolean holds(UUID id, String node) {
        Objects.requireNonNull(id, "id");
        Player player = server.getPlayer(id);
        if (player == null) {
            return false;
        }
        return player.hasPermission(node) || (wildcardCounts && player.hasPermission("uxmcosmetics.*"));
    }
}
