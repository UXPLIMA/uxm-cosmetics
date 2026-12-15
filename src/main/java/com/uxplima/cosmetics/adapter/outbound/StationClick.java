package com.uxplima.cosmetics.adapter.outbound;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public enum StationClick {
    RIGHT,
    LEFT;

    public static Set<StationClick> read(List<String> words) {
        Objects.requireNonNull(words, "words");
        Set<StationClick> clicks = EnumSet.noneOf(StationClick.class);
        for (String word : words) {
            String name = Objects.requireNonNull(word, "word").strip().toUpperCase(Locale.ROOT);
            try {
                clicks.add(valueOf(name));
            } catch (IllegalArgumentException unknown) {
                throw new IllegalArgumentException("station.clicks names right and left, got: '" + word + "'", unknown);
            }
        }
        return Set.copyOf(clicks);
    }
}
