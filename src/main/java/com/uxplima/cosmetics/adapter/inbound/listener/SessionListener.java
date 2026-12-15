package com.uxplima.cosmetics.adapter.inbound.listener;

import java.util.Objects;
import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;

import com.uxplima.cosmetics.adapter.outbound.PluginSettings;
import com.uxplima.cosmetics.adapter.outbound.effect.CosmeticItems;
import com.uxplima.cosmetics.adapter.outbound.effect.Words;
import com.uxplima.cosmetics.application.CosmeticEffects;
import com.uxplima.cosmetics.application.RestoreCosmetics;
import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Category;
import com.uxplima.uxmlib.common.KeyedCooldowns;
import com.uxplima.uxmlib.item.HeldItems;
import com.uxplima.uxmlib.text.message.Messages;

public final class SessionListener implements Listener {

    private final PluginSettings settings;
    private final WardrobeRepository wardrobes;
    private final RestoreCosmetics restore;
    private final CosmeticEffects effects;
    private final KeyedCooldowns<Category> cooldowns;
    private final OpenerItem opener;
    private final Messages messages;

    public SessionListener(
            PluginSettings settings,
            WardrobeRepository wardrobes,
            RestoreCosmetics restore,
            CosmeticEffects effects,
            KeyedCooldowns<Category> cooldowns,
            OpenerItem opener,
            Messages messages) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.restore = Objects.requireNonNull(restore, "restore");
        this.effects = Objects.requireNonNull(effects, "effects");
        this.cooldowns = Objects.requireNonNull(cooldowns, "cooldowns");
        this.opener = Objects.requireNonNull(opener, "opener");
        this.messages = Objects.requireNonNull(messages, "messages");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        restore.run(player.getUniqueId());
        giveOpener(player, settings.current().opener().giveOnJoin());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        UUID player = event.getPlayer().getUniqueId();
        effects.clearAll(player);
        cooldowns.forget(player);
        wardrobes.unload(player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        restore.run(player.getUniqueId());
        giveOpener(player, settings.current().opener().keepOnDeath());
    }

    private void giveOpener(Player player, boolean wanted) {
        PluginSettings.Opener configured = settings.current().opener();
        if (!configured.enabled() || !wanted) {
            return;
        }
        ItemStack item = opener.build(Words.of(messages, player));
        HeldItems.place(
                player.getInventory(),
                configured.slot(),
                item,
                held -> CosmeticItems.markOf(held)
                        .filter(CosmeticItems.OPENER::equals)
                        .isPresent());
    }
}
