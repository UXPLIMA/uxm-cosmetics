package com.uxplima.cosmetics.adapter.outbound.effect;

import java.util.Objects;
import java.util.Optional;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.uxmlib.item.HeldItems;
import com.uxplima.uxmlib.item.Items;
import com.uxplima.uxmlib.item.Pdc;

public final class CosmeticItems {

    public static final NamespacedKey KEY =
            Objects.requireNonNull(NamespacedKey.fromString("uxmcosmetics:item"), "the item key must parse");

    public static final NamespacedKey COSMETIC_KEY = Objects.requireNonNull(
            NamespacedKey.fromString("uxmcosmetics:item-cosmetic"), "the item cosmetic key must parse");

    public static final String OPENER = "opener";

    private CosmeticItems() {}

    public static ItemStack marked(ItemStack item, String mark) {
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(mark, "mark");
        ItemStack copy = item.clone();
        Items.editPdc(copy, pdc -> Pdc.set(pdc, KEY, PersistentDataType.STRING, mark));
        return copy;
    }

    public static ItemStack marked(ItemStack item, String mark, CosmeticId cosmetic) {
        Objects.requireNonNull(cosmetic, "cosmetic");
        ItemStack copy = marked(item, mark);
        Items.editPdc(copy, pdc -> Pdc.set(pdc, COSMETIC_KEY, PersistentDataType.STRING, cosmetic.value()));
        return copy;
    }

    public static Optional<CosmeticId> cosmeticOf(ItemStack item) {
        Objects.requireNonNull(item, "item");
        return Pdc.read(item).get(COSMETIC_KEY, PersistentDataType.STRING).flatMap(CosmeticId::parse);
    }

    public static Optional<String> markOf(ItemStack item) {
        Objects.requireNonNull(item, "item");
        return Pdc.read(item).get(KEY, PersistentDataType.STRING);
    }

    public static boolean isOurs(ItemStack item) {
        return markOf(item).isPresent();
    }

    public static int slotFor(PlayerInventory inventory, int wanted, String mark) {
        Objects.requireNonNull(mark, "mark");
        return HeldItems.slotFor(
                inventory, wanted, item -> markOf(item).filter(mark::equals).isPresent());
    }
}
