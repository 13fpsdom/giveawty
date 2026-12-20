/*
 * Decompiled with CFR 0.152.
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Money;
import com.donutpay.Notices;
import com.donutpay.PaymentParser;
import com.donutpay.ProfitTracker;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class BuyTracker {
    private static final Pattern BOUGHT = Pattern.compile("(?i)^\\W{0,3}you\\s+bought\\s+(.+?)\\s+for\\s+\\$\\s?(\\d[\\d,]*(?:\\.\\d+)?)\\s?([KMBT]?)(?![A-Za-z])");
    private static String lastText = "";
    private static long lastMs = 0L;
    static long lastBuy = 0L;

    private BuyTracker() {
    }

    static void onMessage(String text) {
        if (!DonutPayConfig.get().buyCount) {
            return;
        }
        String t = text.strip();
        Matcher m = BOUGHT.matcher(t);
        if (!m.find()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (t.equals(lastText) && now - lastMs < 400L) {
            return;
        }
        lastText = t;
        lastMs = now;
        long amt = PaymentParser.toNumber(m.group(2).replace(",", ""), m.group(3));
        if (amt <= 0L) {
            return;
        }
        Object item = m.group(1).strip();
        if (((String)item).length() > 40) {
            item = ((String)item).substring(0, 40) + "...";
        }
        lastBuy = amt;
        if (ProfitTracker.isTracking()) {
            ProfitTracker.add(-amt);
            Notices.push("Bought " + (String)item + ": -$" + Money.format(amt) + " from profit", 0xFF6B6B);
        } else {
            Notices.push("Bought " + (String)item + " for $" + Money.format(amt) + " (profit counting is paused)", 0xAAAAAA);
        }
    }
}

