/*
 * Decompiled with CFR 0.152.
 */
package com.donutpay;

import java.math.BigDecimal;
import java.util.Locale;

public final class Money {
    private Money() {
    }

    public static String format(long value) {
        long a = Math.abs(value);
        if (a >= 1000000000000L) {
            return Money.trim((double)a / 1.0E12) + "T";
        }
        if (a >= 1000000000L) {
            return Money.trim((double)a / 1.0E9) + "B";
        }
        if (a >= 1000000L) {
            return Money.trim((double)a / 1000000.0) + "M";
        }
        if (a >= 1000L) {
            return Money.trim((double)a / 1000.0) + "K";
        }
        return Long.toString(a);
    }

    public static String signed(long value) {
        String sign = value > 0L ? "+" : (value < 0L ? "-" : "");
        return sign + "$" + Money.format(value);
    }

    private static String trim(double x) {
        String s = String.format(Locale.ROOT, "%.2f", x);
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        return s;
    }

    public static String command(long v) {
        if (v % 1000000000L == 0L) {
            return v / 1000000000L + "b";
        }
        if (v % 1000000L == 0L) {
            return v / 1000000L + "m";
        }
        if (v % 1000L == 0L) {
            return v / 1000L + "k";
        }
        return Long.toString(v);
    }

    static double unitMult(String unit) {
        return switch (unit == null ? "M" : unit) {
            case "K" -> 1000.0;
            case "B" -> 1.0E9;
            case "T" -> 1.0E12;
            default -> 1000000.0;
        };
    }

    static String[] splitAmount(long v) {
        String unit = v >= 1000000000000L ? "T" : (v >= 1000000000L ? "B" : (v >= 1000000L ? "M" : (v > 0L ? "K" : "M")));
        BigDecimal d = BigDecimal.valueOf(v).divide(BigDecimal.valueOf((long)Money.unitMult(unit)));
        String n = d.stripTrailingZeros().toPlainString();
        return new String[]{n, unit};
    }
}

