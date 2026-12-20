/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 */
package com.donutpay;

import com.donutpay.DonutPayConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

final class ChatFormat {
    private ChatFormat() {
    }

    private static MutableComponent colored(String text, int rgb, boolean bold) {
        return Component.literal((String)text).withStyle(s -> s.withColor(rgb).withBold(Boolean.valueOf(bold)));
    }

    static Component received(String name, String amountText) {
        DonutPayConfig c = DonutPayConfig.get();
        return Component.literal((String)"").append((Component)ChatFormat.colored(name, DonutPayConfig.rgb(c.nameColor), c.nameBold)).append((Component)Component.literal((String)" paid you ")).append((Component)ChatFormat.colored(amountText, DonutPayConfig.rgb(c.receivedColor), c.amountBold));
    }

    static Component sent(String name, String amountText, String rest) {
        DonutPayConfig c = DonutPayConfig.get();
        MutableComponent line = Component.literal((String)"You paid ").append((Component)ChatFormat.colored(name, DonutPayConfig.rgb(c.nameColor), c.nameBold)).append((Component)Component.literal((String)" ")).append((Component)ChatFormat.colored(amountText, DonutPayConfig.rgb(c.sentColor), c.amountBold));
        if (rest != null && !rest.isBlank()) {
            line.append((Component)Component.literal((String)" "));
            if (c.colorTax) {
                line.append((Component)ChatFormat.colored(rest.strip(), DonutPayConfig.rgb(c.taxColor), false));
            } else {
                line.append((Component)Component.literal((String)rest.strip()));
            }
        }
        return line;
    }

    static String cleanAmount(String amountText) {
        return "$" + amountText.replace("$", "").strip();
    }
}

