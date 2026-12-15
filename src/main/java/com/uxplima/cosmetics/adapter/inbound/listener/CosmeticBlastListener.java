package com.uxplima.cosmetics.adapter.inbound.listener;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;

import com.uxplima.cosmetics.adapter.outbound.effect.CosmeticEntities;
import com.uxplima.cosmetics.adapter.outbound.effect.GadgetProps;

public final class CosmeticBlastListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPrime(ExplosionPrimeEvent event) {
        Entity blast = event.getEntity();
        if (!CosmeticEntities.isOurs(blast)) {
            return;
        }
        event.setCancelled(true);
        GadgetProps.spray(blast.getLocation(), Particle.EXPLOSION_EMITTER, 1, 0d, 0d);
        GadgetProps.spray(blast.getLocation(), Particle.FIREWORK, 30, 0.5d, 0.1d);
        GadgetProps.sound(blast.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.9f, 1.3f);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDamage(EntityDamageByEntityEvent event) {
        if (CosmeticEntities.isOurs(event.getDamager())) {
            event.setCancelled(true);
        }
    }
}
