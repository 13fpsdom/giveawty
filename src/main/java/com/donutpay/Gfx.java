/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.util.Mth
 */
package com.donutpay;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

final class Gfx {
    private Gfx() {
    }

    static int argb(float alpha, int rgb) {
        int a = Mth.clamp((int)((int)(alpha * 255.0f)), (int)0, (int)255);
        return a << 24 | rgb & 0xFFFFFF;
    }

    static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 1, y, x + w - 1, y + 1, color);
        g.fill(x, y + 1, x + w, y + h - 1, color);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, color);
    }

    static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y, x + 1, y + h, color);
        g.fill(x + w - 1, y, x + w, y + h, color);
    }

    static int lerp(int a, int b, float t) {
        int r = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int ca = a >>> shift & 0xFF;
            int cb = b >>> shift & 0xFF;
            r |= ((int)((float)ca + (float)(cb - ca) * t) & 0xFF) << shift;
        }
        return r;
    }

    static int shade(int rgb, int pct) {
        int target = pct >= 0 ? 0xFFFFFF : 0;
        return Gfx.lerp(rgb & 0xFFFFFF, target, Math.min(1.0f, (float)Math.abs(pct) / 100.0f)) & 0xFFFFFF;
    }

    static void vgradient(GuiGraphicsExtractor g, int x, int y, int w, int h, int top, int bottom) {
        for (int i = 0; i < h; ++i) {
            float t = h <= 1 ? 0.0f : (float)i / (float)(h - 1);
            g.fill(x, y + i, x + w, y + i + 1, Gfx.lerp(top, bottom, t));
        }
    }

    static int width(Font font, String s, float scale) {
        return (int)Math.ceil((float)font.width(s) * scale);
    }

    static void text(GuiGraphicsExtractor g, Font font, String s, int x, int y, float scale, int rgb, float alpha, boolean shadow) {
        int a = Mth.clamp((int)((int)(alpha * 255.0f)), (int)0, (int)255);
        if (a < 8) {
            return;
        }
        g.pose().pushMatrix();
        g.pose().translate((float)x, (float)y);
        g.pose().scale(scale, scale);
        g.text(font, s, 0, 0, a << 24 | rgb & 0xFFFFFF, shadow);
        g.pose().popMatrix();
    }

    static void fitText(GuiGraphicsExtractor g, Font font, String s, int x, int y, float scale, int maxWidth, int rgb, float alpha) {
        float w = (float)font.width(s) * scale;
        if (w > (float)maxWidth) {
            scale *= (float)maxWidth / w;
        }
        Gfx.text(g, font, s, x, y, scale, rgb, alpha, true);
    }

    static int rainbow(long now, float offset) {
        return Mth.hsvToRgb((float)(((float)(now / 6L % 360L) / 360.0f + offset) % 1.0f), (float)0.8f, (float)1.0f);
    }
}

