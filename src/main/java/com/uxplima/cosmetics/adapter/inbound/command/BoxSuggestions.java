package com.uxplima.cosmetics.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.cosmetics.adapter.outbound.StationFiles;
import com.uxplima.cosmetics.application.Catalogues;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class BoxSuggestions implements SuggestionSource {

    public static final String KEY = "cosmetics-boxes";

    private final Catalogues catalogues;

    public BoxSuggestions(Catalogues catalogues) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        if (StationFiles.Station.EVERY_BOX.startsWith(typed)) {
            builder.suggest(StationFiles.Station.EVERY_BOX);
        }
        for (MysteryBox box : catalogues.boxes().all()) {
            if (box.id().value().startsWith(typed)) {
                builder.suggest(box.id().value());
            }
        }
        return builder.buildFuture();
    }
}
