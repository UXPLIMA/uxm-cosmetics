package com.uxplima.cosmetics.application;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;

import com.uxplima.cosmetics.application.port.Economy;
import com.uxplima.cosmetics.application.port.WardrobeRepository;
import com.uxplima.cosmetics.domain.Cosmetic;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Money;
import com.uxplima.cosmetics.domain.Wardrobe;
import com.uxplima.cosmetics.domain.event.CosmeticEvent;

public final class BuyCosmetic {

    private final Catalogues catalogues;
    private final WardrobeRepository wardrobes;
    private final Unlocks unlocks;
    private final Economy economy;
    private final BooleanSupplier purchaseEnabled;

    public BuyCosmetic(
            Catalogues catalogues,
            WardrobeRepository wardrobes,
            Unlocks unlocks,
            Economy economy,
            BooleanSupplier purchaseEnabled) {
        this.catalogues = Objects.requireNonNull(catalogues, "catalogues");
        this.wardrobes = Objects.requireNonNull(wardrobes, "wardrobes");
        this.unlocks = Objects.requireNonNull(unlocks, "unlocks");
        this.economy = Objects.requireNonNull(economy, "economy");
        this.purchaseEnabled = Objects.requireNonNull(purchaseEnabled, "purchaseEnabled");
    }

    public sealed interface Outcome {

        record Bought(CosmeticEvent.Bought fact, Cosmetic cosmetic) implements Outcome {}

        record Unknown(CosmeticId id) implements Outcome {}

        record AlreadyOwned(Cosmetic cosmetic) implements Outcome {}

        record NotForSale(Cosmetic cosmetic) implements Outcome {}

        record PurchaseDisabled(Cosmetic cosmetic) implements Outcome {}

        record EconomyUnavailable(Cosmetic cosmetic) implements Outcome {}

        record NotEnoughMoney(Cosmetic cosmetic, Money price, Money balance) implements Outcome {}
    }

    public Outcome run(UUID owner, CosmeticId id) {
        Objects.requireNonNull(owner, "owner");
        Objects.requireNonNull(id, "id");
        return wardrobes.exclusively(owner, () -> change(owner, id));
    }

    private Outcome change(UUID owner, CosmeticId id) {
        Optional<Cosmetic> found = catalogues.cosmetics().find(id);
        if (found.isEmpty()) {
            return new Outcome.Unknown(id);
        }
        Cosmetic cosmetic = found.get();

        if (!purchaseEnabled.getAsBoolean()) {
            return new Outcome.PurchaseDisabled(cosmetic);
        }
        if (!cosmetic.isForSale()) {
            return new Outcome.NotForSale(cosmetic);
        }

        Wardrobe wardrobe = wardrobes.forUpdate(owner);
        if (unlocks.has(owner, wardrobe, cosmetic)) {
            return new Outcome.AlreadyOwned(cosmetic);
        }
        if (!economy.isAvailable()) {
            return new Outcome.EconomyUnavailable(cosmetic);
        }

        Money price = cosmetic.price();
        if (!economy.withdraw(owner, price)) {
            return new Outcome.NotEnoughMoney(cosmetic, price, economy.balance(owner));
        }

        try {
            wardrobes.save(wardrobe.granting(id));
        } catch (RuntimeException writeFailed) {
            economy.deposit(owner, price);
            throw writeFailed;
        }
        return new Outcome.Bought(new CosmeticEvent.Bought(owner, id, price), cosmetic);
    }
}
