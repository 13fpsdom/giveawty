/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.client.input.MouseButtonEvent
 *  net.minecraft.network.chat.Component
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Gfx;
import com.donutpay.PaymentPopup;
import com.donutpay.ProfitHud;
import com.donutpay.StreakHud;
import com.donutpay.TaxHud;
import com.donutpay.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen
extends Screen {
    private final Screen parent;
    private Drag drag = Drag.NONE;
    private double grabX;
    private double grabY;

    public HudEditorScreen(Screen parent) {
        super((Component)Component.literal((String)"Move HUDs"));
        this.parent = parent;
    }

    private static int accent() {
        return DonutPayConfig.rgb(DonutPayConfig.get().uiAccent);
    }

    protected void init() {
        int cx = this.width / 2;
        this.addRenderableWidget(new Ui.Btn(cx - 106, this.height - 28, 102, 20, () -> "Reset positions", HudEditorScreen::accent, () -> {
            DonutPayConfig c = DonutPayConfig.get();
            c.profitAutoPos = true;
            c.streakAutoPos = true;
            c.taxHudAutoPos = true;
            c.popupX = 0.5;
            c.popupY = 0.03;
            DonutPayConfig.save();
        }));
        this.addRenderableWidget(new Ui.Btn(cx + 4, this.height - 28, 102, 20, () -> "Done", () -> 3066993, this::onClose));
    }

    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        Minecraft mc = Minecraft.getInstance();
        int[] pr = ProfitHud.rect(mc, this.width, this.height);
        ProfitHud.drawAt(g, this.font, pr);
        Gfx.outline(g, pr[0] - 2, pr[1] - 2, pr[2] + 4, pr[3] + 4, this.drag == Drag.PROFIT ? -1 : -1711276033);
        g.text(this.font, "Profit of the day", pr[0], pr[1] - 12, -1, true);
        if (StreakHud.separate()) {
            int[] sr = StreakHud.rect(mc, this.width, this.height);
            StreakHud.drawAt(g, this.font, sr);
            Gfx.outline(g, sr[0] - 2, sr[1] - 2, sr[2] + 4, sr[3] + 4, this.drag == Drag.STREAK ? -1 : -1711276033);
            g.text(this.font, "Win streak", sr[0], sr[1] + sr[3] + 5, -1, true);
        }
        if (TaxHud.visible()) {
            int[] tr = TaxHud.rect(mc, this.width, this.height);
            TaxHud.drawAt(g, this.font, tr);
            Gfx.outline(g, tr[0] - 2, tr[1] - 2, tr[2] + 4, tr[3] + 4, this.drag == Drag.TAX ? -1 : -1711276033);
            g.text(this.font, "Tax lost", tr[0], tr[1] + tr[3] + 5, -1, true);
        }
        int[] ar = PaymentPopup.previewRect(mc, this.width, this.height);
        PaymentPopup.drawPreview(g, mc);
        Gfx.outline(g, ar[0] - 2, ar[1] - 2, ar[2] + 4, ar[3] + 4, this.drag == Drag.POPUP ? -1 : -1711276033);
        g.text(this.font, "Popup alert", ar[0], ar[1] + ar[3] + 5, -1, true);
        String help = "Drag the boxes with your mouse. Press Done when you're happy.";
        g.text(this.font, help, (this.width - this.font.width(help)) / 2, this.height - 44, -5592406, true);
    }

    private static boolean hit(int[] r, double x, double y) {
        return x >= (double)(r[0] - 2) && x <= (double)(r[0] + r[2] + 2) && y >= (double)(r[1] - 2) && y <= (double)(r[1] + r[3] + 2);
    }

    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (event.button() == 1) {
            int[] sr;
            int[] tr;
            Minecraft mc = Minecraft.getInstance();
            int[] ar = PaymentPopup.previewRect(mc, this.width, this.height);
            int[] pr = ProfitHud.rect(mc, this.width, this.height);
            if (TaxHud.visible() && HudEditorScreen.hit(tr = TaxHud.rect(mc, this.width, this.height), event.x(), event.y())) {
                this.drag = Drag.TAX;
                this.grabX = event.x() - (double)tr[0];
                this.grabY = event.y() - (double)tr[1];
                return true;
            }
            if (HudEditorScreen.hit(ar, event.x(), event.y())) {
                this.drag = Drag.POPUP;
                this.grabX = event.x() - (double)ar[0];
                this.grabY = event.y() - (double)ar[1];
                return true;
            }
            if (StreakHud.separate() && HudEditorScreen.hit(sr = StreakHud.rect(mc, this.width, this.height), event.x(), event.y())) {
                this.drag = Drag.STREAK;
                this.grabX = event.x() - (double)sr[0];
                this.grabY = event.y() - (double)sr[1];
                return true;
            }
            if (HudEditorScreen.hit(pr, event.x(), event.y())) {
                this.drag = Drag.PROFIT;
                this.grabX = event.x() - (double)pr[0];
                this.grabY = event.y() - (double)pr[1];
                return true;
            }
        }
        return false;
    }

    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (this.drag != Drag.NONE) {
            Minecraft mc = Minecraft.getInstance();
            int px = (int)(event.x() - this.grabX);
            int py = (int)(event.y() - this.grabY);
            if (this.drag == Drag.POPUP) {
                int[] r = PaymentPopup.previewRect(mc, this.width, this.height);
                PaymentPopup.moveTo(px, py, this.width, this.height, r[2], r[3]);
            } else if (this.drag == Drag.TAX) {
                int[] r = TaxHud.rect(mc, this.width, this.height);
                TaxHud.moveTo(px, py, this.width, this.height, r[2], r[3]);
            } else if (this.drag == Drag.STREAK) {
                int[] r = StreakHud.rect(mc, this.width, this.height);
                StreakHud.moveTo(px, py, this.width, this.height, r[2], r[3]);
            } else {
                int[] r = ProfitHud.rect(mc, this.width, this.height);
                ProfitHud.moveTo(px, py, this.width, this.height, r[2], r[3]);
            }
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    public boolean mouseReleased(MouseButtonEvent event) {
        if (this.drag != Drag.NONE) {
            this.drag = Drag.NONE;
            DonutPayConfig.save();
            return true;
        }
        return super.mouseReleased(event);
    }

    public void onClose() {
        DonutPayConfig.save();
        this.minecraft.setScreenAndShow(this.parent);
    }

    private static enum Drag {
        NONE,
        PROFIT,
        POPUP,
        STREAK,
        TAX;

    }
}

