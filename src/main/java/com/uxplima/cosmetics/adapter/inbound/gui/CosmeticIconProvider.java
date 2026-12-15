package com.uxplima.cosmetics.adapter.inbound.gui;

import java.util.Locale;
import java.util.Optional;

import org.bukkit.inventory.ItemStack;

import com.uxplima.cosmetics.adapter.outbound.effect.ItemSpecs;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.uxmlib.menu.providers.IconProvider;
import com.uxplima.uxmlib.menu.runtime.MenuContext;

public final class CosmeticIconProvider implements IconProvider {

    private static final String COSMETIC = "cosmetic";

    private static final String BOX = "box";

    @Override
    public Optional<ItemStack> icon(String spec, MenuContext ctx) {
        String written = spec.trim().toLowerCase(Locale.ROOT);
        Object entry = ctx.entry().orElse(null);
        if (COSMETIC.equals(written) && entry instanceof Cosmetic cosmetic) {
            return Optional.of(ItemSpecs.build(cosmetic.icon()));
        }
        if (BOX.equals(written) && entry instanceof MysteryBox box) {
            return Optional.of(ItemSpecs.build(box.icon()));
        }
        return Optional.empty();
    }
}
