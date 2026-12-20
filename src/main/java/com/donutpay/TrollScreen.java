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

import com.donutpay.DonutPayConfig;
import com.donutpay.Gfx;
import com.donutpay.Ui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TrollScreen
extends Screen {
    private static final int W = 220;
    private static final int H = 120;
    private final Screen parent;
    private final Ui.Anim anim = new Ui.Anim();
    private int px;
    private int py;

    public TrollScreen(Screen parent) {
        super((Component)Component.literal((String)"Secret menu"));
        this.parent = parent;
    }

    protected void init() {
        this.px = (this.width - 220) / 2;
        this.py = (this.height - 120) / 2;
        DonutPayConfig c = DonutPayConfig.get();
        this.addRenderableWidget(new Ui.Begin(this.width, this.height, this.anim, this.width / 2, this.height / 2, () -> 0.6));
        this.addRenderableWidget(new Ui.Panel(0, 0, this.width, this.height, this::paint));
        this.addRenderableWidget(new Ui.Btn(this.px + 14, this.py + 40, 192, 24, () -> "Ehxy Mode: " + (c.trollEhxy ? "ON" : "OFF"), () -> c.trollEhxy ? 8191802 : 11693055, () -> {
            c.trollEhxy = !c.trollEhxy;
            DonutPayConfig.save();
        }).delayed(60));
        this.addRenderableWidget(new Ui.Btn(this.px + 14, this.py + 120 - 30, 192, 20, () -> "Close", () -> 0x9E9E9E, this::onClose).delayed(140));
        this.addRenderableWidget(new Ui.End());
    }

    private void paint(GuiGraphicsExtractor g, int mx, int my) {
        float a = Ui.globalAlpha;
        long now = System.currentTimeMillis();
        int accent = Gfx.rainbow(now, 0.0f);
        Gfx.rounded(g, this.px - 1, this.py - 1, 222, 122, Gfx.argb(a, accent));
        Gfx.vgradient(g, this.px, this.py, 220, 120, Gfx.argb(0.97f * a, 1841208), Gfx.argb(0.97f * a, 657428));
        Gfx.text(g, this.font, "SECRET MENU", this.px + 14, this.py + 10, 1.3f, accent, a, true);
        g.fill(this.px + 14, this.py + 28, this.px + 220 - 14, this.py + 29, Gfx.argb(0.5f * a, accent));
        Gfx.text(g, this.font, "Turns every player into Ehxy (only on your screen).", this.px + 14, this.py + 76, 0.75f, 0xCCCCCC, a, true);
        Gfx.text(g, this.font, "May need a reconnect/relog to refresh skins.", this.px + 14, this.py + 87, 0.75f, 0x999999, a, true);
    }

    public void onClose() {
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }
}

