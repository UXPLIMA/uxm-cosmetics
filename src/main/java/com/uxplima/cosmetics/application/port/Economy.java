package com.uxplima.cosmetics.application.port;

import java.util.UUID;

import com.uxplima.cosmetics.domain.Money;

public interface Economy {

    boolean isAvailable();

    Money balance(UUID player);

    boolean withdraw(UUID player, Money amount);

    boolean deposit(UUID player, Money amount);

    String format(Money amount);
}
