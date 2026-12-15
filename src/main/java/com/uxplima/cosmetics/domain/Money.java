package com.uxplima.cosmetics.domain;

public record Money(double amount) {

    private static final Money ZERO = new Money(0d);

    public Money {
        if (Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("an amount must be a real number, got: " + amount);
        }
        if (amount < 0d) {
            throw new IllegalArgumentException("an amount must not be negative, got: " + amount);
        }
    }

    public static Money zero() {
        return ZERO;
    }

    public boolean isFree() {
        return amount <= 0d;
    }

    public Money fraction(double fraction) {
        if (fraction < 0d || fraction > 1d) {
            throw new IllegalArgumentException("a fraction must be between 0 and 1, got: " + fraction);
        }
        return new Money(amount * fraction);
    }
}
