/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 */
package com.donutpay;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class ProfitTracker {
    private static boolean tracking = false;
    private static long profit = 0L;
    private static int streak = 0;
    private static long streakChangedMs = 0L;
    private static long taxLost = 0L;

    private ProfitTracker() {
    }

    public static long getTaxLost() {
        return taxLost;
    }

    public static boolean isTracking() {
        return tracking;
    }

    public static long getProfit() {
        return profit;
    }

    public static int getStreak() {
        return streak;
    }

    public static long streakChangedMs() {
        return streakChangedMs;
    }

    public static void set(long value) {
        profit = value;
        ProfitTracker.save();
    }

    public static void addTax(long tax) {
        if (tax <= 0L) {
            return;
        }
        taxLost += tax;
        ProfitTracker.save();
    }

    public static void resetTax() {
        taxLost = 0L;
        ProfitTracker.save();
    }

    public static void toggle() {
        tracking = !tracking;
        ProfitTracker.save();
    }

    public static void reset() {
        profit = 0L;
        ProfitTracker.save();
    }

    public static void add(long amount) {
        if (!tracking) {
            return;
        }
        profit += amount;
        ProfitTracker.save();
    }

    public static void win() {
        ++streak;
        streakChangedMs = System.currentTimeMillis();
        ProfitTracker.save();
    }

    public static void lose() {
        streak = 0;
        streakChangedMs = System.currentTimeMillis();
        ProfitTracker.save();
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("donutpay.properties");
    }

    public static void load() {
        Path f = ProfitTracker.file();
        if (!Files.exists(f, new LinkOption[0])) {
            return;
        }
        try (BufferedReader r = Files.newBufferedReader(f);){
            Properties p = new Properties();
            p.load(r);
            tracking = Boolean.parseBoolean(p.getProperty("tracking", "false"));
            profit = Long.parseLong(p.getProperty("profit", "0"));
            streak = Integer.parseInt(p.getProperty("streak", "0"));
            taxLost = Long.parseLong(p.getProperty("taxLost", "0"));
        }
        catch (IOException | NumberFormatException e) {
            System.err.println("[Ehxy's DonutSMP Mod] Could not read data: " + String.valueOf(e));
        }
    }

    private static void save() {
        try (BufferedWriter w = Files.newBufferedWriter(ProfitTracker.file(), new OpenOption[0]);){
            Properties p = new Properties();
            p.setProperty("tracking", Boolean.toString(tracking));
            p.setProperty("profit", Long.toString(profit));
            p.setProperty("streak", Integer.toString(streak));
            p.setProperty("taxLost", Long.toString(taxLost));
            p.store(w, "Ehxy's DonutSMP Mod - saved data");
        }
        catch (IOException e) {
            System.err.println("[Ehxy's DonutSMP Mod] Could not save data: " + String.valueOf(e));
        }
    }
}

