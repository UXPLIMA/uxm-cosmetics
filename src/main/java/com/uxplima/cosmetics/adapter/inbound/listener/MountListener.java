package com.uxplima.cosmetics.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDismountEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

import com.uxplima.cosmetics.adapter.inbound.Replies;
import com.uxplima.cosmetics.adapter.outbound.effect.CosmeticEntities;
import com.uxplima.cosmetics.application.UnequipCosmetic;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.uxmlib.scheduler.Scheduler;

public final class MountListener implements Listener {

    private final UnequipCosmetic unequip;
    private final Scheduler scheduler;
    private final Replies replies;

    public MountListener(UnequipCosmetic unequip, Scheduler scheduler, Replies replies) {
        this.unequip = Objects.requireNonNull(unequip, "unequip");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.replies = Objects.requireNonNull(replies, "replies");
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDismount(EntityDismountEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        Entity mount = event.getDismounted();
        if (!ours(mount)) {
            return;
        }
        take(player);
        if (mount.isValid() && ours(mount)) {
            mount.remove();
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) {
            return;
        }
        Player player = event.getPlayer();
        Entity vehicle = player.getVehicle();
        if (vehicle == null || !ours(vehicle)) {
            return;
        }
        take(player);
        CosmeticEntities.removeRidden(player);
    }

    private void take(Player player) {
        scheduler.async(() -> replies.guarded(player, () -> {
            UnequipCosmetic.Outcome outcome = unequip.run(player.getUniqueId(), Category.MOUNT);
            if (outcome instanceof UnequipCosmetic.Outcome.Unequipped) {
                replies.report(player, outcome);
            }
        }));
    }

    private static boolean ours(Entity entity) {
        return CosmeticEntities.tagOf(entity)
                .filter(tag -> tag.category() == Category.MOUNT)
                .isPresent();
    }
}
