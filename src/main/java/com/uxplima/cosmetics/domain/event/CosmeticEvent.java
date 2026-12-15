package com.uxplima.cosmetics.domain.event;

import java.util.UUID;

import com.uxplima.cosmetics.domain.Category;
import com.uxplima.cosmetics.domain.CosmeticId;
import com.uxplima.cosmetics.domain.Money;
import com.uxplima.cosmetics.domain.box.BoxId;

public sealed interface CosmeticEvent {

    UUID owner();

    record Equipped(UUID owner, Category category, CosmeticId cosmetic) implements CosmeticEvent {}

    record Unequipped(UUID owner, Category category, CosmeticId cosmetic) implements CosmeticEvent {}

    record Bought(UUID owner, CosmeticId cosmetic, Money paid) implements CosmeticEvent {}

    record Granted(UUID owner, CosmeticId cosmetic) implements CosmeticEvent {}

    record Revoked(UUID owner, CosmeticId cosmetic) implements CosmeticEvent {}

    record BoxWon(UUID owner, BoxId box, CosmeticId cosmetic) implements CosmeticEvent {}

    record BoxRefunded(UUID owner, BoxId box, CosmeticId cosmetic, Money coins) implements CosmeticEvent {}
}
