package com.uxplima.cosmetics.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.DoubleSupplier;
import java.util.random.RandomGenerator;

import com.uxplima.cosmetics.application.port.CosmeticPermissions;
import com.uxplima.cosmetics.application.port.Economy;
import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.Money;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.cosmetics.domain.box.BoxId;
import com.uxplima.cosmetics.domain.box.MysteryBox;
import com.uxplima.cosmetics.domain.box.RewardEntry;
import com.uxplima.cosmetics.domain.event.CosmeticEvent;

public final class OpenMysteryBox {

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final CosmeticPermissions permissions;
    private final Economy economy;
    private final RandomGenerator random;
    private final DoubleSupplier duplicateFraction;

    public OpenMysteryBox(
            Catalogues catalogues,
            WardrobeRepository wardrobes,
            CosmeticPermissions permissions,
            Economy economy,
            RandomGenerator random,
            DoubleSupplier duplicateFraction) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.permissions = Objects.requireNonNull(permissions, "permissions");
        this.economy = Objects.requireNonNull(economy, "economy");
        this.random = Objects.requireNonNull(random, "random");
        this.duplicateFraction = Objects.requireNonNull(duplicateFraction, "duplicateFraction");
    }

    public sealed interface Outcome {

        record Won(CosmeticEvent.BoxWon fact, MysteryBox box, Cosmetic cosmetic) implements Outcome {}

        record Refunded(CosmeticEvent.BoxRefunded fact, MysteryBox box, Cosmetic cosmetic, Money coins)
                implements Outcome {}

        record NotPermitted(MysteryBox box) implements Outcome {}

        record EconomyUnavailable(MysteryBox box) implements Outcome {}

        record NotEnoughMoney(MysteryBox box, Money price, Money balance) implements Outcome {}

        record BrokenReward(MysteryBox box, RewardEntry entry) implements Outcome {}
    }

    public Outcome run(UUID owner, MysteryBox box) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(box, "box");
        return wardrobes.exclusively(owner, () -> change(owner, box));
    }

    private Outcome change(UUID owner, MysteryBox box) {
        if (!permissions.mayOpen(owner, box)) {
            return new Outcome.NotPermitted(box);
        }

        Money price = box.price();
        boolean paid = false;
        if (!price.isFree()) {
            if (!economy.isAvailable()) {
                return new Outcome.EconomyUnavailable(box);
            }
            if (!economy.withdraw(owner, price)) {
                return new Outcome.NotEnoughMoney(box, price, economy.balance(owner));
            }
            paid = true;
        }

        RewardEntry entry = box.rewards().draw(random);
        Optional<Cosmetic> found = catalogues.cosmetics().find(entry.cosmetic());
        if (found.isEmpty()) {
            refund(owner, price, paid);
            return new Outcome.BrokenReward(box, entry);
        }
        Cosmetic cosmetic = found.get();

        Wardrobe wardrobe = wardrobes.forUpdate(owner);
        if (wardrobe.owns(cosmetic.id())) {
            Money coins = duplicateCoins(entry, cosmetic);
            if (!coins.isFree() && economy.isAvailable()) {
                economy.deposit(owner, coins);
            }
            return new Outcome.Refunded(
                    new CosmeticEvent.BoxRefunded(owner, box.id(), cosmetic.id(), coins), box, cosmetic, coins);
        }

        try {
            wardrobes.save(wardrobe.granting(cosmetic.id()));
        } catch (RuntimeException writeFailed) {
            refund(owner, price, paid);
            throw writeFailed;
        }
        return new Outcome.Won(new CosmeticEvent.BoxWon(owner, box.id(), cosmetic.id()), box, cosmetic);
    }

    public Optional<Outcome> run(UUID owner, BoxId id) {
        Objects.requireNonNull(id, "id");
        return catalogues.boxes().find(id).map(box -> run(owner, box));
    }

    private Money duplicateCoins(RewardEntry entry, Cosmetic cosmetic) {
        if (!entry.duplicateCoins().isFree()) {
            return entry.duplicateCoins();
        }
        return cosmetic.price().fraction(duplicateFraction.getAsDouble());
    }

    private void refund(UUID owner, Money price, boolean paid) {
        if (paid) {
            economy.deposit(owner, price);
        }
    }
}
