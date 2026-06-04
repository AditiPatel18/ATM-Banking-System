package com.atm.util;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Currency formatting for display across the UI.
 */
public final class CurrencyUtil {
    private static final NumberFormat FORMAT = NumberFormat.getCurrencyInstance(Locale.US);

    private CurrencyUtil() {
    }

    public static String format(double amount) {
        return FORMAT.format(amount);
    }

    public static boolean isValidAmount(String input) {
        if (input == null || input.isBlank()) {
            return false;
        }
        try {
            double value = Double.parseDouble(input.trim());
            return value > 0 && !Double.isInfinite(value) && !Double.isNaN(value);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static double parseAmount(String input) {
        return Double.parseDouble(input.trim());
    }
}
