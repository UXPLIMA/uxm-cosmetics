package com.uxplima.cosmetics.domain.box;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public final class RewardTable {

    private final List<RewardEntry> entries;
    private final long totalWeight;

    public RewardTable(List<RewardEntry> entries) {
        Objects.requireNonNull(entries, "entries");
        if (entries.isEmpty()) {
            throw new IllegalArgumentException("a reward table must hold at least one entry");
        }
        long total = 0L;
        for (RewardEntry entry : entries) {
            Objects.requireNonNull(entry, "entry");
            total += entry.weight();
        }
        if (total <= 0L) {
            throw new IllegalArgumentException("a reward table must hold at least one entry with a weight above zero");
        }
        this.entries = List.copyOf(entries);
        this.totalWeight = total;
    }

    public List<RewardEntry> entries() {
        return entries;
    }

    public long totalWeight() {
        return totalWeight;
    }

    public RewardEntry entryAt(long roll) {
        if (roll < 0L || roll >= totalWeight) {
            throw new IllegalArgumentException("roll must be in [0, " + totalWeight + "), got: " + roll);
        }
        long walked = 0L;
        for (RewardEntry entry : entries) {
            walked += entry.weight();
            if (roll < walked) {
                return entry;
            }
        }
        throw new IllegalStateException("the roll " + roll + " fell past the total weight " + totalWeight);
    }

    public RewardEntry draw(RandomGenerator random) {
        Objects.requireNonNull(random, "random");
        return entryAt(random.nextLong(totalWeight));
    }
}
