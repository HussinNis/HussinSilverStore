package com.hussein.silverstore.utils;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class FormatUtils {

    private static final DecimalFormat PRICE_FORMAT;
    private static final DecimalFormat WEIGHT_FORMAT;
    private static final DecimalFormat SHORT_FORMAT;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        PRICE_FORMAT = new DecimalFormat("#,##0.00", symbols);
        WEIGHT_FORMAT = new DecimalFormat("#,##0.###", symbols);
        SHORT_FORMAT = new DecimalFormat("#,##0.##", symbols);
    }

    public static String formatPrice(double price) {
        return PRICE_FORMAT.format(price) + " USD";
    }

    public static String formatPriceNoUnit(double price) {
        return PRICE_FORMAT.format(price);
    }

    public static String formatWeight(double grams) {
        if (grams >= 1000) {
            return SHORT_FORMAT.format(grams / 1000) + " كجم";
        }
        return WEIGHT_FORMAT.format(grams) + " جرام";
    }

    public static String formatWeightGrams(double grams) {
        return WEIGHT_FORMAT.format(grams) + " جرام";
    }

    public static String formatSilverOunce(double price) {
        return PRICE_FORMAT.format(price);
    }

    public static String formatPercent(double value) {
        return SHORT_FORMAT.format(value * 100) + "%";
    }
}
