package com.uxplima.cosmetics.adapter.outbound;

import java.text.DecimalFormat;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Function;
import java.util.function.Supplier;

import org.bukkit.Server;
import org.bukkit.entity.Player;

import com.uxplima.cosmetics.adapter.outbound.economy.CosmeticsWallet;
import com.uxplima.cosmetics.application.port.Economy;
import com.uxplima.cosmetics.domain.Money;
import com.uxplima.uxmlib.scheduler.Scheduler;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

public final class WalletEconomy implements Economy {

    private static final long HOP_TIMEOUT_SECONDS = 5;

    private final Server server;
    private final Scheduler scheduler;
    private final CosmeticsWallet wallet;
    private final Supplier<String> currency;
    private final Supplier<DecimalFormat> format;
    private final Logger logger;

    public WalletEconomy(
            Server server,
            Scheduler scheduler,
            CosmeticsWallet wallet,
            Supplier<String> currency,
            Supplier<DecimalFormat> format,
            Logger logger) {
        this.server = Objects.requireNonNull(server, "server");
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.wallet = Objects.requireNonNull(wallet, "wallet");
        this.currency = Objects.requireNonNull(currency, "currency");
        this.format = Objects.requireNonNull(format, "format");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    @Override
    public boolean isAvailable() {
        return wallet.problemWith(currency.get()).isEmpty();
    }

    @Override
    public Money balance(UUID player) {
        double held = withPlayer(player, online -> wallet.balance(online, currency.get()), 0d);
        return new Money(Math.max(0d, held));
    }

    @Override
    public boolean withdraw(UUID player, Money amount) {
        Objects.requireNonNull(amount, "amount");
        if (amount.isFree()) {
            return false;
        }
        return withPlayer(player, online -> wallet.withdraw(online, currency.get(), amount.amount()), false);
    }

    @Override
    public boolean deposit(UUID player, Money amount) {
        Objects.requireNonNull(amount, "amount");
        if (amount.isFree()) {
            return false;
        }
        return withPlayer(player, online -> wallet.deposit(online, currency.get(), amount.amount()), false);
    }

    @Override
    public String format(Money amount) {
        Objects.requireNonNull(amount, "amount");
        return format.get().format(amount.amount());
    }

    private <T> T withPlayer(UUID player, Function<Player, T> work, T fallback) {
        Objects.requireNonNull(player, "player");
        @Nullable Player online = server.getPlayer(player);
        if (online == null) {
            return fallback;
        }
        if (server.isOwnedByCurrentRegion(online)) {
            return work.apply(online);
        }
        CompletableFuture<T> answer = new CompletableFuture<>();
        scheduler.entity(online, () -> {
            try {
                answer.complete(work.apply(online));
            } catch (RuntimeException failed) {
                answer.completeExceptionally(failed);
            }
        });
        return waitFor(answer, player, fallback);
    }

    private <T> T waitFor(CompletableFuture<T> answer, UUID player, T fallback) {
        try {
            return answer.get(HOP_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return fallback;
        } catch (ExecutionException | TimeoutException failed) {
            logger.warn("The balance of {} could not be reached in time, so nothing was taken.", player, failed);
            return fallback;
        }
    }
}
