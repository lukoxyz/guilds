package com.github.lukoxyz.guilds.misc;

import java.text.NumberFormat;
import java.util.Locale;

public class NumberUtil {

    private static final NumberFormat NUMBER_FORMAT = NumberFormat.getNumberInstance(Locale.forLanguageTag("pt-BR"));

    static { NUMBER_FORMAT.setMaximumFractionDigits(2); }

    public static Integer parseToInt(String context) {

        try {

            double aDouble = Double.parseDouble(context);

            if (Double.isInfinite(aDouble) || Double.isNaN(aDouble)) return null;

            return Integer.parseInt(context);

        }

        catch (Exception ignored) { return null; }

    }

    public static Double parseToDouble(String context) {

        try {

            double aDouble = Double.parseDouble(context);

            if (Double.isInfinite(aDouble) || Double.isNaN(aDouble)) return null;

            return aDouble;

        }

        catch (Exception ignored) { return null; }

    }

    public static String numberFormat(double value) { return NUMBER_FORMAT.format(value); }

    public static String dateFormat(long value) {

        if (value <= 0) return "null";

        long days = value / (24 * 60 * 60 * 1000);
        value %= (24 * 60 * 60 * 1000);
        long hours = value / (60 * 60 * 1000);
        value %= (60 * 60 * 1000);
        long minutes = value / (60 * 1000);
        value %= (60 * 1000);
        long seconds = value / 1000;

        StringBuilder stringBuilder = new StringBuilder();

        if (days > 0) stringBuilder.append(days).append("d").append(" ");

        if (hours > 0) stringBuilder.append(hours).append("h").append(" ");

        if (minutes > 0) stringBuilder.append(minutes).append("m").append(" ");

        if (seconds > 0) stringBuilder.append(seconds).append("s").append(" ");

        String result = stringBuilder.toString().trim();

        if (result.isEmpty()) return "0s";

        return result;

    }

}
