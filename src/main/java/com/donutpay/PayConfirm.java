/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.multiplayer.ClientPacketListener
 */
package com.donutpay;

import com.donutpay.ConfirmPayScreen;
import com.donutpay.DonutPayConfig;
import com.donutpay.PaymentParser;
import com.donutpay.ProfitTracker;
import com.donutpay.SellTracker;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;

final class PayConfirm {
    private static final Pattern PAY = Pattern.compile("^pay\\s+(\\S+)\\s+(\\S+)\\s*$", 2);
    private static boolean bypass = false;
    private static Screen pending;
    private static int pendingTicks;

    private PayConfirm() {
    }

    static void openScreen(Screen s) {
        PayConfirm.open(s);
    }

    private static void open(Screen s) {
        pending = s;
        pendingTicks = 2;
    }

    static boolean onCommand(String command) {
        if (bypass) {
            return true;
        }
        DonutPayConfig c = DonutPayConfig.get();
        String cmd = command.strip();
        if (cmd.startsWith("/")) {
            cmd = cmd.substring(1);
        }
        String lower = cmd.toLowerCase();
        SellTracker.onCommand(lower);
        if (c.streakCommands && lower.equals("win")) {
            ProfitTracker.win();
            return false;
        }
        if (c.streakCommands && lower.equals("lose")) {
            ProfitTracker.lose();
            return false;
        }
        if (!c.confirmEnabled) {
            return true;
        }
        Matcher m = PAY.matcher(cmd);
        if (!m.matches()) {
            return true;
        }
        long amount = PaymentParser.parseAmount(m.group(2));
        if (amount <= 0L || amount < c.confirmMin) {
            return true;
        }
        PayConfirm.open(new ConfirmPayScreen(null, m.group(1), amount, cmd));
        return false;
    }

    static void tick(Minecraft mc) {
        if (pending != null && --pendingTicks <= 0) {
            Screen s = pending;
            pending = null;
            mc.setScreenAndShow(s);
        }
    }

    static void send(String command) {
        ClientPacketListener conn = Minecraft.getInstance().getConnection();
        if (conn == null) {
            return;
        }
        bypass = true;
        try {
            conn.sendCommand(command);
        }
        finally {
            bypass = false;
        }
    }
}

