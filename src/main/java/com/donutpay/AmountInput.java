/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.components.AbstractWidget
 *  net.minecraft.network.chat.Component
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import com.donutpay.Money;
import com.donutpay.Ui;
import java.util.function.Consumer;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

final class AmountInput {
    private static final String[] UNITS = new String[]{"K", "M", "B", "T"};

    private AmountInput() {
    }

    static void add(Consumer<AbstractWidget> adder, int x, int y, int w, int labelW, String label, LongSupplier get, LongConsumer set, int delay) {
        String[] init = Money.splitAmount(get.getAsLong());
        String[] num = new String[]{init[0]};
        String[] unit = new String[]{init[1]};
        int unitW = 30;
        int boxW = w - labelW - unitW - 4;
        adder.accept(new Ui.Label(x, y, labelW, 20, label).delayed(delay));
        Ui.AnimEditBox box = new Ui.AnimEditBox(Minecraft.getInstance().font, x + labelW + 2, y, boxW, 20, (Component)Component.literal((String)label));
        box.delayed(delay);
        box.setMaxLength(12);
        box.setValue(num[0]);
        Runnable apply = () -> {
            try {
                double d;
                double d2 = d = num[0].isEmpty() ? 0.0 : Double.parseDouble(num[0]);
                if (d >= 0.0 && d < 1.0E9) {
                    set.accept(Math.round(d * Money.unitMult(unit[0])));
                    DonutPayConfig.save();
                }
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        };
        box.setResponder(s -> {
            num[0] = s;
            apply.run();
        });
        adder.accept((AbstractWidget)box);
        adder.accept(new Ui.Btn(x + w - unitW, y, unitW, 20, () -> unit[0], () -> DonutPayConfig.rgb(DonutPayConfig.get().uiAccent), () -> {
            int i = 0;
            for (int k = 0; k < UNITS.length; ++k) {
                if (!UNITS[k].equals(unit[0])) continue;
                i = k;
            }
            unit[0] = UNITS[(i + 1) % UNITS.length];
            apply.run();
        }).delayed(delay));
    }
}

