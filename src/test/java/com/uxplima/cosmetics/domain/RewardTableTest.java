package com.uxplima.cosmetics.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import com.uxplima.cosmetics.domain.box.RewardEntry;
import com.uxplima.cosmetics.domain.box.RewardTable;
import org.junit.jupiter.api.Test;

class RewardTableTest {

    private static RewardEntry entry(String id, int weight) {
        return new RewardEntry(new CosmeticId(id), weight, Money.zero());
    }

    @Test
    void eachEntryOwnsAShareOfTheRollsAsLargeAsItsWeight() {
        RewardTable table = new RewardTable(List.of(entry("common", 3), entry("never", 0), entry("rare", 1)));

        assertThat(table.totalWeight()).isEqualTo(4);
        assertThat(List.of(table.entryAt(0), table.entryAt(1), table.entryAt(2), table.entryAt(3)))
                .extracting(e -> e.cosmetic().value())
                .containsExactly("common", "common", "common", "rare");
    }

    @Test
    void aTableNeedsSomethingThatCanBeDrawn() {
        assertThatThrownBy(() -> new RewardTable(List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new RewardTable(List.of(entry("never", 0))))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> entry("negative", -1)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aRollOutsideTheTotalIsRefused() {
        RewardTable table = new RewardTable(List.of(entry("only", 2)));

        assertThatThrownBy(() -> table.entryAt(2)).isInstanceOf(IllegalArgumentException.class);
    }
}
