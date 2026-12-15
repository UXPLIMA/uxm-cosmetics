package com.uxplima.cosmetics.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import org.bukkit.entity.Player;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class CosmeticSuggestions implements SuggestionSource {

    public static final String OWNED = "cosmetics-owned";

    public static final String ALL = "cosmetics-all";

    private static final int LIMIT = 100;

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final boolean ownedOnly;

    public CosmeticSuggestions(Catalogues catalogues, WardrobeRepository wardrobes, boolean ownedOnly) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.ownedOnly = ownedOnly;
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        Wardrobe wardrobe = null;
        if (ownedOnly) {
            if (!(context.getSource().getSender() instanceof Player player)) {
                return builder.buildFuture();
            }
            wardrobe = wardrobes.of(player.getUniqueId());
        }

        int offered = 0;
        for (Cosmetic cosmetic : catalogues.cosmetics().all()) {
            if (offered >= LIMIT) {
                break;
            }
            String id = cosmetic.id().value();
            if (!id.startsWith(typed)) {
                continue;
            }
            if (wardrobe != null && !wardrobe.owns(cosmetic.id())) {
                continue;
            }
            builder.suggest(id);
            offered++;
        }
        return builder.buildFuture();
    }
}
