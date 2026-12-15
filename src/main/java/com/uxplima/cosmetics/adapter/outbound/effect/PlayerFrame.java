package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.Set;
import java.util.UUID;

import org.bukkit.entity.Player;

public interface PlayerFrame {

    Set<UUID> activePlayers();

    void render(Player player, long frame);
}
