package com.uxplima.cosmetics.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerKickEvent;

import com.uxplima.cosmetics.adapter.outbound.effect.GadgetProps;
import org.jspecify.annotations.Nullable;

public final class PaintedBlockListener implements Listener {

    private final GadgetProps props;

    public PaintedBlockListener(GadgetProps props) {
        this.props = Objects.requireNonNull(props, "props");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onInteract(PlayerInteractEvent event) {
        keep(event.getClickedBlock(), event);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onDamage(BlockDamageEvent event) {
        props.keepPainted(event.getPlayer(), event.getBlock());
    }

    @EventHandler(ignoreCancelled = true)
    public void onKick(PlayerKickEvent event) {
        if (event.getCause() != PlayerKickEvent.Cause.FLYING_PLAYER) {
            return;
        }
        @Nullable Location feet = event.getPlayer().getLocation();
        if (feet != null && props.holdsUp(feet)) {
            event.setCancelled(true);
        }
    }

    private void keep(@Nullable Block block, PlayerInteractEvent event) {
        if (block != null) {
            props.keepPainted(event.getPlayer(), block);
        }
    }
}
