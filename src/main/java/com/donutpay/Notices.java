/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.DeltaTracker
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.util.Mth
 */
package com.donutpay;

import com.donutpay.Gfx;
import com.donutpay.Ui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;

final class Notices {
    private static final List<Note> NOTES = new ArrayList<Note>();
    private static final long LIFE = 4200L;

    private Notices() {
    }

    static void push(String text) {
        Notices.push(text, 0xFFFFFF);
    }

    static void push(String text, int rgb) {
        NOTES.add(new Note(text, rgb, System.currentTimeMillis()));
        while (NOTES.size() > 5) {
            NOTES.remove(0);
        }
    }

    static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        if (NOTES.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        long now = System.currentTimeMillis();
        NOTES.removeIf(n -> now - n.ms() > 4200L);
        int y = g.guiHeight() / 2 - 40;
        for (Note n2 : NOTES) {
            long age = now - n2.ms();
            float a = Mth.clamp((float)Math.min((float)age / 200.0f, (float)(4200L - age) / 400.0f), (float)0.0f, (float)1.0f);
            int w = mc.font.width(n2.text()) + 12;
            int x = 4 - (int)((1.0f - Ui.easeOut((float)age / 250.0f)) * (float)(w + 6));
            Gfx.rounded(g, x, y, w, 15, Gfx.argb(0.7f * a, 723732));
            g.fill(x, y + 2, x + 2, y + 13, Gfx.argb(a, n2.rgb()));
            Gfx.text(g, mc.font, n2.text(), x + 7, y + 4, 1.0f, n2.rgb(), a, true);
            y += 17;
        }
    }

    private record Note(String text, int rgb, long ms) {
    }
}

