package com.uxplima.cosmetics.adapter.inbound.command;

import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import io.papermc.paper.command.brigadier.CommandSourceStack;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import com.uxplima.cosmetics.adapter.outbound.StationFiles;
import com.uxplima.uxmlib.command.annotation.SuggestionSource;

public final class StationSuggestions implements SuggestionSource {

    public static final String KEY = "cosmetics-stations";

    private final StationFiles files;

    public StationSuggestions(StationFiles files) {
        this.files = Objects.requireNonNull(files, "files");
    }

    @Override
    public CompletableFuture<Suggestions> suggest(
            CommandContext<CommandSourceStack> context, SuggestionsBuilder builder) {
        String typed = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (StationFiles.Station station : files.current()) {
            if (station.id().startsWith(typed)) {
                builder.suggest(station.id());
            }
        }
        return builder.buildFuture();
    }
}
