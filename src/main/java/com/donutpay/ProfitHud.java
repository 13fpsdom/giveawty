/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.DeltaTracker
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.util.Mth
 *  net.minecraft.world.scores.DisplaySlot
 *  net.minecraft.world.scores.Objective
 *  net.minecraft.world.scores.Scoreboard
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Gfx;
import com.donutpay.HudEditorScreen;
import com.donutpay.Money;
import com.donutpay.ProfitTracker;
import com.donutpay.StreakHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;

public final class ProfitHud {
    private static final float TITLE_SCALE = 0.75f;
    private static final float VALUE_SCALE = 1.4f;

    private ProfitHud() {
    }

    private static String title() {
        boolean paused = !ProfitTracker.isTracking() && DonutPayConfig.get().profitShowPaused;
        return paused ? "PROFIT OF THE DAY - PAUSED" : "PROFIT OF THE DAY";
    }

    private static String value() {
        return Money.signed(ProfitTracker.getProfit());
    }

    private static boolean withStreak() {
        DonutPayConfig c = DonutPayConfig.get();
        return c.streakEnabled && !c.streakSeparate;
    }

    private static String streakLabel() {
        return "Win streak: ";
    }

    static int[] size(Font font) {
        DonutPayConfig c = DonutPayConfig.get();
        int left = c.profitAccent ? 9 : 6;
        int textW = Math.max(Gfx.width(font, ProfitHud.title(), 0.75f), Gfx.width(font, ProfitHud.value(), 1.4f));
        int h = 34;
        if (ProfitHud.withStreak()) {
            int sw = Gfx.width(font, ProfitHud.streakLabel() + ProfitTracker.getStreak(), 0.95f) + 8;
            textW = Math.max(textW, sw);
            h += 13;
        }
        return new int[]{left + textW + 7, h};
    }

    static int[] rect(Minecraft mc, int guiW, int guiH) {
        int y;
        int x;
        DonutPayConfig c = DonutPayConfig.get();
        int[] sz = ProfitHud.size(mc.font);
        int wpx = (int)Math.ceil((float)sz[0] * c.profitScale);
        int hpx = (int)Math.ceil((float)sz[1] * c.profitScale);
        if (c.profitAutoPos) {
            x = guiW - wpx - 3;
            y = ProfitHud.autoY(mc, guiH);
        } else {
            x = (int)(c.profitX * (double)Math.max(0, guiW - wpx));
            y = (int)(c.profitY * (double)Math.max(0, guiH - hpx));
        }
        return new int[]{x, Mth.clamp((int)y, (int)0, (int)Math.max(0, guiH - hpx)), wpx, hpx};
    }

    static int autoY(Minecraft mc, int guiH) {
        int y = guiH / 2 + 10;
        try {
            Scoreboard sb;
            Objective obj;
            if (mc.level != null && (obj = (sb = mc.level.getScoreboard()).getDisplayObjective(DisplaySlot.SIDEBAR)) != null) {
                int lines = Math.min(15, sb.listPlayerScores(obj).size());
                y = guiH / 2 + lines * 9 / 3 + 14;
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        return y;
    }

    static void moveTo(int px, int py, int guiW, int guiH, int wpx, int hpx) {
        DonutPayConfig c = DonutPayConfig.get();
        c.profitAutoPos = false;
        c.profitX = Mth.clamp((double)((double)px / (double)Math.max(1, guiW - wpx)), (double)0.0, (double)1.0);
        c.profitY = Mth.clamp((double)((double)py / (double)Math.max(1, guiH - hpx)), (double)0.0, (double)1.0);
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (!DonutPayConfig.get().profitEnabled) {
            return;
        }
        if (mc.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        ProfitHud.drawAt(g, mc.font, ProfitHud.rect(mc, g.guiWidth(), g.guiHeight()));
    }

    static void drawAt(GuiGraphicsExtractor g, Font font, int[] r) {
        g.pose().pushMatrix();
        g.pose().translate((float)r[0], (float)r[1]);
        g.pose().scale(DonutPayConfig.get().profitScale, DonutPayConfig.get().profitScale);
        ProfitHud.draw(g, font);
        g.pose().popMatrix();
    }

    private static void draw(GuiGraphicsExtractor g, Font font) {
        int titleRgb;
        DonutPayConfig c = DonutPayConfig.get();
        int[] sz = ProfitHud.size(font);
        int w = sz[0];
        int h = sz[1];
        long profit = ProfitTracker.getProfit();
        boolean tracking = ProfitTracker.isTracking();
        int accent = DonutPayConfig.rgb(c.profitAccentColor);
        int bg = DonutPayConfig.rgb(c.profitBgColor);
        float opacity = (float)c.profitBgOpacity / 100.0f;
        if (c.profitBorder) {
            Gfx.rounded(g, 0, 0, w, h, c.profitAccent ? Gfx.argb(0.55f, accent) : Gfx.argb(0.15f, 0xFFFFFF));
            Gfx.rounded(g, 1, 1, w - 2, h - 2, Gfx.argb(opacity, bg));
        } else {
            Gfx.rounded(g, 0, 0, w, h, Gfx.argb(opacity, bg));
        }
        if (c.profitAccent) {
            g.fill(1, 3, 4, h - 3, 0xFF000000 | accent);
        }
        int left = c.profitAccent ? 9 : 6;
        int n = titleRgb = tracking ? DonutPayConfig.rgb(c.profitTitleColor) : 0xAAAAAA;
        int valueRgb = profit > 0L ? DonutPayConfig.rgb(c.profitGainColor) : (profit < 0L ? DonutPayConfig.rgb(c.profitLossColor) : DonutPayConfig.rgb(c.profitZeroColor));
        Gfx.text(g, font, ProfitHud.title(), left, 6, 0.75f, titleRgb, 1.0f, true);
        Gfx.text(g, font, ProfitHud.value(), left, 16, 1.4f, valueRgb, 1.0f, true);
        if (ProfitHud.withStreak()) {
            StreakHud.drawLine(g, font, w / 2, 31, 0.95f);
        }
    }
}

