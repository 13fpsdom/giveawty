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
import com.donutpay.Face;
import com.donutpay.Gfx;
import com.donutpay.HudEditorScreen;
import com.donutpay.Money;
import com.donutpay.PopupFx;
import com.donutpay.Sounds;
import com.donutpay.Ui;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

public final class PaymentPopup {
    private static final Deque<Alert> QUEUE = new ArrayDeque<Alert>();
    private static Alert current;
    private static long startMs;
    private static boolean compact;
    private static final Alert SAMPLE;

    private PaymentPopup() {
    }

    public static void push(String name, long amount) {
        boolean record;
        DonutPayConfig c = DonutPayConfig.get();
        Face.prefetch(name);
        boolean bl = record = c.popupBest > 0L && amount > c.popupBest;
        if (amount > c.popupBest) {
            c.popupBest = amount;
            DonutPayConfig.save();
        }
        QUEUE.add(new Alert(name, amount, record));
    }

    public static void test() {
        QUEUE.add(new Alert("ExamplePlayer", 5000000000L, true));
        Face.prefetch("ExamplePlayer");
    }

    public static void test(long amount) {
        QUEUE.add(new Alert("ExamplePlayer", amount, false));
        Face.prefetch("ExamplePlayer");
    }

    private static long duration() {
        long base = Math.max(500L, (long)(DonutPayConfig.get().popupDurationSec * 1000.0f));
        if (compact) {
            return Math.max(600L, base / 2L);
        }
        return QUEUE.isEmpty() ? base : Math.max(900L, (long)((double)base * 0.6));
    }

    private static float tierScale(long amount) {
        if (!DonutPayConfig.get().popupTiers) {
            return 1.0f;
        }
        return switch (PopupFx.tier(amount)) {
            case 0 -> 0.92f;
            case 1 -> 1.0f;
            case 2 -> 1.1f;
            default -> 1.2f;
        };
    }

    
static int[] anchor(int guiW, int guiH, int wpx, int hpx) {
    int x;
    DonutPayConfig c = DonutPayConfig.get();

    int y = switch (c.popupPreset == null ? "custom" : c.popupPreset) {
        case "top" -> {
            x = (guiW - wpx) / 2;
            yield 14;
        }
        case "topleft" -> {
            x = 10;
            yield 14;
        }
        case "topright" -> {
            x = guiW - wpx - 10;
            yield 14;
        }
        case "center" -> {
            x = (guiW - wpx) / 2;
            yield (guiH - hpx) / 2;
        }
        case "lower" -> {
            x = (guiW - wpx) / 2;
            yield (int)(guiH * 0.7) - hpx / 2;
        }
        case "bottom" -> {
            x = (guiW - wpx) / 2;
            yield guiH - hpx - 40;
        }
        default -> {
            x = (int)(c.popupX * Math.max(0, guiW - wpx));
            yield (int)(c.popupY * Math.max(0, guiH - hpx));
        }
    };

    return new int[] {
        Mth.clamp(x, 0, Math.max(0, guiW - wpx)),
        Mth.clamp(y, 0, Math.max(0, guiH - hpx))
    };
}

        int x;
        String p;
        DonutPayConfig c = DonutPayConfig.get();
        return new int[]{Mth.clamp((int)x, (int)0, (int)Math.max(0, guiW - wpx)), Mth.clamp((int)(switch (p = c.popupPreset == null ? "custom" : c.popupPreset) {
            case "top" -> {
                x = (guiW - wpx) / 2;
                yield 14;
            }
            case "topleft" -> {
                x = 10;
                yield 14;
            }
            case "topright" -> {
                x = guiW - wpx - 10;
                yield 14;
            }
            case "center" -> {
                x = (guiW - wpx) / 2;
                yield (guiH - hpx) / 2;
            }
            case "lower" -> {
                x = (guiW - wpx) / 2;
                yield (int)((double)guiH * 0.7) - hpx / 2;
            }
            case "bottom" -> {
                x = (guiW - wpx) / 2;
                yield guiH - hpx - 40;
            }
            default -> {
                x = (int)(c.popupX * (double)Math.max(0, guiW - wpx));
                yield (int)(c.popupY * (double)Math.max(0, guiH - hpx));
            }
        }), (int)0, (int)Math.max(0, guiH - hpx))};
    }

    public static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        Alert next;
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui.screen() instanceof HudEditorScreen) {
            return;
        }
        DonutPayConfig c = DonutPayConfig.get();
        long now = System.currentTimeMillis();
        int gw = g.guiWidth();
        int gh = g.guiHeight();
        if (current != null && now - startMs >= PaymentPopup.duration()) {
            current = null;
        }
        boolean started = false;
        if (current == null && (next = QUEUE.poll()) != null) {
            current = next;
            startMs = now;
            compact = !QUEUE.isEmpty();
            started = true;
            if (c.soundEnabled && (!compact || c.soundForQueued)) {
                Sounds.playPopup();
            }
        }
        PopupFx.renderBack(g, gw, gh, now);
        if (current != null) {
            long t = now - startMs;
            long dur = PaymentPopup.duration();
            int[] sz = PaymentPopup.size(mc.font, current, compact);
            float sc = c.popupScale * PaymentPopup.tierScale(current.amount());
            int wpx = (int)((float)sz[0] * sc);
            int hpx = (int)((float)sz[1] * sc);
            int[] pos = PaymentPopup.anchor(gw, gh, wpx, hpx);
            int px = pos[0];
            int py = pos[1];
            if (started && !compact) {
                int accent = c.popupRainbow ? Gfx.rainbow(now, 0.0f) : DonutPayConfig.rgb(c.popupBorderColor);
                PopupFx.trigger(current.amount(), gw, gh, (float)px + (float)wpx / 2.0f, (float)py + (float)hpx / 2.0f, accent);
            }
            long inMs = Math.max(1, c.popupAnimInMs);
            long outMs = "cut".equals(c.popupAnimOut) ? 0L : Math.min((long)Math.max(1, c.popupAnimOutMs), dur / 2L);
            float show = 1.0f;
            float leave = 1.0f;
            if (t < inMs) {
                float f = show = "bounce".equals(c.popupAnim) ? Ui.easeOutBack((float)t / (float)inMs) * 1.0f : Ui.easeOutBack((float)t / (float)inMs);
            }
            if (outMs > 0L && t > dur - outMs) {
                leave = Mth.clamp((float)((float)(dur - t) / (float)outMs), (float)0.0f, (float)1.0f);
            }
            float s = 1.0f;
            float dx = 0.0f;
            float dy = 0.0f;
            float rot = 0.0f;
            float alpha = Mth.clamp((float)show, (float)0.0f, (float)1.0f);
            switch (c.popupAnim == null ? "pop" : c.popupAnim) {
                case "slide": {
                    dy = -(1.0f - show) * (float)(py + hpx + 12);
                    alpha = Mth.clamp((float)(show * 1.6f), (float)0.0f, (float)1.0f);
                    break;
                }
                case "side": {
                    dx = -(1.0f - show) * (float)(px + wpx + 12);
                    alpha = Mth.clamp((float)(show * 1.6f), (float)0.0f, (float)1.0f);
                    break;
                }
                case "right": {
                    dx = (1.0f - show) * (float)(gw - px + 12);
                    alpha = Mth.clamp((float)(show * 1.6f), (float)0.0f, (float)1.0f);
                    break;
                }
                case "rise": {
                    dy = (1.0f - show) * (float)(gh - py + 12);
                    alpha = Mth.clamp((float)(show * 1.6f), (float)0.0f, (float)1.0f);
                    break;
                }
                case "zoom": {
                    s = 1.0f + 0.7f * (1.0f - show);
                    break;
                }
                case "spin": {
                    s = 0.4f + 0.6f * show;
                    rot = (1.0f - show) * 6.28f;
                    break;
                }
                case "drop": {
                    dy = -(1.0f - show) * 80.0f;
                    alpha = Mth.clamp((float)(show * 2.0f), (float)0.0f, (float)1.0f);
                    break;
                }
                case "bounce": {
                    s = 0.3f + 0.7f * show;
                    break;
                }
                case "fade": {
                    break;
                }
                default: {
                    s = 0.55f + 0.45f * show;
                }
            }
            if (leave < 1.0f) {
                float e = 1.0f - leave;
                switch (c.popupAnimOut == null ? "fade" : c.popupAnimOut) {
                    case "shrink": {
                        s *= 0.4f + 0.6f * leave;
                        alpha *= leave;
                        break;
                    }
                    case "up": {
                        dy -= e * 40.0f;
                        alpha *= leave;
                        break;
                    }
                    case "zoomout": {
                        s *= 1.0f + e * 0.5f;
                        alpha *= leave;
                        break;
                    }
                    case "explode": {
                        s *= 1.0f + e * 1.0f;
                        alpha *= leave * leave;
                        break;
                    }
                    default: {
                        alpha *= leave;
                    }
                }
            }
            switch (c.popupIdle == null ? "none" : c.popupIdle) {
                case "float": {
                    dy += (float)Math.sin((double)t / 350.0) * 2.5f;
                    break;
                }
                case "shake": {
                    dx += (float)Math.sin((double)t / 35.0) * 1.2f;
                    break;
                }
                case "pulse": {
                    s *= 1.0f + 0.035f * (float)Math.sin((double)t / 180.0);
                    break;
                }
                case "wiggle": {
                    rot += (float)Math.sin((double)t / 200.0) * 0.05f;
                    break;
                }
            }
            float[] sh = PopupFx.shake(now);
            float remain = 1.0f - (float)t / (float)dur;
            g.pose().pushMatrix();
            g.pose().translate((float)px + (float)wpx / 2.0f + (dx += sh[0]), (float)py + (float)hpx / 2.0f + (dy += sh[1]));
            if (rot != 0.0f) {
                g.pose().rotate(rot);
            }
            g.pose().scale(sc * s, sc * s);
            g.pose().translate((float)(-sz[0]) / 2.0f, (float)(-sz[1]) / 2.0f);
            PaymentPopup.drawPanel(g, mc.font, current, compact, t, now, Mth.clamp((float)alpha, (float)0.0f, (float)1.0f), remain);
            g.pose().popMatrix();
        }
        PopupFx.renderFront(g, mc.font, gw, gh, now);
    }

    static int[] previewRect(Minecraft mc, int guiW, int guiH) {
        DonutPayConfig c = DonutPayConfig.get();
        int[] sz = PaymentPopup.size(mc.font, SAMPLE, false);
        float sc = c.popupScale * PaymentPopup.tierScale(SAMPLE.amount());
        int wpx = (int)((float)sz[0] * sc);
        int hpx = (int)((float)sz[1] * sc);
        int[] pos = PaymentPopup.anchor(guiW, guiH, wpx, hpx);
        return new int[]{pos[0], pos[1], wpx, hpx};
    }
int left;
DonutPayConfig c = DonutPayConfig.get();
String amt = PaymentPopup.amountText(a.amount());
String name = PaymentPopup.nameLine(a);
int fs = Mth.clamp((int)c.popupFaceSize, (int)12, (int)40);
int n = c.popupShowFace ? (compact ? 19 : fs + 9) : (left = 6);
    static void drawPreview(GuiGraphicsExtractor g, Minecraft mc) {
        int[] r = PaymentPopup.previewRect(mc, g.guiWidth(), g.guiHeight());
        float s = DonutPayConfig.get().popupScale * PaymentPopup.tierScale(SAMPLE.amount());
        long now = System.currentTimeMillis();
        long t = now % 2400L;
        g.pose().pushMatrix();
        g.pose().translate((float)r[0], (float)r[1]);
        g.pose().scale(s, s);
        PaymentPopup.drawPanel(g, mc.font, SAMPLE, false, t, now, 1.0f, 1.0f - (float)t / 2400.0f);
        g.pose().popMatrix();
    }

    static void moveTo(int px, int py, int guiW, int guiH, int wpx, int hpx) {
        DonutPayConfig c = DonutPayConfig.get();
        c.popupPreset = "custom";
        c.popupX = Mth.clamp((double)((double)px / (double)Math.max(1, guiW - wpx)), (double)0.0, (double)1.0);
        c.popupY = Mth.clamp((double)((double)py / (double)Math.max(1, guiH - hpx)), (double)0.0, (double)1.0);
    }

    private static String shortName(String name) {
        return name.length() > 18 ? name.substring(0, 17) + "." : name;
    }

    private static String amountText(long amount) {
        return (DonutPayConfig.get().popupShowPlus ? "+" : "") + "$" + Money.format(amount);
    }

    private static String nameLine(Alert a) {
        DonutPayConfig c = DonutPayConfig.get();
        String n = PaymentPopup.shortName(a.name());
        if (c.popupMessageOn && c.popupMessageText != null && !c.popupMessageText.isBlank()) {
            n = (String)n + " " + c.popupMessageText;
        }
        return n;
    }

    private static boolean banner() {
        return "banner".equals(DonutPayConfig.get().popupStyle);
    }

    static int[] size(Font font, Alert a, boolean compact) {
        int left;
        DonutPayConfig c = DonutPayConfig.get();
        String amt = PaymentPopup.amountText(a.amount());
        String name = PaymentPopup.nameLine(a);
        int fs = Mth.clamp((int)c.popupFaceSize, (int)12, (int)40);
        int n = c.popupShowFace ? (compact ? 19 : fs + 9) : (left = 6);
        if (compact) {
            int w = left + Gfx.width(font, PaymentPopup.shortName(a.name()), 1.0f) + 10 + Gfx.width(font, amt, 1.0f) + 5;
            return new int[]{Mth.clamp((int)w, (int)90, (int)200), 16};
        }
        float ns = 0.9f * c.popupNameScale;
        float as = 1.2f * c.popupAmountScale;
        int titleH = c.popupTitleOn ? 10 : 0;
        int textW = Math.max(Gfx.width(font, name, ns), Gfx.width(font, amt, as * 1.07f));
        if (c.popupTitleOn) {
            textW = Math.max(textW, Gfx.width(font, c.popupTitleText, 0.7f) - 0);
        }
        int w = Math.max(PaymentPopup.banner() ? 150 : 96, left + textW + 10);
        int nameY = 5 + titleH;
        int amtY = nameY + Math.round(9.0f * ns) + 1;
        int h = Math.max((c.popupShowFace ? fs + 8 : 0) + titleH, amtY + Math.round(9.0f * as * 1.07f) + 5);
        return new int[]{w, Math.max(30, h)};
    }

    private static void txt(GuiGraphicsExtractor g, Font font, String s, int x, int y, float sc, int rgb, float alpha) {
        DonutPayConfig c = DonutPayConfig.get();
        if (c.popupBold) {
            Gfx.text(g, font, s, x + 1, y, sc, rgb, alpha, false);
        }
        Gfx.text(g, font, s, x, y, sc, rgb, alpha, c.popupTextShadow);
    }

    static void drawPanel(GuiGraphicsExtractor g, Font font, Alert a, boolean compact, long t, long now, float alpha, float remain) {
        int r;
        int sx;
        int l;
        DonutPayConfig c = DonutPayConfig.get();
        int[] sz = PaymentPopup.size(font, a, compact);
        int w = sz[0];
        int h = sz[1];
        int bg = DonutPayConfig.rgb(c.popupBgColor);
        int bg2 = DonutPayConfig.rgb(c.popupBgColor2);
        boolean tier3 = c.popupTiers && PopupFx.tier(a.amount()) >= 3;
        int border = c.popupRainbow || tier3 ? Gfx.rainbow(now, 0.0f) : DonutPayConfig.rgb(c.popupBorderColor);
        int bw = Mth.clamp((int)c.popupBorderWidth, (int)1, (int)3);
        String style = c.popupStyle == null ? "classic" : c.popupStyle;
        float bgOp = (float)c.popupBgOpacity / 100.0f;
        if (c.popupGlow && c.popupGlowStrength > 0 && !style.equals("minimal")) {
            int layers;
            float gs = (float)c.popupGlowStrength / 100.0f * (style.equals("neon") ? 1.8f : 1.0f);
            float pulse = 0.8f + 0.2f * (float)Math.sin((double)t / 130.0);
            for (int i = layers = style.equals("neon") ? 6 : 3; i >= 1; --i) {
                Gfx.rounded(g, -i, -i, w + 2 * i, h + 2 * i, Gfx.argb(alpha * 0.07f * (float)(layers + 1 - i) * gs * pulse * 3.0f / (float)layers, border));
            }
        }
        switch (style) {
            case "neon": {
                Gfx.rounded(g, 0, 0, w, h, Gfx.argb(alpha, border));
                Gfx.rounded(g, bw, bw, w - 2 * bw, h - 2 * bw, Gfx.argb(alpha * Math.max(bgOp, 0.85f), Gfx.shade(bg, -70)));
                break;
            }
            case "glass": {
                Gfx.rounded(g, 0, 0, w, h, Gfx.argb(alpha * 0.35f, 0xFFFFFF));
                Gfx.rounded(g, 1, 1, w - 2, h - 2, Gfx.argb(alpha * bgOp * 0.55f, Gfx.shade(bg, 25)));
                g.fill(2, 1, w - 2, 2, Gfx.argb(alpha * 0.45f, 0xFFFFFF));
                break;
            }
            case "minimal": {
                g.fill(0, h - 1, w, h, Gfx.argb(alpha * 0.8f, border));
                g.fill(0, 0, w, h - 1, Gfx.argb(alpha * bgOp * 0.25f, bg));
                break;
            }
            case "banner": {
                Gfx.rounded(g, 0, 0, w, h, Gfx.argb(alpha, border));
                int top = c.popupBgGradient ? bg2 : bg;
                Gfx.vgradient(g, bw, bw, w - 2 * bw, h - 2 * bw, Gfx.argb(alpha * bgOp, top), Gfx.argb(alpha * bgOp, bg));
                g.fill(bw, bw, bw + 4, h - bw, Gfx.argb(alpha, border));
                break;
            }
            default: {
                Gfx.rounded(g, 0, 0, w, h, Gfx.argb(alpha, border));
                if (c.popupBgGradient) {
                    Gfx.vgradient(g, bw, bw, w - 2 * bw, h - 2 * bw, Gfx.argb(alpha * bgOp, bg2), Gfx.argb(alpha * bgOp, bg));
                    break;
                }
                Gfx.rounded(g, bw, bw, w - 2 * bw, h - 2 * bw, Gfx.argb(alpha * bgOp, bg));
            }
        }
        if (c.popupShine && !compact && !style.equals("minimal") && (l = Math.max(sx = (int)((float)(t % 900L) / 900.0f * (float)(w + 20)) - 10, bw)) < (r = Math.min(sx + 8, w - bw))) {
            g.fill(l, bw, r, h - bw, Gfx.argb(alpha * 0.12f, 0xFFFFFF));
        }
        int textX = 6;
        if (c.popupShowFace) {
            int fs = compact ? 12 : Mth.clamp((int)c.popupFaceSize, (int)12, (int)40);
            int fx = compact ? 3 : 4;
            int fy = (h - fs) / 2;
            if (c.popupFaceBounce && !compact) {
                fy += (int)Math.round(Math.sin((double)t / 150.0) * 1.5);
            }
            if (c.popupFaceBorder) {
                g.fill(fx - 1, fy - 1, fx + fs + 1, fy + fs + 1, Gfx.argb(alpha, border));
            }
            Face.draw(g, a.name(), fx, fy, fs);
            if (alpha < 1.0f) {
                g.fill(fx - 1, fy - 1, fx + fs + 1, fy + fs + 1, Gfx.argb(1.0f - alpha, bg));
            }
            textX = fx + fs + 5;
        }
        int nameRgb = DonutPayConfig.rgb(c.popupNameColor);
        int amtRgb = c.popupAmountRainbow ? Gfx.rainbow(now, 0.2f) : DonutPayConfig.rgb(c.popupAmountColor);
        float cu = c.popupCountUp ? Ui.easeOut((float)t / 600.0f) : 1.0f;
        String amt = PaymentPopup.amountText(Math.round((double)a.amount() * (double)cu));
        if (compact) {
            String name = PaymentPopup.shortName(a.name());
            PaymentPopup.txt(g, font, name, textX, 4, 1.0f, nameRgb, alpha);
            PaymentPopup.txt(g, font, amt, w - Gfx.width(font, amt, 1.0f) - 5, 4, 1.0f, amtRgb, alpha);
        } else {
            int titleH;
            float ns = 0.9f * c.popupNameScale;
            float as = 1.2f * c.popupAmountScale;
            if (c.popupAmountPulse) {
                as *= 1.0f + 0.06f * (float)Math.sin((double)t / 110.0);
            }
            int n = titleH = c.popupTitleOn ? 10 : 0;
            if (c.popupTitleOn) {
                int tw = Gfx.width(font, c.popupTitleText, 0.7f);
                PaymentPopup.txt(g, font, c.popupTitleText, (w - tw) / 2, 4, 0.7f, DonutPayConfig.rgb(c.popupTitleColor), alpha);
            }
            int nameY = 5 + titleH;
            int amtY = nameY + Math.round(9.0f * ns) + 1;
            PaymentPopup.txt(g, font, PaymentPopup.nameLine(a), textX, nameY, ns, nameRgb, alpha);
            PaymentPopup.txt(g, font, amt, textX, amtY, as, amtRgb, alpha);
            if (c.popupRecordTag && a.record()) {
                String rt = c.popupRecordText == null ? "NEW RECORD!" : c.popupRecordText;
                int rw = Gfx.width(font, rt, 0.7f) + 6;
                int rx = w - rw - 3;
                int ry = -4;
                int rc = DonutPayConfig.rgb(c.popupRecordColor);
                float blink = 0.75f + 0.25f * (float)Math.sin((double)t / 120.0);
                Gfx.rounded(g, rx, ry, rw, 9, Gfx.argb(alpha * blink, rc));
                Gfx.text(g, font, rt, rx + 3, ry + 1, 0.7f, 0xFFFFFF, alpha, true);
            }
        }
        if (c.popupTimerBar && !style.equals("minimal")) {
            int bx = bw + 1;
            int by = h - bw - 2;
            int full = w - 2 * bw - 2;
            g.fill(bx, by, bx + (int)((float)full * Mth.clamp((float)remain, (float)0.0f, (float)1.0f)), by + 1, Gfx.argb(alpha * 0.9f, DonutPayConfig.rgb(c.popupBarColor)));
        }
        if (c.popupSparkles && !compact) {
            int[] cols = new int[]{16766720, 8191802, 16753920, 0xFFFFFF};
            int n = Mth.clamp((int)c.popupSparkleCount, (int)1, (int)24);
            if (tier3) {
                n = Math.min(40, n * 2);
            }
            for (int i = 0; i < n; ++i) {
                float life = ((float)t * 0.0016f + (float)i * 0.37f) % 1.0f;
                double ang = (double)i * 2.4;
                int px = (int)((double)((float)w / 2.0f) + Math.cos(ang) * (double)((float)w / 2.0f + life * 14.0f));
                int py = (int)((double)((float)h / 2.0f) + Math.sin(ang) * (double)((float)h / 2.0f + life * 10.0f));
                g.fill(px, py, px + 2, py + 2, Gfx.argb(alpha * (1.0f - life), cols[i % cols.length]));
            }
        }
    }

    static {
        SAMPLE = new Alert("ExamplePlayer", 5000000000L, true);
    }

    record Alert(String name, long amount, boolean record) {
    }
}
int fs = Mth.clamp((int)c.popupFaceSize, 12, 40);
int left = c.popupShowFace ? (compact ? 19 : fs + 9) : 6;
