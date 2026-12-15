package com.uxplima.cosmetics.adapter.inbound.command;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class StationPieceSuggestions implements SuggestionSource {

    public static final String KEY = "cosmetics-station-pieces";

    private static final List<String> PIECES = List.of(
            "box",
            "position",
            "radius",
            "particle",
            "pattern",
            "effect-radius",
            "effect-height",
            "period",
            "sound",
            "use-particle",
            "hologram",
            "hologram-height");

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String piece : PIECES) {
            if (piece.startsWith(typed)) {
                builder.suggest(piece);
            }
        }
        return builder.buildFuture();
    }
}
