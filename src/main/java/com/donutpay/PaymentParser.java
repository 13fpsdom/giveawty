/*
 * Decompiled with CFR 0.152.
 */
package com.donutpay;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class PaymentParser {
    private static final String NUM = "\\d[\\d,]*(?:\\.\\d+)?";
    private static final String AMOUNT = "(\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z]))";
    private static final Pattern RECEIVED = Pattern.compile("^([.\\w]{1,32}) paid you (\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z]))\\s*$");
    private static final Pattern SENT = Pattern.compile("^You paid ([.\\w]{1,32}) (\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z]))(.*)$");
    private static final Pattern TAX = Pattern.compile("\\+\\s*\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)(?![A-Za-z])");
    private static final Pattern BARE_AMOUNT = Pattern.compile("^\\$?\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KkMmBbTt]?)$");

    private PaymentParser() {
    }

    public static Payment parse(String rawMessage) {
        String msg = rawMessage.strip();
        Matcher m = RECEIVED.matcher(msg);
        if (m.matches()) {
            return new Payment(true, m.group(1), m.group(2), PaymentParser.toNumber(m.group(3), m.group(4)), 0L, "");
        }
        m = SENT.matcher(msg);
        if (m.matches()) {
            String rest = m.group(5).strip();
            long tax = 0L;
            Matcher t = TAX.matcher(rest);
            if (t.find()) {
                tax = PaymentParser.toNumber(t.group(1), t.group(2));
            }
            return new Payment(false, m.group(1), m.group(2), PaymentParser.toNumber(m.group(3), m.group(4)), tax, rest);
        }
        return null;
    }

    public static long parseAmount(String token) {
        Matcher m = BARE_AMOUNT.matcher(token.strip());
        if (!m.matches()) {
            return -1L;
        }
        return PaymentParser.toNumber(m.group(1), m.group(2));
    }

    static long toNumber(String number, String suffix) {
        long multiplier = switch (suffix.toUpperCase()) {
            case "K" -> 1000L;
            case "M" -> 1000000L;
            case "B" -> 1000000000L;
            case "T" -> 1000000000000L;
            default -> 1L;
        };
        return new BigDecimal(number.replace(",", "")).multiply(BigDecimal.valueOf(multiplier)).longValue();
    }

    public record Payment(boolean received, String name, String amountText, long amount, long tax, String rest) {
    }
}

