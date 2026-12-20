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
import com.donutpay.Money;
import com.donutpay.ProfitHud;
import com.donutpay.ProfitTracker;
import com.donutpay.StreakHud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

public final class TaxHud {
    private TaxHud() {
    }

    static boolean visible() {
        DonutPayConfig c = DonutPayConfig.get();
        return c.taxTrack && c.taxHud;
    }

    private static String value() {
        return "-$" + Money.format(ProfitTracker.getTaxLost());
    }

    private static String title() {
        String t;
        DonutPayConfig c = DonutPayConfig.get();
        String object = t = c.taxHudTitleText == null || c.taxHudTitleText.isBlank() ? "TAX LOST" : c.taxHudTitleText;
        if (c.taxHudShowPaused && !ProfitTracker.isTracking()) {
            t = (String)t + " - PAUSED";
        }
        return t;
    }

    static int[] size(Font font) {
        DonutPayConfig c = DonutPayConfig.get();
        int left = c.taxHudAccentBar ? 9 : 6;
        return new int[]{left + Math.max(Gfx.width(font, TaxHud.title(), 0.75f), Gfx.width(font, TaxHud.value(), 1.4f)) + 7, 34};
    }

    static int[] rect(Minecraft mc, int guiW, int guiH) {
        int y;
        int x;
        DonutPayConfig c = DonutPayConfig.get();
        int[] sz = TaxHud.size(mc.font);
        int wpx = (int)Math.ceil((float)sz[0] * c.taxHudScale);
        int hpx = (int)Math.ceil((float)sz[1] * c.taxHudScale);
        if (c.taxHudAutoPos) {
            int[] pr = ProfitHud.rect(mc, guiW, guiH);
            int bottom = pr[1] + pr[3];
            if (StreakHud.separate()) {
                int[] sr = StreakHud.rect(mc, guiW, guiH);
                bottom = Math.max(bottom, sr[1] + sr[3]);
            }
            x = guiW - wpx - 3;
            y = bottom + 4;
        } else {
            x = (int)(c.taxHudX * (double)Math.max(0, guiW - wpx));
            y = (int)(c.taxHudY * (double)Math.max(0, guiH - hpx));
        }
        return new int[]{x, Mth.clamp((int)y, (int)0, (int)Math.max(0, guiH - hpx)), wpx, hpx};
    }

    static void moveTo(int px, int py, int guiW, int guiH, int wpx, int hpx) {
        DonutPayConfig c = DonutPayConfig.get();
        c.taxHudAutoPos = false;
        c.taxHudX = Mth.clamp((double)((double)px / (double)Math.max(1, guiW - wpx)), (double)0.0, (double)1.0);
        c.taxHudY = Mth.clamp((double)((double)py / (double)Math.max(1, guiH - hpx)), (double)0.0, (double)1.0);
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !TaxHud.visible()) {
            return;
        }
        if (mc.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        TaxHud.drawAt(g, mc.font, TaxHud.rect(mc, g.guiWidth(), g.guiHeight()));
    }

    static void drawAt(GuiGraphicsExtractor g, Font font, int[] r) {
        boolean zero;
        DonutPayConfig c = DonutPayConfig.get();
        g.pose().pushMatrix();
        g.pose().translate((float)r[0], (float)r[1]);
        g.pose().scale(c.taxHudScale, c.taxHudScale);
        int[] sz = TaxHud.size(font);
        int w = sz[0];
        int h = sz[1];
        int accent = c.taxHudRainbow ? Gfx.rainbow(System.currentTimeMillis(), 0.0f) : DonutPayConfig.rgb(c.taxHudAccent);
        int bg = DonutPayConfig.rgb(c.taxHudBgColor);
        float opacity = (float)c.taxHudBgOpacity / 100.0f;
        if (c.taxHudBorder) {
            Gfx.rounded(g, 0, 0, w, h, c.taxHudAccentBar ? Gfx.argb(0.55f, accent) : Gfx.argb(0.15f, 0xFFFFFF));
            Gfx.rounded(g, 1, 1, w - 2, h - 2, Gfx.argb(opacity, bg));
        } else {
            Gfx.rounded(g, 0, 0, w, h, Gfx.argb(opacity, bg));
        }
        if (c.taxHudAccentBar) {
            g.fill(1, 3, 4, h - 3, 0xFF000000 | accent);
        }
        int left = c.taxHudAccentBar ? 9 : 6;
        boolean bl = zero = ProfitTracker.getTaxLost() == 0L;
        int valueRgb = c.taxHudRainbow ? Gfx.rainbow(System.currentTimeMillis(), 0.3f) : (zero ? DonutPayConfig.rgb(c.taxHudZeroColor) : DonutPayConfig.rgb(c.taxHudColor));
        Gfx.text(g, font, TaxHud.title(), left, 6, 0.75f, DonutPayConfig.rgb(c.taxHudTitleColor), 1.0f, true);
        Gfx.text(g, font, TaxHud.value(), left, 16, 1.4f, valueRgb, 1.0f, true);
        g.pose().popMatrix();
    }
}

