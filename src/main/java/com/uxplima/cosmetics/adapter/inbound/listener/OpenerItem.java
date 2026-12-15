package com.uxplima.cosmetics.adapter.inbound.listener;

import java.util.Objects;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import com.uxplima.cosmetics.adapter.inbound.gui.CosmeticIcons;
import com.uxplima.cosmetics.adapter.outbound.PluginSettings;
import com.uxplima.cosmetics.adapter.outbound.effect.CosmeticItems;
import com.uxplima.cosmetics.adapter.outbound.effect.Words;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.uxmlib.gui.style.Lore;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class OpenerItem {

    private final PluginSettings settings;
    private final CosmeticIcons icons;

    public OpenerItem(PluginSettings settings, CosmeticIcons icons) {
        this.settings = Objects.requireNonNull(settings, "settings");
        this.icons = Objects.requireNonNull(icons, "icons");
    }

    public ItemStack build(Words words) {
        Objects.requireNonNull(words, "words");
        PluginSettings.Opener opener = settings.current().opener();
        ItemStack item = icons.tile(
                ItemSpec.of(opener.material()),
                words.of(Keys.OPENER_NAME),
                Lore.of(icons.theme())
                        .crumb(words.of(Keys.OPENER_CRUMB))
                        .description(words.of(Keys.MENU_LORE_DESCRIPTION), words.of(Keys.OPENER_DESCRIPTION))
                        .action(words.of(Keys.OPENER_LORE))
                        .build(),
                opener.colour());
        return CosmeticItems.marked(item, CosmeticItems.OPENER);
    }

    public ItemStack worded(ItemStack real, Words words) {
        Objects.requireNonNull(real, "real");
        ItemMeta drawn = build(words).getItemMeta();
        ItemStack shown = real.clone();
        shown.editMeta(meta -> {
            meta.displayName(drawn.displayName());
            meta.lore(drawn.lore());
        });
        return shown;
    }
}
