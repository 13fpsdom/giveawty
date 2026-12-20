/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.DeltaTracker
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.util.Mth
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Gfx;
import com.donutpay.HudEditorScreen;
import com.donutpay.ProfitHud;
import com.donutpay.ProfitTracker;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

public final class StreakHud {
    private StreakHud() {
    }

    static void drawLine(GuiGraphicsExtractor g, Font font, int centerX, int y, float scale) {
        DonutPayConfig c = DonutPayConfig.get();
        String label = "Win streak: ";
        String num = Integer.toString(ProfitTracker.getStreak());
        float pop = Mth.clamp((float)(1.0f - (float)(System.currentTimeMillis() - ProfitTracker.streakChangedMs()) / 450.0f), (float)0.0f, (float)1.0f);
        int total = Gfx.width(font, label, scale) + Gfx.width(font, num, scale);
        int x = centerX - total / 2;
        Gfx.text(g, font, label, x, y, scale, DonutPayConfig.rgb(c.streakLabelColor), 1.0f, true);
        int nx = x + Gfx.width(font, label, scale);
        int numRgb = Gfx.lerp(DonutPayConfig.rgb(c.streakNumColor), 0xFFFFFF, pop) & 0xFFFFFF;
        Gfx.text(g, font, num, nx, y - (int)(pop * 2.0f), scale * (1.0f + 0.35f * pop), numRgb, 1.0f, true);
    }

    static boolean separate() {
        DonutPayConfig c = DonutPayConfig.get();
        return c.streakEnabled && c.streakSeparate;
    }

    static int[] size(Font font) {
        DonutPayConfig c = DonutPayConfig.get();
        int left = c.streakAccentBar ? 9 : 6;
        int textW = Math.max(Gfx.width(font, "WIN STREAK", 0.75f), Gfx.width(font, Integer.toString(ProfitTracker.getStreak()), 1.89f));
        return new int[]{left + textW + 7, 34};
    }

    static int[] rect(Minecraft mc, int guiW, int guiH) {
        int y;
        int x;
        DonutPayConfig c = DonutPayConfig.get();
        int[] sz = StreakHud.size(mc.font);
        int wpx = (int)Math.ceil((float)sz[0] * c.streakScale);
        int hpx = (int)Math.ceil((float)sz[1] * c.streakScale);
        if (c.streakAutoPos) {
            int[] pr = ProfitHud.rect(mc, guiW, guiH);
            x = pr[0] + pr[2] - wpx;
            y = pr[1] + pr[3] + 4;
        } else {
            x = (int)(c.streakX * (double)Math.max(0, guiW - wpx));
            y = (int)(c.streakY * (double)Math.max(0, guiH - hpx));
        }
        return new int[]{x, Mth.clamp((int)y, (int)0, (int)Math.max(0, guiH - hpx)), wpx, hpx};
    }

    static void moveTo(int px, int py, int guiW, int guiH, int wpx, int hpx) {
        DonutPayConfig c = DonutPayConfig.get();
        c.streakAutoPos = false;
        c.streakX = Mth.clamp((double)((double)px / (double)Math.max(1, guiW - wpx)), (double)0.0, (double)1.0);
        c.streakY = Mth.clamp((double)((double)py / (double)Math.max(1, guiH - hpx)), (double)0.0, (double)1.0);
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (!StreakHud.separate()) {
            return;
        }
        if (mc.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        StreakHud.drawAt(g, mc.font, StreakHud.rect(mc, g.guiWidth(), g.guiHeight()));
    }

    static void drawAt(GuiGraphicsExtractor g, Font font, int[] r) {
        DonutPayConfig c = DonutPayConfig.get();
        g.pose().pushMatrix();
        g.pose().translate((float)r[0], (float)r[1]);
        g.pose().scale(c.streakScale, c.streakScale);
        int[] sz = StreakHud.size(font);
        int w = sz[0];
        int h = sz[1];
        int accent = DonutPayConfig.rgb(c.streakAccentColor);
        int bg = DonutPayConfig.rgb(c.streakBgColor);
        float opacity = (float)c.streakBgOpacity / 100.0f;
        if (c.streakBorder) {
            Gfx.rounded(g, 0, 0, w, h, c.streakAccentBar ? Gfx.argb(0.55f, accent) : Gfx.argb(0.15f, 0xFFFFFF));
            Gfx.rounded(g, 1, 1, w - 2, h - 2, Gfx.argb(opacity, bg));
        } else {
            Gfx.rounded(g, 0, 0, w, h, Gfx.argb(opacity, bg));
        }
        if (c.streakAccentBar) {
            g.fill(1, 3, 4, h - 3, 0xFF000000 | accent);
        }
        float pop = Mth.clamp((float)(1.0f - (float)(System.currentTimeMillis() - ProfitTracker.streakChangedMs()) / 450.0f), (float)0.0f, (float)1.0f);
        String title = "WIN STREAK";
        String num = Integer.toString(ProfitTracker.getStreak());
        float numScale = 1.4f * (1.0f + 0.35f * pop);
        Gfx.text(g, font, title, (w - Gfx.width(font, title, 0.75f)) / 2, 6, 0.75f, DonutPayConfig.rgb(c.streakLabelColor), 1.0f, true);
        int numRgb = Gfx.lerp(DonutPayConfig.rgb(c.streakNumColor), 0xFFFFFF, pop) & 0xFFFFFF;
        Gfx.text(g, font, num, (w - Gfx.width(font, num, numScale)) / 2, 16 - (int)(pop * 2.0f), numScale, numRgb, 1.0f, true);
        g.pose().popMatrix();
    }
}

