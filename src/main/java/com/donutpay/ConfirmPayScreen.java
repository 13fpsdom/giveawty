/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.Font
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Face;
import com.donutpay.Gfx;
import com.donutpay.Money;
import com.donutpay.PayConfirm;
import com.donutpay.Sounds;
import com.donutpay.Ui;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ConfirmPayScreen
extends Screen {
    private static final int W = 264;
    private static final int H = 150;
    private final Screen parent;
    private final String target;
    private final long amount;
    private final String command;
    private final Ui.Anim anim = new Ui.Anim();
    private final long openedMs = System.currentTimeMillis();
    private boolean soundPlayed = false;
    private int px;
    private int py;

    public ConfirmPayScreen(Screen parent, String target, long amount, String command) {
        super((Component)Component.literal((String)"Confirm payment"));
        this.parent = parent;
        this.target = target;
        this.amount = amount;
        this.command = command;
    }

    private double remainingSec() {
        double need = DonutPayConfig.get().confirmDelaySec;
        return Math.max(0.0, need - (double)(System.currentTimeMillis() - this.openedMs) / 1000.0);
    }

    protected void init() {
        DonutPayConfig c = DonutPayConfig.get();
        this.px = (this.width - 264) / 2;
        this.py = (this.height - 150) / 2;
        Face.prefetch(this.target);
        if (!this.soundPlayed && c.confirmSoundEnabled) {
            this.soundPlayed = true;
            Sounds.playConfirm();
        }
        this.addRenderableWidget(new Ui.Begin(this.width, this.height, this.anim, this.width / 2, this.height / 2, () -> (double)DonutPayConfig.get().confirmDim / 100.0));
        this.addRenderableWidget(new Ui.Panel(0, 0, this.width, this.height, this::paint));
        this.addRenderableWidget(new Ui.Btn(this.px + 14, this.py + 150 - 34, 112, 22, () -> "Cancel", () -> DonutPayConfig.rgb(DonutPayConfig.get().confirmCancelColor), this::onClose).delayed(120));
        this.addRenderableWidget(new Ui.Btn(this.px + 264 - 126, this.py + 150 - 34, 112, 22, () -> this.remainingSec() > 0.0 ? "Confirm (" + (int)Math.ceil(this.remainingSec()) + "s)" : "Confirm", () -> DonutPayConfig.rgb(DonutPayConfig.get().confirmOkColor), this::confirm).enabledWhen(() -> this.remainingSec() <= 0.0).delayed(160));
        this.addRenderableWidget(new Ui.End());
    }

    private void confirm() {
        if (this.anim.closing()) {
            return;
        }
        if (this.command != null) {
            PayConfirm.send(this.command);
        }
        this.onClose();
    }

    private void paint(GuiGraphicsExtractor g, int mx, int my) {
        DonutPayConfig c = DonutPayConfig.get();
        Font f = this.font;
        long now = System.currentTimeMillis();
        float alpha = Ui.globalAlpha;
        int accent = c.confirmRainbow ? Gfx.rainbow(now, 0.0f) : DonutPayConfig.rgb(c.confirmAccent);
        int bg = DonutPayConfig.rgb(c.confirmBg);
        for (int i = 6; i >= 1; --i) {
            Gfx.rounded(g, this.px - i, this.py - i, 264 + 2 * i, 150 + 2 * i, Gfx.argb(alpha * 0.045f * (float)(7 - i), accent));
        }
        Gfx.rounded(g, this.px - 1, this.py - 1, 266, 152, Gfx.argb(alpha, accent));
        Gfx.vgradient(g, this.px, this.py, 264, 150, Gfx.argb(0.97f * alpha, Gfx.lerp(bg, 0xFFFFFF, 0.06f) & 0xFFFFFF), Gfx.argb(0.97f * alpha, bg));
        int sx = this.px + (int)((float)(now % 2200L) / 2200.0f * 304.0f) - 20;
        int l = Math.max(sx, this.px);
        int r = Math.min(sx + 14, this.px + 264);
        if (l < r) {
            g.fill(l, this.py, r, this.py + 150, Gfx.argb(0.05f * alpha, 0xFFFFFF));
        }
        String head = "CONFIRM PAYMENT";
        Gfx.text(g, f, head, this.px + (264 - Gfx.width(f, head, 1.2f)) / 2, this.py + 9, 1.2f, accent, alpha, true);
        int lineW = (int)(236.0f * Ui.easeOut((float)(now - this.openedMs) / 350.0f));
        g.fill(this.px + 132 - lineW / 2, this.py + 25, this.px + 132 + lineW / 2, this.py + 26, Gfx.argb(alpha * 0.5f, accent));
        int tx = this.px + 16;
        if (c.confirmShowFace) {
            g.fill(this.px + 14, this.py + 36, this.px + 54, this.py + 76, Gfx.argb(alpha, accent));
            Face.draw(g, this.target, this.px + 16, this.py + 38, 36);
            if (alpha < 1.0f) {
                g.fill(this.px + 14, this.py + 36, this.px + 54, this.py + 76, Gfx.argb(1.0f - alpha, bg));
            }
            tx = this.px + 64;
        }
        int maxW = this.px + 264 - 14 - tx;
        long tax = Math.round((double)this.amount * ((double)c.confirmTaxPercent / 100.0));
        Gfx.text(g, f, "You are paying", tx, this.py + 33, 0.8f, 0xAAAAAA, alpha, true);
        Gfx.fitText(g, f, this.target, tx, this.py + 43, 1.4f, maxW, DonutPayConfig.rgb(c.confirmNameColor), alpha);
        float k = Ui.easeOut((float)(now - this.openedMs) / 450.0f);
        Gfx.fitText(g, f, "$" + Money.format(Math.round((double)this.amount * (double)k)), tx, this.py + 58, 1.9f, maxW, DonutPayConfig.rgb(c.confirmAmountColor), alpha);
        int y = this.py + 88;
        if (c.confirmShowTax && tax > 0L) {
            String t = "+ $" + Money.format(tax) + " tax (" + ConfirmPayScreen.trimPercent(c.confirmTaxPercent) + "%)";
            Gfx.text(g, f, t, this.px + 16, y, 0.9f, 0xAAAAAA, alpha, true);
            String total = "Total cost: $" + Money.format(this.amount + tax);
            Gfx.text(g, f, total, this.px + 264 - 16 - Gfx.width(f, total, 1.0f), y, 1.0f, 0xFFFFFF, alpha, true);
        }
    }

    private static String trimPercent(float p) {
        return (double)p == Math.floor(p) ? Integer.toString((int)p) : Float.toString(p);
    }

    public void onClose() {
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }
}

