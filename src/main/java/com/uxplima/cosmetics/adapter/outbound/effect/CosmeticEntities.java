package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataType;

import com.uxplima.cosmetics.domain.CosmeticTag;

public final class CosmeticEntities {

    public static final NamespacedKey KEY =
            Objects.requireNonNull(NamespacedKey.fromString("uxmcosmetics:cosmetic"), "the tag key must parse");

    private CosmeticEntities() {}

    public static void tag(Entity entity, CosmeticTag tag) {
        Objects.requireNonNull(entity, "entity");
        Objects.requireNonNull(tag, "tag");
        entity.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, tag.encode());
    }

    public static Optional<CosmeticTag> tagOf(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        String stored = entity.getPersistentDataContainer().get(KEY, PersistentDataType.STRING);
        return stored == null ? Optional.empty() : CosmeticTag.decode(stored);
    }

    public static boolean removeRidden(Player player) {
        Objects.requireNonNull(player, "player");
        Entity vehicle = player.getVehicle();
        if (vehicle == null || !isOurs(vehicle)) {
            return false;
        }
        vehicle.removePassenger(player);
        vehicle.remove();
        return true;
    }

    public static boolean isOurs(Entity entity) {
        Objects.requireNonNull(entity, "entity");
        return entity.getPersistentDataContainer().has(KEY, PersistentDataType.STRING);
    }
}
