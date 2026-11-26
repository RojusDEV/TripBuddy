package lt.tripbuddy.service;

import lt.tripbuddy.debt.InvalidExpenseException;

import java.math.BigDecimal;

final class Euros {

    private Euros() {}

    static long toCents(BigDecimal euros) {
        if (euros == null) {
            throw new InvalidExpenseException("Suma privaloma");
        }
        if (euros.stripTrailingZeros().scale() > 2) {
            throw new InvalidExpenseException("Suma gali turėti ne daugiau kaip 2 skaitmenis po kablelio: " + euros);
        }
        return euros.movePointRight(2).longValueExact();
    }

    static BigDecimal fromCents(long cents) {
        return BigDecimal.valueOf(cents, 2);
    }
}
