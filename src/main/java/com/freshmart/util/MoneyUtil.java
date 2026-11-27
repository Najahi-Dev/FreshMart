package com.freshmart.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Money helper. All money is BigDecimal, rounded to 2 decimals with HALF_UP.
 * BigDecimal is used instead of double because double cannot store values
 * like 0.1 exactly and would give rounding errors on bills.
 */
public final class MoneyUtil {

    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private MoneyUtil() {
        // utility class, no instances
    }

    /** Rounds an amount to 2 decimals using HALF_UP. */
    public static BigDecimal round(BigDecimal amount) {
        return amount.setScale(SCALE, ROUNDING);
    }

    /** Builds a rounded money value from a plain number, for example MoneyUtil.of("350"). */
    public static BigDecimal of(String amount) {
        return round(new BigDecimal(amount));
    }

    /** Formats an amount for display, for example 11653.00 becomes "11,653.00". */
    public static String format(BigDecimal amount) {
        return String.format("%,.2f", round(amount));
    }
}
