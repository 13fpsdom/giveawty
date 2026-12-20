/*
 * Decompiled with CFR 0.152.
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Money;
import com.donutpay.Notices;
import com.donutpay.PaymentParser;
import com.donutpay.ProfitTracker;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class SellTracker {
    private static final Pattern SOLD = Pattern.compile("(?i)\\bsold\\b.*?\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KMBT]?)(?![A-Za-z])");
    private static long windowEnd = 0L;
    private static long closeAt = 0L;
    private static final List<Long> LINES = new ArrayList<Long>();
    static long lastSell = 0L;

    private SellTracker() {
    }

    static void onCommand(String lower) {
        if (!DonutPayConfig.get().sellCount) {
            return;
        }
        if (lower.equals("sell") || lower.startsWith("sell ")) {
            LINES.clear();
            closeAt = windowEnd = System.currentTimeMillis() + 3500L;
        }
    }

    static void onMessage(String text) {
        DonutPayConfig c = DonutPayConfig.get();
        if (!c.sellCount) {
            return;
        }
        long now = System.currentTimeMillis();
        boolean inWindow = now < windowEnd;
        String t = text.strip();
        long amt = -1L;
        boolean viaSold = false;
        Matcher m = SOLD.matcher(t);
        if (m.find()) {
            amt = PaymentParser.toNumber(m.group(1).replace(",", ""), m.group(2));
            viaSold = true;
        } else if (inWindow) {
            String b = t.startsWith("+") ? t.substring(1).strip() : t;
            amt = PaymentParser.parseAmount(b);
        }
        if (amt <= 0L) {
            return;
        }
        if (!inWindow) {
            if (viaSold && c.sellAnyTime) {
                SellTracker.commit(amt);
            }
            return;
        }
        LINES.add(amt);
        closeAt = Math.max(closeAt, now + 1200L);
        windowEnd = Math.max(windowEnd, now + 800L);
    }

    static void tick() {
        if (LINES.isEmpty()) {
            return;
        }
        if (System.currentTimeMillis() < closeAt) {
            return;
        }
        DonutPayConfig c = DonutPayConfig.get();
        long v = 0L;
        switch (c.sellMode) {
            case "last": {
                v = LINES.get(LINES.size() - 1);
                break;
            }
            case "sum": {
                for (long l : LINES) {
                    v += l;
                }
                break;
            }
            default: {
                for (long l : LINES) {
                    v = Math.max(v, l);
                }
            }
        }
        LINES.clear();
        SellTracker.commit(v);
    }

    private static void commit(long v) {
        if (v <= 0L) {
            return;
        }
        lastSell = v;
        if (ProfitTracker.isTracking()) {
            ProfitTracker.add(v);
            Notices.push("Sell +$" + Money.format(v) + " added to profit", 8191802);
        } else {
            Notices.push("Sell $" + Money.format(v) + " (profit counting is paused)", 0xAAAAAA);
        }
    }
}

