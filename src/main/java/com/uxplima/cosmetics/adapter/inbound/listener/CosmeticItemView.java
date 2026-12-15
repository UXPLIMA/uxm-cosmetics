package com.uxplima.cosmetics.adapter.inbound.listener;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

import org.bukkit.inventory.ItemStack;

import com.uxplima.cosmetics.adapter.outbound.effect.BukkitOneShotEffects;
import com.uxplima.cosmetics.adapter.outbound.effect.CosmeticItems;
import com.uxplima.cosmetics.adapter.outbound.effect.Words;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.shape.CosmeticShape;
import com.uxplima.uxmlib.packet.item.ItemView;
import com.uxplima.uxmlib.text.message.Messages;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class CosmeticItemView implements ItemView {

    private final OpenerItem opener;
    private final BukkitOneShotEffects gadgets;
    private final Function<CosmeticId, Optional<Cosmetic>> find;
    private final Messages messages;
    private final Function<UUID, Optional<Locale>> languageOf;
    private final Function<UUID, @Nullable String> nameOf;

    public CosmeticItemView(
            OpenerItem opener,
            BukkitOneShotEffects gadgets,
            Function<CosmeticId, Optional<Cosmetic>> find,
            Messages messages,
            Function<UUID, Optional<Locale>> languageOf,
            Function<UUID, @Nullable String> nameOf) {
        this.opener = Objects.requireNonNull(opener, "opener");
        this.gadgets = Objects.requireNonNull(gadgets, "gadgets");
        this.find = Objects.requireNonNull(find, "find");
        this.messages = Objects.requireNonNull(messages, "messages");
        this.languageOf = Objects.requireNonNull(languageOf, "languageOf");
        this.nameOf = Objects.requireNonNull(nameOf, "nameOf");
    }

    @Override
    public ItemStack shownTo(UUID viewer, ItemStack real) {
        Optional<String> mark = CosmeticItems.markOf(real);
        if (mark.isEmpty()) {
            return real;
        }
        Optional<Locale> language = languageOf.apply(viewer);
        if (language.isEmpty()) {
            return real;
        }
        Words words = Words.of(messages, language.get(), nameOf.apply(viewer));
        if (mark.get().equals(CosmeticItems.OPENER)) {
            return opener.worded(real, words);
        }
        return CosmeticItems.cosmeticOf(real)
                .flatMap(find)
                .filter(cosmetic -> cosmetic.shape() instanceof CosmeticShape.Burst)
                .map(cosmetic -> gadgets.worded(real, cosmetic, (CosmeticShape.Burst) cosmetic.shape(), words))
                .orElse(real);
    }
}
