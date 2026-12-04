package org.example.model;

import org.example.model.exception.ValidationException;

/** An amount of money in Toman. It can never be negative. */
public record Money(long amount) implements Comparable<Money> {

    public static final Money ZERO = new Money(0);

    public Money {
        if (amount < 0) {
            throw new ValidationException("قیمت یا مبلغ نمی‌تواند منفی باشد.");
        }
    }

    public static Money of(long amount) {
        return new Money(amount);
    }

    public Money plus(Money other) {
        return new Money(Math.addExact(amount, other.amount));
    }

    public Money times(int quantity) {
        if (quantity < 0) {
            throw new ValidationException("تعداد نمی‌تواند منفی باشد.");
        }
        return new Money(Math.multiplyExact(amount, (long) quantity));
    }

    public boolean isZero() {
        return amount == 0;
    }

    @Override
    public int compareTo(Money other) {
        return Long.compare(amount, other.amount);
    }
}
