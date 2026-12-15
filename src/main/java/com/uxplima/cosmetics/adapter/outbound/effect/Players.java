package com.uxplima.cosmetics.adapter.outbound.effect;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public final class Players {

    private Players() {}

    public static Location feetOf(Player player) {
        return ((Entity) player).getLocation();
    }
}
