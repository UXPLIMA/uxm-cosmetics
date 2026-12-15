package com.uxplima.cosmetics.adapter.inbound.listener;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import com.uxplima.cosmetics.adapter.inbound.Replies;
import com.uxplima.cosmetics.adapter.inbound.gui.WardrobeMenus;
import com.uxplima.cosmetics.adapter.outbound.effect.CosmeticItems;
import com.uxplima.cosmetics.application.TriggerBurst;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.Family;

public final class CosmeticItemListener implements Listener {

    private final WardrobeMenus menus;
    private final TriggerBurst burst;
    private final Replies replies;

    public CosmeticItemListener(WardrobeMenus menus, TriggerBurst burst, Replies replies) {
        this.menus = Objects.requireNonNull(menus, "menus");
        this.burst = Objects.requireNonNull(burst, "burst");
        this.replies = Objects.requireNonNull(replies, "replies");
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInteract(PlayerInteractEvent event) {
        if (!event.getAction().isRightClick() || event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null) {
            return;
        }
        Optional<String> mark = CosmeticItems.markOf(item);
        if (mark.isEmpty()) {
            return;
        }
        event.setCancelled(true);
        Player player = event.getPlayer();
        String value = mark.get();
        if (CosmeticItems.OPENER.equals(value)) {
            menus.openWardrobe(player);
            return;
        }
        Category.byId(value)
                .filter(category -> category.family() == Family.BURST)
                .ifPresent(category -> replies.report(player, burst.run(player.getUniqueId(), category)));
    }
}
