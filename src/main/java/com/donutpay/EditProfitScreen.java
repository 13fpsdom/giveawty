/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 */
package com.donutpay;

import com.donutpay.AmountInput;
import com.donutpay.ConfirmActionScreen;
import com.donutpay.DonutPayConfig;
import com.donutpay.Gfx;
import com.donutpay.Money;
import com.donutpay.Notices;
import com.donutpay.ProfitTracker;
import com.donutpay.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class EditProfitScreen
extends Screen {
    private static final int W = 270;
    private static final int H = 150;
    private final Screen parent;
    private final Ui.Anim anim = new Ui.Anim();
    private long value;
    private boolean negative;
    private int px;
    private int py;

    public EditProfitScreen(Screen parent) {
        super((Component)Component.literal((String)"Edit profit"));
        this.parent = parent;
        long cur = ProfitTracker.getProfit();
        this.negative = cur < 0L;
        this.value = Math.abs(cur);
    }

    private long signed() {
        return this.negative ? -this.value : this.value;
    }

    protected void init() {
        this.px = (this.width - 270) / 2;
        this.py = (this.height - 150) / 2;
        int accent = DonutPayConfig.rgb(DonutPayConfig.get().uiAccent);
        this.addRenderableWidget(new Ui.Begin(this.width, this.height, this.anim, this.width / 2, this.height / 2, () -> (double)DonutPayConfig.get().uiDim / 100.0));
        this.addRenderableWidget(new Ui.Panel(0, 0, this.width, this.height, this::paint));
        this.addRenderableWidget(new Ui.Btn(this.px + 14, this.py + 40, 70, 20, () -> this.negative ? "Loss (-)" : "Profit (+)", () -> this.negative ? 0xFF4040 : 8191802, () -> {
            this.negative = !this.negative;
        }).delayed(60));
        AmountInput.add(w -> this.addRenderableWidget(w), this.px + 90, this.py + 40, 166, 40, "Amount", () -> this.value, v -> {
            this.value = v;
        }, 80);
        this.addRenderableWidget(new Ui.Btn(this.px + 14, this.py + 150 - 32, 112, 22, () -> "Cancel", () -> DonutPayConfig.rgb(DonutPayConfig.get().confirmCancelColor), this::onClose).delayed(100));
        this.addRenderableWidget(new Ui.Btn(this.px + 270 - 126, this.py + 150 - 32, 112, 22, () -> "Continue...", () -> accent, this::next).delayed(140));
        this.addRenderableWidget(new Ui.End());
    }

    private void next() {
        if (this.anim.closing()) {
            return;
        }
        long newVal = this.signed();
        long old = ProfitTracker.getProfit();
        ConfirmActionScreen confirm = new ConfirmActionScreen(this.parent, "Change profit", "Profit of the day: " + Money.signed(old) + "  ->", Money.signed(newVal), "Change", 16761856, 1.0, () -> {
            ProfitTracker.set(newVal);
            Notices.push("Profit set to " + Money.signed(newVal), 16761856);
        });
        this.minecraft.setScreenAndShow((Screen)confirm);
    }

    private void paint(GuiGraphicsExtractor g, int mx, int my) {
        DonutPayConfig c = DonutPayConfig.get();
        float a = Ui.globalAlpha;
        int accent = DonutPayConfig.rgb(c.uiAccent);
        Gfx.rounded(g, this.px - 1, this.py - 1, 272, 152, Gfx.argb(a * 0.8f, accent));
        Gfx.vgradient(g, this.px, this.py, 270, 150, Gfx.argb(0.97f * a, DonutPayConfig.rgb(c.uiBgTop)), Gfx.argb(0.97f * a, DonutPayConfig.rgb(c.uiBgBottom)));
        Gfx.text(g, this.font, "EDIT PROFIT OF THE DAY", this.px + 14, this.py + 9, 1.2f, accent, a, true);
        g.fill(this.px + 14, this.py + 25, this.px + 270 - 14, this.py + 26, Gfx.argb(0.5f * a, accent));
        Gfx.text(g, this.font, "Now: " + Money.signed(ProfitTracker.getProfit()), this.px + 14, this.py + 72, 1.0f, 0xAAAAAA, a, true);
        long nv = this.signed();
        Gfx.text(g, this.font, "New: " + Money.signed(nv), this.px + 14, this.py + 86, 1.4f, nv > 0L ? 8191802 : (nv < 0L ? 0xFF4040 : 0xFFFFFF), a, true);
        Gfx.text(g, this.font, "You will be asked to confirm.", this.px + 14, this.py + 106, 0.8f, 0x888888, a, true);
    }

    public void onClose() {
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }
}

