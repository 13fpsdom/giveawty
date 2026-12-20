/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  net.fabricmc.api.ClientModInitializer
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
 *  net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
 *  net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.KeyMapping$Category
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.resources.Identifier
 */
package com.donutpay;

import com.donutpay.BuyTracker;
import com.donutpay.ChatFormat;
import com.donutpay.DonutPayConfig;
import com.donutpay.Notices;
import com.donutpay.PayConfirm;
import com.donutpay.PaymentParser;
import com.donutpay.PaymentPopup;
import com.donutpay.PopupFx;
import com.donutpay.ProfitHud;
import com.donutpay.ProfitTracker;
import com.donutpay.SellTracker;
import com.donutpay.SettingsScreen;
import com.donutpay.Sounds;
import com.donutpay.StreakHud;
import com.donutpay.TaxHud;
import com.donutpay.TrollScreen;
import com.donutpay.Ui;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class DonutPayClient
implements ClientModInitializer {
    public static final String MOD_ID = "donutpay";
    public static KeyMapping toggleProfitKey;
    public static KeyMapping resetProfitKey;
    public static KeyMapping openSettingsKey;
    public static KeyMapping winKey;
    public static KeyMapping loseKey;
    public static KeyMapping trollKey;
    public static KeyMapping gamesKey;
    public static KeyMapping giveawayKey;
    public static KeyMapping giveawayHudKey;

    public void onInitializeClient() {
        DonutPayConfig.load();
        ProfitTracker.load();
        Giveaway.init();
        if (DonutPayConfig.get().twitchAutoConnect && !DonutPayConfig.get().twitchChannel.isEmpty()) {
            TwitchChat.connect(DonutPayConfig.get().twitchChannel);
        }
        KeyMapping.Category category = KeyMapping.Category.register((Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"main"));
        toggleProfitKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.toggle_profit", InputConstants.Type.KEYBOARD, 13, category));
        resetProfitKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.reset_profit", InputConstants.Type.KEYBOARD, 14, category));
        openSettingsKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.open_settings", InputConstants.Type.KEYBOARD, 18, category));
        winKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.win", InputConstants.Type.KEYBOARD, 46, category));
        loseKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.lose", InputConstants.Type.KEYBOARD, 45, category));
        trollKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.troll", InputConstants.Type.KEYBOARD, 39, category));
        gamesKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.games", InputConstants.Type.KEYBOARD, 74, category));
        giveawayKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.giveaway", InputConstants.Type.KEYBOARD, 75, category));
        giveawayHudKey = KeyMappingHelper.registerKeyMapping((KeyMapping)new KeyMapping("key.donutpay.giveaway_hud", InputConstants.Type.KEYBOARD, 72, category));
        ClientReceiveMessageEvents.ALLOW_GAME.register(DonutPayClient::allowGameMessage);
        ClientReceiveMessageEvents.MODIFY_GAME.register(DonutPayClient::onGameMessage);
        ClientSendMessageEvents.ALLOW_COMMAND.register(PayConfirm::onCommand);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleProfitKey.consumeClick()) {
                ProfitTracker.toggle();
            }
            while (resetProfitKey.consumeClick()) {
                ProfitTracker.reset();
            }
            while (openSettingsKey.consumeClick()) {
                client.setScreenAndShow((Screen)new SettingsScreen(null));
            }
            while (winKey.consumeClick()) {
                ProfitTracker.win();
            }
            while (loseKey.consumeClick()) {
                ProfitTracker.lose();
            }
            while (trollKey.consumeClick()) {
                client.setScreenAndShow((Screen)new TrollScreen(null));
            }
            while (gamesKey.consumeClick()) {
                client.setScreenAndShow((Screen)new GamePickerScreen(null));
            }
            while (giveawayKey.consumeClick()) {
                client.setScreenAndShow((Screen)new GiveawayScreen(null));
            }
            while (giveawayHudKey.consumeClick()) {
                DonutPayConfig gc = DonutPayConfig.get();
                boolean on = !(gc.giveawayHud || gc.giveawayChatHud);
                gc.giveawayHud = on;
                gc.giveawayChatHud = on;
                DonutPayConfig.save();
                Notices.push("Giveaway HUD " + (on ? "ON" : "OFF"));
            }
            Giveaway.tick();
            Sounds.tick();
            PopupFx.tick(client);
            SellTracker.tick();
            PayConfirm.tick(client);
            Ui.runLater();
        });
        HudElementRegistry.attachElementBefore((Identifier)VanillaHudElements.CHAT, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"payment_popup"), PaymentPopup::render);
        HudElementRegistry.attachElementBefore((Identifier)VanillaHudElements.CHAT, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"profit_hud"), ProfitHud::render);
        HudElementRegistry.attachElementBefore((Identifier)VanillaHudElements.CHAT, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"streak_hud"), StreakHud::render);
        HudElementRegistry.attachElementBefore((Identifier)VanillaHudElements.CHAT, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"tax_hud"), TaxHud::render);
        HudElementRegistry.attachElementBefore((Identifier)VanillaHudElements.CHAT, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"giveaway_hud"), GiveawayHud::render);
        HudElementRegistry.attachElementBefore((Identifier)VanillaHudElements.CHAT, (Identifier)Identifier.fromNamespaceAndPath((String)MOD_ID, (String)"notices"), Notices::render);
    }

    private static boolean allowGameMessage(Component message, boolean overlay) {
        if (overlay) {
            return true;
        }
        String text = message.getString();
        SellTracker.onMessage(text);
        BuyTracker.onMessage(text);
        PaymentParser.Payment p = PaymentParser.parse(text);
        if (p == null) {
            return true;
        }
        DonutPayConfig c = DonutPayConfig.get();
        if (!p.received() && c.taxTrack) {
            long tax = p.tax();
            if (tax <= 0L && c.taxEstimate) {
                tax = Math.round((double)p.amount() * 0.02);
            }
            ProfitTracker.addTax(tax);
        }
        long delta = p.received() ? p.amount() : -(p.amount() + (c.countTaxInProfit ? p.tax() : 0L));
        ProfitTracker.add(delta);
        if (p.received() && c.popupEnabled && p.amount() >= c.popupMin) {
            PaymentPopup.push(p.name(), p.amount());
        }
        boolean applies = p.received() ? c.filterReceived : c.filterSent;
        boolean hide = c.filterEnabled && applies && p.amount() < c.filterMinValue();
        return !hide;
    }

    private static Component onGameMessage(Component message, boolean overlay) {
        if (overlay) {
            return message;
        }
        PaymentParser.Payment p = PaymentParser.parse(message.getString());
        if (p == null) {
            return message;
        }
        DonutPayConfig c = DonutPayConfig.get();
        if (!c.chatColors) {
            return message;
        }
        String amount = ChatFormat.cleanAmount(p.amountText());
        return p.received() ? ChatFormat.received(p.name(), amount) : ChatFormat.sent(p.name(), amount, p.rest());
    }
}

