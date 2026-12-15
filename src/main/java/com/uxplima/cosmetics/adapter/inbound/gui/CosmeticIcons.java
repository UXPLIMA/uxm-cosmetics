package com.uxplima.cosmetics.adapter.inbound.gui;

import java.util.Objects;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import net.kyori.adventure.text.Component;

import com.uxplima.cosmetics.adapter.outbound.effect.ItemSpecs;
import com.uxplima.cosmetics.application.message.CosmeticText;
import com.uxplima.cosmetics.application.message.Keys;
import com.uxplima.cosmetics.application.port.Economy;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.shape.ItemSpec;
import com.uxplima.uxmlib.gui.style.Lore;
import com.uxplima.uxmlib.gui.style.Tiles;
import com.uxplima.uxmlib.item.ItemBuilder;
import com.uxplima.uxmlib.text.Text;
import com.uxplima.uxmlib.text.message.Messages;
import com.uxplima.uxmlib.text.style.Styler;
import com.uxplima.uxmlib.text.style.Theme;

public final class CosmeticIcons {

    private final Messages messages;
    private final Styler styler;
    private final Economy economy;

    public CosmeticIcons(Messages messages, Styler styler, Economy economy) {
        this.messages = Objects.requireNonNull(messages, "messages");
        this.styler = Objects.requireNonNull(styler, "styler");
        this.economy = Objects.requireNonNull(economy, "economy");
    }

    public ItemStack cosmetic(Player viewer, Cosmetic cosmetic, boolean unlocked, boolean equipped, String gradient) {
        Component title = messages.render(
                viewer,
                Keys.MENU_COSMETIC_TITLE,
                Text.component("name", messages.render(viewer, CosmeticText.of(cosmetic))));

        Lore lore = Lore.of(styler.theme())
                .crumb(messages.render(
                        viewer,
                        Keys.MENU_COSMETIC_CRUMB,
                        Text.component("category", messages.render(viewer, CosmeticText.of(cosmetic.category())))))
                .description(
                        messages.render(viewer, Keys.MENU_LORE_DESCRIPTION),
                        messages.render(
                                viewer,
                                cosmetic.hasDescription()
                                        ? CosmeticText.descriptionOf(cosmetic)
                                        : Keys.MENU_COSMETIC_DESCRIPTION))
                .details(messages.render(viewer, Keys.MENU_LORE_DETAILS))
                .row(
                        messages.render(viewer, Keys.MENU_COSMETIC_RARITY_LABEL),
                        messages.render(viewer, CosmeticText.of(cosmetic.rarity())));
        if (!unlocked && cosmetic.isForSale()) {
            lore.row(
                    messages.render(viewer, Keys.MENU_COSMETIC_PRICE_LABEL),
                    Text.mini(economy.format(cosmetic.price())));
        }
        lore.status(
                        messages.render(viewer, Keys.MENU_COSMETIC_STATE_LABEL),
                        messages.render(viewer, state(cosmetic, unlocked, equipped)))
                .action(messages.render(viewer, action(cosmetic, unlocked, equipped)));

        return ItemBuilder.from(ItemSpecs.build(cosmetic.icon()))
                .name(Tiles.blankName())
                .lore(Tiles.titled(styler.theme(), title, lore.build(), gradient))
                .glow(equipped)
                .build();
    }

    public ItemStack tile(ItemSpec spec, Component title, Component lore, String gradient) {
        return ItemBuilder.from(ItemSpecs.build(spec))
                .name(Tiles.blankName())
                .lore(Tiles.titled(styler.theme(), title, lore, gradient))
                .build();
    }

    public ItemStack filler(String material) {
        return ItemBuilder.of(ItemSpecs.material(material))
                .name(Tiles.blankName())
                .build();
    }

    public Theme theme() {
        return styler.theme();
    }

    public Styler styler() {
        return styler;
    }

    private static Keys state(Cosmetic cosmetic, boolean unlocked, boolean equipped) {
        if (equipped) {
            return Keys.MENU_COSMETIC_STATE_WORN;
        }
        if (unlocked) {
            return Keys.MENU_COSMETIC_STATE_OWNED;
        }
        return cosmetic.isForSale() ? Keys.MENU_COSMETIC_STATE_FOR_SALE : Keys.MENU_COSMETIC_STATE_NOT_FOR_SALE;
    }

    private static Keys action(Cosmetic cosmetic, boolean unlocked, boolean equipped) {
        if (unlocked && cosmetic.isPlayed()) {
            return Keys.MENU_COSMETIC_ACTION_PLAY;
        }
        if (equipped) {
            return Keys.MENU_COSMETIC_ACTION_TAKE_OFF;
        }
        if (unlocked) {
            return Keys.MENU_COSMETIC_ACTION_WEAR;
        }
        return cosmetic.isForSale() ? Keys.MENU_COSMETIC_ACTION_BUY : Keys.MENU_COSMETIC_ACTION_NOT_FOR_SALE;
    }
}
