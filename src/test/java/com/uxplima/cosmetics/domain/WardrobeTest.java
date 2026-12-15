package com.uxplima.cosmetics.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;

class WardrobeTest {

    private static final CosmeticId CROWN = new CosmeticId("crown");
    private static final CosmeticId HALO = new CosmeticId("halo");

    private final Wardrobe empty = Wardrobe.empty(UUID.randomUUID());

    @Test
    void oneCosmeticIsWornPerCategory() {
        Wardrobe worn = empty.granting(CROWN)
                .granting(HALO)
                .equipping(Category.HAT, CROWN)
                .equipping(Category.HAT, HALO);

        assertThat(worn.equippedIn(Category.HAT)).contains(HALO);
        assertThat(worn.equipped()).hasSize(1);
    }

    @Test
    void revokingACosmeticAlsoTakesItOff() {
        Wardrobe worn = empty.granting(CROWN).equipping(Category.HAT, CROWN);

        Wardrobe revoked = worn.revoking(CROWN);

        assertThat(revoked.owns(CROWN)).isFalse();
        assertThat(revoked.equippedIn(Category.HAT)).isEmpty();
    }

    @Test
    void grantingTwiceKeepsOneCopy() {
        assertThat(empty.granting(CROWN).granting(CROWN).ownedCount()).isEqualTo(1);
    }

    @Test
    void takingEverythingOffKeepsWhatIsOwned() {
        Wardrobe bare = empty.granting(CROWN).equipping(Category.HAT, CROWN).unequippingAll();

        assertThat(bare.equipped()).isEmpty();
        assertThat(bare.owns(CROWN)).isTrue();
    }

    @Test
    void aPriceIsNeverNegativeAndAShareStaysWithinTheWhole() {
        assertThat(new Money(80).fraction(0.25)).isEqualTo(new Money(20));
        assertThat(Money.zero().isFree()).isTrue();
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new Money(-1))
                .isInstanceOf(IllegalArgumentException.class);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new Money(10).fraction(1.5))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
