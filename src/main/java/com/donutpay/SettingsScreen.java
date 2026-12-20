/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiGraphicsExtractor
 *  net.minecraft.client.gui.components.AbstractWidget
 *  net.minecraft.client.gui.components.events.GuiEventListener
 *  net.minecraft.client.gui.screens.Screen
 *  net.minecraft.network.chat.Component
 *  net.minecraft.util.Mth
 */
package com.donutpay;

import com.donutpay.AmountInput;
import com.donutpay.ConfirmPayScreen;
import com.donutpay.DonutPayConfig;
import com.donutpay.EditProfitScreen;
import com.donutpay.Gfx;
import com.donutpay.HudEditorScreen;
import com.donutpay.PaymentPopup;
import com.donutpay.ProfitTracker;
import com.donutpay.Sounds;
import com.donutpay.Ui;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;
import java.util.function.LongConsumer;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class SettingsScreen
extends Screen {
    private static final int SIDE_W = 96;
    private static final String[] BG_STYLES = new String[]{"gradient", "solid", "glass", "grid", "stripes", "aurora"};
    private static final String[] BG_STYLE_NAMES = new String[]{"Gradient", "Solid", "Glass", "Grid", "Stripes", "Aurora"};
    private static final String[] INTRO = new String[]{"pop", "slide", "zoom", "fade", "drop"};
    private static final String[] INTRO_NAMES = new String[]{"Pop", "Slide down", "Zoom", "Fade", "Drop"};
    private static final String[] PARTICLES = new String[]{"dots", "snow", "stars", "bubbles", "embers", "off"};
    private static final String[] PARTICLE_NAMES = new String[]{"Dots", "Snow", "Stars", "Bubbles", "Embers", "Off"};
    private static final String[] HEADER = new String[]{"wave", "rainbow", "accent", "gradient"};
    private static final String[] HEADER_NAMES = new String[]{"Wave", "Rainbow", "Plain", "Gradient"};
    private static final String[] UNITS = new String[]{"K", "M", "B"};
    private static final String[] UNIT_NAMES = new String[]{"K (thousand)", "M (million)", "B (billion)"};
    private static final String[] THEME_KEYS = new String[]{"midnight", "ocean", "forest", "sunset", "graphite", "black", "royal", "candy", "mint", "crimson"};
    private static final String[] THEME_NAMES = new String[]{"Midnight", "Ocean", "Forest", "Sunset", "Graphite", "Pure black", "Royal", "Candy", "Mint", "Crimson"};
    private static final String[][] THEME_COLORS = new String[][]{{"#1C1838", "#0A0814", "#FFC400"}, {"#0F2A4A", "#06121F", "#00E5FF"}, {"#12301F", "#07120C", "#7CFF3A"}, {"#3A1530", "#16060F", "#FF8A00"}, {"#2E2E34", "#101012", "#B8B8D0"}, {"#000000", "#000000", "#FFFFFF"}, {"#2A1650", "#0D0620", "#B26BFF"}, {"#4A1B45", "#1A0820", "#FF5FD2"}, {"#0F3A3A", "#061818", "#00E676"}, {"#3A0F14", "#150507", "#FF4040"}};
    private static final String[] SELL_MODES = new String[]{"largest", "last", "sum"};
    private static final String[] SELL_MODE_NAMES = new String[]{"Biggest line", "Last line", "All lines added"};
    private static final String[] POPUP_ANIMS = new String[]{"pop", "slide", "side", "right", "rise", "zoom", "spin", "drop", "bounce", "fade"};
    private static final String[] POPUP_ANIM_NAMES = new String[]{"Pop", "Slide down", "Slide from left", "Slide from right", "Rise up", "Zoom", "Spin", "Drop", "Bounce", "Fade"};
    private static final String[] OUT_ANIMS = new String[]{"fade", "shrink", "up", "zoomout", "explode", "cut"};
    private static final String[] OUT_NAMES = new String[]{"Fade", "Shrink", "Float up", "Zoom out", "Explode", "Instant"};
    private static final String[] IDLE = new String[]{"none", "float", "shake", "pulse", "wiggle"};
    private static final String[] IDLE_NAMES = new String[]{"None", "Floating", "Shaking", "Pulsing", "Wiggle"};
    private static final String[] STYLES = new String[]{"classic", "neon", "glass", "banner", "minimal"};
    private static final String[] STYLE_NAMES = new String[]{"Classic", "Neon", "Glass", "Banner", "Minimal"};
    private static final String[] PRESETS = new String[]{"custom", "top", "topleft", "topright", "center", "lower", "bottom"};
    private static final String[] PRESET_NAMES = new String[]{"Custom (drag)", "Top center", "Top left", "Top right", "Center", "Lower middle", "Bottom"};
    private static final String[] CONF_FROM = new String[]{"top", "popup", "burst"};
    private static final String[] CONF_FROM_NAMES = new String[]{"Falls from top", "Fountain", "Burst"};
    private static final String[] SHAPES = new String[]{"sphere", "ring", "star", "heart", "mix"};
    private static final String[] SHAPE_NAMES = new String[]{"Sphere", "Ring", "Star", "Heart", "Mix"};
    private static final String[] WHERE = new String[]{"around", "screen", "top"};
    private static final String[] WHERE_NAMES = new String[]{"Around popup", "Whole screen", "Top of screen"};
    private static final String[] FW_COLORS = new String[]{"rainbow", "gold", "theme", "custom"};
    private static final String[] FW_COLOR_NAMES = new String[]{"Rainbow", "Gold", "Popup colors", "Custom color"};
    private static final String[] WORLD = new String[]{"end_rod", "firework", "heart", "flame", "totem", "enchant", "villager"};
    private static final String[] WORLD_NAMES = new String[]{"End rod", "Firework", "Hearts", "Flames", "Totem", "Enchant", "Happy"};
    private static final long[] POPUP_MINS = new long[]{500000000L, 1000000000L, 2000000000L, 5000000000L, 10000000000L, 25000000000L, 50000000000L, 100000000000L};
    private final Screen parent;
    private final Ui.Anim anim = new Ui.Anim(true);
    private Cat cat = Cat.GENERAL;
    private boolean resetArmed = false;
    private boolean taxResetArmed = false;
    private boolean introPlayed = false;
    private float indicatorY = -1.0f;
    private int page = 0;
    private int pages = 1;
    private int rowsPerPage = 8;
    private int usedRows = 0;
    private int px;
    private int py;
    private int pw;
    private int ph;
    private int cx0;
    private int cy0;
    private int colW;
    private int contentW;
    private int idx;
    private int catStep = 16;
    private boolean curVisible = true;

    public SettingsScreen(Screen parent) {
        super((Component)Component.literal((String)"Ehxy's DonutSMP Mod"));
        this.parent = parent;
    }

    private static int accent() {
        return DonutPayConfig.rgb(DonutPayConfig.get().uiAccent);
    }

    private void go(Cat c) {
        this.cat = c;
        this.page = 0;
        this.resetArmed = false;
        this.taxResetArmed = false;
        this.rebuildWidgets();
    }

    protected void init() {
        this.idx = 0;
        this.pw = Math.min(this.width - 12, 500);
        this.ph = Math.min(this.height - 10, 290);
        this.px = (this.width - this.pw) / 2;
        this.py = (this.height - this.ph) / 2;
        this.cx0 = this.px + 96 + 8;
        this.contentW = this.pw - 96 - 16;
        this.colW = (this.contentW - 6) / 2;
        this.cy0 = this.py + 52;
        this.rowsPerPage = Math.max(3, (this.ph - 52 - 30) / 22);
        this.addRenderableWidget(new Ui.Begin(this.width, this.height, this.anim, this.width / 2, this.height / 2, () -> (double)DonutPayConfig.get().uiDim / 100.0));
        this.addRenderableWidget(new Ui.Panel(0, 0, this.width, this.height, this::paint));
        Cat[] cats = Cat.values();
        this.catStep = Math.max(11, Math.min(17, (this.ph - 34 - 30) / cats.length));
        for (int i = 0; i < cats.length; ++i) {
            Cat c = cats[i];
            Ui.Btn b = new Ui.Btn(this.px + 6, this.py + 34 + i * this.catStep, 88, this.catStep - 2, () -> c.label, () -> DonutPayConfig.get().uiTabColors ? c.rgb : SettingsScreen.accent(), () -> this.go(c)).selectedWhen(() -> this.cat == c);
            if (this.introPlayed) {
                b.noIntro();
            } else {
                b.delayed(60 + i * 30);
            }
            this.addRenderableWidget(b);
        }
        Ui.Btn move = new Ui.Btn(this.px + 6, this.py + this.ph - 25, 88, 19, () -> "Move HUDs", SettingsScreen::accent, () -> {
            DonutPayConfig.save();
            this.minecraft.setScreenAndShow((Screen)new HudEditorScreen(this));
        });
        if (this.introPlayed) {
            move.noIntro();
        } else {
            move.delayed(60 + cats.length * 30);
        }
        this.addRenderableWidget(move);
        Ui.Btn close = new Ui.Btn(this.px + this.pw - 54, this.py + 5, 48, 16, () -> "Close", () -> 0xFF5555, this::onClose);
        if (this.introPlayed) {
            close.noIntro();
        } else {
            close.delayed(120);
        }
        this.addRenderableWidget(close);
        DonutPayConfig c = DonutPayConfig.get();
        switch (this.cat.ordinal()) {
            case 0: {
                this.themeCycle(c);
                this.stringCycle("Background", BG_STYLES, BG_STYLE_NAMES, () -> c.uiBgStyle, v -> {
                    c.uiBgStyle = v;
                });
                this.color("Top color", () -> c.uiBgTop, v -> {
                    c.uiBgTop = v;
                    c.uiTheme = "custom";
                });
                this.color("Bottom color", () -> c.uiBgBottom, v -> {
                    c.uiBgBottom = v;
                    c.uiTheme = "custom";
                });
                this.color("Accent", () -> c.uiAccent, v -> {
                    c.uiAccent = v;
                });
                this.stepper("Opacity", () -> c.uiBgOpacity, v -> {
                    c.uiBgOpacity = (int)Math.round(v);
                }, 5.0, 30.0, 100.0, "%.0f%%");
                this.stepper("Brightness", () -> c.uiBrightness, v -> {
                    c.uiBrightness = (int)Math.round(v);
                }, 5.0, -60.0, 40.0, "%+.0f%%");
                this.stepper("Dim game", () -> c.uiDim, v -> {
                    c.uiDim = (int)Math.round(v);
                }, 5.0, 0.0, 100.0, "%.0f%%");
                this.stringCycle("Open animation", INTRO, INTRO_NAMES, () -> c.uiIntro, v -> {
                    c.uiIntro = v;
                });
                this.stepper("Anim speed", () -> c.uiSpeed, v -> {
                    c.uiSpeed = (int)Math.round(v);
                }, 10.0, 40.0, 300.0, "%.0f%%");
                this.stringCycle("Particles", PARTICLES, PARTICLE_NAMES, () -> c.uiParticleStyle, v -> {
                    c.uiParticleStyle = v;
                });
                this.stepper("Particle count", () -> c.uiParticleCount, v -> {
                    c.uiParticleCount = (int)Math.round(v);
                }, 2.0, 0.0, 60.0, "%.0f");
                this.stringCycle("Title style", HEADER, HEADER_NAMES, () -> c.uiHeaderStyle, v -> {
                    c.uiHeaderStyle = v;
                });
                this.toggle("Rainbow line", () -> c.uiRainbow, v -> {
                    c.uiRainbow = v;
                });
                this.toggle("Glow border", () -> c.uiGlowBorder, v -> {
                    c.uiGlowBorder = v;
                });
                this.toggle("Rainbow border", () -> c.uiBorderRainbow, v -> {
                    c.uiBorderRainbow = v;
                });
                this.toggle("Hover glow", () -> c.uiHoverGlow, v -> {
                    c.uiHoverGlow = v;
                });
                this.toggle("Shine on hover", () -> c.uiShine, v -> {
                    c.uiShine = v;
                });
                this.toggle("Scanlines", () -> c.uiScanlines, v -> {
                    c.uiScanlines = v;
                });
                this.toggle("Colored tabs", () -> c.uiTabColors, v -> {
                    c.uiTabColors = v;
                });
                this.stepper("Card strength", () -> c.uiCardOpacity, v -> {
                    c.uiCardOpacity = (int)Math.round(v);
                }, 10.0, 0.0, 200.0, "%.0f%%");
                this.toggle("Web skins", () -> c.webSkins, v -> {
                    c.webSkins = v;
                });
                this.button(() -> this.resetArmed ? "Click again to RESET ALL" : "Reset all settings", () -> {
                    if (this.resetArmed) {
                        DonutPayConfig.resetAll();
                        this.resetArmed = false;
                        this.rebuildWidgets();
                    } else {
                        this.resetArmed = true;
                    }
                });
                break;
            }
            case 2: {
                this.toggle("Hide small", () -> c.filterEnabled, v -> {
                    c.filterEnabled = v;
                });
                this.toggle("Hide received", () -> c.filterReceived, v -> {
                    c.filterReceived = v;
                });
                this.numberField("Minimum", () -> SettingsScreen.trimNum(c.filterAmount), v -> {
                    try {
                        double d = Double.parseDouble(v.replace(',', '.'));
                        if (d >= 0.0 && d < 1000000.0) {
                            c.filterAmount = d;
                        }
                    }
                    catch (NumberFormatException numberFormatException) {
                        // empty catch block
                    }
                });
                this.stringCycle("Unit", UNITS, UNIT_NAMES, () -> c.filterUnit, v -> {
                    c.filterUnit = v;
                });
                this.toggle("Hide sent", () -> c.filterSent, v -> {
                    c.filterSent = v;
                });
                break;
            }
            case 1: {
                this.toggle("Chat colors", () -> c.chatColors, v -> {
                    c.chatColors = v;
                });
                this.toggle("Count tax in profit", () -> c.countTaxInProfit, v -> {
                    c.countTaxInProfit = v;
                });
                this.color("Name", () -> c.nameColor, v -> {
                    c.nameColor = v;
                });
                this.color("Received $", () -> c.receivedColor, v -> {
                    c.receivedColor = v;
                });
                this.color("Sent $", () -> c.sentColor, v -> {
                    c.sentColor = v;
                });
                this.color("Tax text", () -> c.taxColor, v -> {
                    c.taxColor = v;
                });
                this.toggle("Color the tax", () -> c.colorTax, v -> {
                    c.colorTax = v;
                });
                this.toggle("Bold names", () -> c.nameBold, v -> {
                    c.nameBold = v;
                });
                this.toggle("Bold amounts", () -> c.amountBold, v -> {
                    c.amountBold = v;
                });
                break;
            }
            case 3: {
                this.toggle("Show HUD", () -> c.profitEnabled, v -> {
                    c.profitEnabled = v;
                });
                this.toggle("Accent bar", () -> c.profitAccent, v -> {
                    c.profitAccent = v;
                });
                this.toggle("Border", () -> c.profitBorder, v -> {
                    c.profitBorder = v;
                });
                this.toggle("Show paused", () -> c.profitShowPaused, v -> {
                    c.profitShowPaused = v;
                });
                this.stepper("Size", () -> c.profitScale, v -> {
                    c.profitScale = (float)v;
                }, 0.1, 0.6, 2.0, "%.1fx");
                this.stepper("Opacity", () -> c.profitBgOpacity, v -> {
                    c.profitBgOpacity = (int)Math.round(v);
                }, 5.0, 0.0, 100.0, "%.0f%%");
                this.color("Title", () -> c.profitTitleColor, v -> {
                    c.profitTitleColor = v;
                });
                this.color("Gain", () -> c.profitGainColor, v -> {
                    c.profitGainColor = v;
                });
                this.color("Loss", () -> c.profitLossColor, v -> {
                    c.profitLossColor = v;
                });
                this.color("Zero", () -> c.profitZeroColor, v -> {
                    c.profitZeroColor = v;
                });
                this.color("Background", () -> c.profitBgColor, v -> {
                    c.profitBgColor = v;
                });
                this.color("Accent", () -> c.profitAccentColor, v -> {
                    c.profitAccentColor = v;
                });
                this.button(() -> "Reset position", () -> {
                    c.profitAutoPos = true;
                });
                break;
            }
            case 4: {
                this.toggle("Show streak", () -> c.streakEnabled, v -> {
                    c.streakEnabled = v;
                });
                this.toggle("Separate HUD", () -> c.streakSeparate, v -> {
                    c.streakSeparate = v;
                });
                this.toggle("/win and /lose", () -> c.streakCommands, v -> {
                    c.streakCommands = v;
                });
                this.stepper("Size", () -> c.streakScale, v -> {
                    c.streakScale = (float)v;
                }, 0.1, 0.6, 2.0, "%.1fx");
                this.toggle("Accent bar", () -> c.streakAccentBar, v -> {
                    c.streakAccentBar = v;
                });
                this.toggle("Border", () -> c.streakBorder, v -> {
                    c.streakBorder = v;
                });
                this.stepper("Opacity", () -> c.streakBgOpacity, v -> {
                    c.streakBgOpacity = (int)Math.round(v);
                }, 5.0, 0.0, 100.0, "%.0f%%");
                this.skip();
                this.color("Label", () -> c.streakLabelColor, v -> {
                    c.streakLabelColor = v;
                });
                this.color("Number", () -> c.streakNumColor, v -> {
                    c.streakNumColor = v;
                });
                this.color("Background", () -> c.streakBgColor, v -> {
                    c.streakBgColor = v;
                });
                this.color("Accent", () -> c.streakAccentColor, v -> {
                    c.streakAccentColor = v;
                });
                this.button(() -> "Reset position", () -> {
                    c.streakAutoPos = true;
                });
                this.button(() -> "Reset streak to 0", ProfitTracker::lose);
                this.button(() -> "+1 win (test)", ProfitTracker::win);
                break;
            }
            case 5: {
                this.toggle("Track tax lost", () -> c.taxTrack, v -> {
                    c.taxTrack = v;
                });
                this.toggle("Show tax HUD", () -> c.taxHud, v -> {
                    c.taxHud = v;
                });
                this.toggle("Estimate 2%", () -> c.taxEstimate, v -> {
                    c.taxEstimate = v;
                });
                this.toggle("Accent bar", () -> c.taxHudAccentBar, v -> {
                    c.taxHudAccentBar = v;
                });
                this.toggle("Border", () -> c.taxHudBorder, v -> {
                    c.taxHudBorder = v;
                });
                this.toggle("Rainbow", () -> c.taxHudRainbow, v -> {
                    c.taxHudRainbow = v;
                });
                this.toggle("Show paused", () -> c.taxHudShowPaused, v -> {
                    c.taxHudShowPaused = v;
                });
                this.stepper("Size", () -> c.taxHudScale, v -> {
                    c.taxHudScale = (float)v;
                }, 0.1, 0.6, 2.0, "%.1fx");
                this.stepper("Opacity", () -> c.taxHudBgOpacity, v -> {
                    c.taxHudBgOpacity = (int)Math.round(v);
                }, 5.0, 0.0, 100.0, "%.0f%%");
                this.skip();
                this.textField("Title text", () -> c.taxHudTitleText, v -> {
                    c.taxHudTitleText = v;
                });
                this.color("Title", () -> c.taxHudTitleColor, v -> {
                    c.taxHudTitleColor = v;
                });
                this.color("Amount", () -> c.taxHudColor, v -> {
                    c.taxHudColor = v;
                });
                this.color("Zero", () -> c.taxHudZeroColor, v -> {
                    c.taxHudZeroColor = v;
                });
                this.color("Background", () -> c.taxHudBgColor, v -> {
                    c.taxHudBgColor = v;
                });
                this.color("Accent", () -> c.taxHudAccent, v -> {
                    c.taxHudAccent = v;
                });
                this.button(() -> "Reset position", () -> {
                    c.taxHudAutoPos = true;
                });
                this.button(() -> this.taxResetArmed ? "Click again: reset!" : "Reset tax total", () -> {
                    if (this.taxResetArmed) {
                        ProfitTracker.resetTax();
                        this.taxResetArmed = false;
                    } else {
                        this.taxResetArmed = true;
                    }
                });
                break;
            }
            case 6: {
                this.toggle("Count /sell", () -> c.sellCount, v -> {
                    c.sellCount = v;
                });
                this.stringCycle("Sell lines", SELL_MODES, SELL_MODE_NAMES, () -> c.sellMode, v -> {
                    c.sellMode = v;
                });
                this.toggle("'sold' msgs", () -> c.sellAnyTime, v -> {
                    c.sellAnyTime = v;
                });
                this.skip();
                this.toggle("Remove AH buys", () -> c.buyCount, v -> {
                    c.buyCount = v;
                });
                this.button(() -> "Edit profit...", () -> {
                    DonutPayConfig.save();
                    this.minecraft.setScreenAndShow((Screen)new EditProfitScreen(this));
                });
                break;
            }
            case 7: {
                this.toggle("Show popup", () -> c.popupEnabled, v -> {
                    c.popupEnabled = v;
                });
                this.amountRow("Popup min", () -> c.popupMin, v -> {
                    c.popupMin = v;
                });
                this.stepper("Duration", () -> c.popupDurationSec, v -> {
                    c.popupDurationSec = (float)v;
                }, 0.5, 1.0, 10.0, "%.1fs");
                this.stepper("Size", () -> c.popupScale, v -> {
                    c.popupScale = (float)v;
                }, 0.1, 0.5, 3.0, "%.1fx");
                this.toggle("Bigger = cooler", () -> c.popupTiers, v -> {
                    c.popupTiers = v;
                });
                this.toggle("Skin face", () -> c.popupShowFace, v -> {
                    c.popupShowFace = v;
                });
                this.toggle("+ before amount", () -> c.popupShowPlus, v -> {
                    c.popupShowPlus = v;
                });
                this.toggle("Count-up amount", () -> c.popupCountUp, v -> {
                    c.popupCountUp = v;
                });
                this.toggle("Timer bar", () -> c.popupTimerBar, v -> {
                    c.popupTimerBar = v;
                });
                this.color("Timer color", () -> c.popupBarColor, v -> {
                    c.popupBarColor = v;
                });
                this.stringCycle("Position", PRESETS, PRESET_NAMES, () -> c.popupPreset, v -> {
                    c.popupPreset = v;
                });
                this.button(() -> "Reset position", () -> {
                    c.popupPreset = "custom";
                    c.popupX = 0.5;
                    c.popupY = 0.03;
                });
                this.button(() -> "Test popup (closes menu)", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test();
                    this.onClose();
                });
                this.button(() -> "Test small $500K", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test(500000L);
                    this.onClose();
                });
                this.button(() -> "Test huge $20B", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test(20000000000L);
                    this.onClose();
                });
                this.button(() -> "Reset popup best", () -> {
                    c.popupBest = 0L;
                });
                break;
            }
            case 8: {
                this.stringCycle("Style", STYLES, STYLE_NAMES, () -> c.popupStyle, v -> {
                    c.popupStyle = v;
                });
                this.toggle("Gradient", () -> c.popupBgGradient, v -> {
                    c.popupBgGradient = v;
                });
                this.color("Background", () -> c.popupBgColor, v -> {
                    c.popupBgColor = v;
                });
                this.color("Gradient end", () -> c.popupBgColor2, v -> {
                    c.popupBgColor2 = v;
                });
                this.color("Border", () -> c.popupBorderColor, v -> {
                    c.popupBorderColor = v;
                });
                this.toggle("Rainbow border", () -> c.popupRainbow, v -> {
                    c.popupRainbow = v;
                });
                this.stepper("Opacity", () -> c.popupBgOpacity, v -> {
                    c.popupBgOpacity = (int)Math.round(v);
                }, 5.0, 20.0, 100.0, "%.0f%%");
                this.stepper("Border width", () -> c.popupBorderWidth, v -> {
                    c.popupBorderWidth = (int)Math.round(v);
                }, 1.0, 1.0, 3.0, "%.0fpx");
                this.toggle("Glow", () -> c.popupGlow, v -> {
                    c.popupGlow = v;
                });
                this.stepper("Glow strength", () -> c.popupGlowStrength, v -> {
                    c.popupGlowStrength = (int)Math.round(v);
                }, 25.0, 0.0, 300.0, "%.0f%%");
                this.toggle("Shine", () -> c.popupShine, v -> {
                    c.popupShine = v;
                });
                this.toggle("Sparkles", () -> c.popupSparkles, v -> {
                    c.popupSparkles = v;
                });
                this.stepper("Sparkle count", () -> c.popupSparkleCount, v -> {
                    c.popupSparkleCount = (int)Math.round(v);
                }, 2.0, 2.0, 24.0, "%.0f");
                this.stepper("Face size", () -> c.popupFaceSize, v -> {
                    c.popupFaceSize = (int)Math.round(v);
                }, 2.0, 12.0, 40.0, "%.0fpx");
                this.toggle("Face border", () -> c.popupFaceBorder, v -> {
                    c.popupFaceBorder = v;
                });
                this.toggle("Face bounce", () -> c.popupFaceBounce, v -> {
                    c.popupFaceBounce = v;
                });
                break;
            }
            case 9: {
                this.color("Name color", () -> c.popupNameColor, v -> {
                    c.popupNameColor = v;
                });
                this.color("Amount color", () -> c.popupAmountColor, v -> {
                    c.popupAmountColor = v;
                });
                this.stepper("Name size", () -> c.popupNameScale, v -> {
                    c.popupNameScale = (float)v;
                }, 0.1, 0.5, 2.5, "%.1fx");
                this.stepper("Amount size", () -> c.popupAmountScale, v -> {
                    c.popupAmountScale = (float)v;
                }, 0.1, 0.5, 2.5, "%.1fx");
                this.toggle("Bold", () -> c.popupBold, v -> {
                    c.popupBold = v;
                });
                this.toggle("Text shadow", () -> c.popupTextShadow, v -> {
                    c.popupTextShadow = v;
                });
                this.toggle("Rainbow amount", () -> c.popupAmountRainbow, v -> {
                    c.popupAmountRainbow = v;
                });
                this.toggle("Pulsing amount", () -> c.popupAmountPulse, v -> {
                    c.popupAmountPulse = v;
                });
                this.toggle("Title on top", () -> c.popupTitleOn, v -> {
                    c.popupTitleOn = v;
                });
                this.color("Title color", () -> c.popupTitleColor, v -> {
                    c.popupTitleColor = v;
                });
                this.textField("Title text", () -> c.popupTitleText, v -> {
                    c.popupTitleText = v;
                });
                this.toggle("Message after name", () -> c.popupMessageOn, v -> {
                    c.popupMessageOn = v;
                });
                this.skip();
                this.textField("Message", () -> c.popupMessageText, v -> {
                    c.popupMessageText = v;
                });
                this.toggle("Record tag", () -> c.popupRecordTag, v -> {
                    c.popupRecordTag = v;
                });
                this.color("Record color", () -> c.popupRecordColor, v -> {
                    c.popupRecordColor = v;
                });
                this.textField("Record text", () -> c.popupRecordText, v -> {
                    c.popupRecordText = v;
                });
                break;
            }
            case 10: {
                this.stringCycle("Come in", POPUP_ANIMS, POPUP_ANIM_NAMES, () -> c.popupAnim, v -> {
                    c.popupAnim = v;
                });
                this.stepper("Come in time", () -> c.popupAnimInMs, v -> {
                    c.popupAnimInMs = (int)Math.round(v);
                }, 20.0, 60.0, 1200.0, "%.0fms");
                this.stringCycle("Leave", OUT_ANIMS, OUT_NAMES, () -> c.popupAnimOut, v -> {
                    c.popupAnimOut = v;
                });
                this.stepper("Leave time", () -> c.popupAnimOutMs, v -> {
                    c.popupAnimOutMs = (int)Math.round(v);
                }, 20.0, 60.0, 1500.0, "%.0fms");
                this.stringCycle("While showing", IDLE, IDLE_NAMES, () -> c.popupIdle, v -> {
                    c.popupIdle = v;
                });
                this.toggle("Shake on arrival", () -> c.popupArrivalShake, v -> {
                    c.popupArrivalShake = v;
                });
                this.button(() -> "Test popup (closes menu)", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test();
                    this.onClose();
                });
                break;
            }
            case 11: {
                this.toggle("Light rays", () -> c.fxRays, v -> {
                    c.fxRays = v;
                });
                this.toggle("Shockwave", () -> c.fxShockwave, v -> {
                    c.fxShockwave = v;
                });
                this.toggle("Screen flash", () -> c.fxFlash, v -> {
                    c.fxFlash = v;
                });
                this.stepper("Flash power", () -> c.fxFlashStrength, v -> {
                    c.fxFlashStrength = (int)Math.round(v);
                }, 5.0, 5.0, 90.0, "%.0f%%");
                this.toggle("Vignette", () -> c.fxVignette, v -> {
                    c.fxVignette = v;
                });
                this.color("Vignette color", () -> c.fxVignetteColor, v -> {
                    c.fxVignetteColor = v;
                });
                this.toggle("Lightning", () -> c.fxLightning, v -> {
                    c.fxLightning = v;
                });
                this.toggle("Twinkle stars", () -> c.fxStars, v -> {
                    c.fxStars = v;
                });
                this.toggle("Confetti", () -> c.fxConfetti, v -> {
                    c.fxConfetti = v;
                });
                this.stepper("Confetti amount", () -> c.fxConfettiCount, v -> {
                    c.fxConfettiCount = (int)Math.round(v);
                }, 10.0, 10.0, 200.0, "%.0f");
                this.stringCycle("Confetti", CONF_FROM, CONF_FROM_NAMES, () -> c.fxConfettiFrom, v -> {
                    c.fxConfettiFrom = v;
                });
                this.skip();
                this.toggle("Money rain", () -> c.fxMoneyRain, v -> {
                    c.fxMoneyRain = v;
                });
                this.stepper("Money amount", () -> c.fxMoneyCount, v -> {
                    c.fxMoneyCount = (int)Math.round(v);
                }, 5.0, 5.0, 100.0, "%.0f");
                this.color("Money color", () -> c.fxMoneyColor, v -> {
                    c.fxMoneyColor = v;
                });
                this.skip();
                this.toggle("Game particles", () -> c.fxWorld, v -> {
                    c.fxWorld = v;
                });
                this.stringCycle("Particle", WORLD, WORLD_NAMES, () -> c.fxWorldParticle, v -> {
                    c.fxWorldParticle = v;
                });
                this.stepper("Particle amount", () -> c.fxWorldCount, v -> {
                    c.fxWorldCount = (int)Math.round(v);
                }, 1.0, 1.0, 12.0, "%.0f");
                this.button(() -> "Test popup (closes menu)", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test();
                    this.onClose();
                });
                break;
            }
            case 12: {
                this.toggle("Fireworks", () -> c.fxFireworks, v -> {
                    c.fxFireworks = v;
                });
                this.stepper("Rockets", () -> c.fxFireworkBursts, v -> {
                    c.fxFireworkBursts = (int)Math.round(v);
                }, 1.0, 1.0, 10.0, "%.0f");
                this.stepper("Size", () -> c.fxFireworkSize, v -> {
                    c.fxFireworkSize = (int)Math.round(v);
                }, 10.0, 30.0, 300.0, "%.0f%%");
                this.stringCycle("Shape", SHAPES, SHAPE_NAMES, () -> c.fxFireworkShape, v -> {
                    c.fxFireworkShape = v;
                });
                this.stringCycle("Where", WHERE, WHERE_NAMES, () -> c.fxFireworkWhere, v -> {
                    c.fxFireworkWhere = v;
                });
                this.stringCycle("Colors", FW_COLORS, FW_COLOR_NAMES, () -> c.fxFireworkColors, v -> {
                    c.fxFireworkColors = v;
                });
                this.color("Custom color", () -> c.fxFireworkColor, v -> {
                    c.fxFireworkColor = v;
                });
                this.toggle("Sparkle trails", () -> c.fxFireworkTrail, v -> {
                    c.fxFireworkTrail = v;
                });
                this.toggle("Crackle", () -> c.fxFireworkCrackle, v -> {
                    c.fxFireworkCrackle = v;
                });
                this.toggle("Firework sounds", () -> c.fxFireworkSound, v -> {
                    c.fxFireworkSound = v;
                });
                this.button(() -> "Test popup (closes menu)", () -> {
                    DonutPayConfig.save();
                    PaymentPopup.test();
                    this.onClose();
                });
                break;
            }
            case 13: {
                this.toggle("Popup sound", () -> c.soundEnabled, v -> {
                    c.soundEnabled = v;
                });
                this.soundCycle("Sound", () -> c.soundId, v -> {
                    c.soundId = v;
                });
                this.soundCycle("2nd sound", () -> c.soundId2, v -> {
                    c.soundId2 = v;
                });
                this.stepper("2nd delay", () -> c.sound2DelayMs, v -> {
                    c.sound2DelayMs = (int)Math.round(v);
                }, 50.0, 0.0, 1500.0, "%.0fms");
                this.stepper("Volume", () -> c.soundVolume, v -> {
                    c.soundVolume = (int)Math.round(v);
                }, 10.0, 0.0, 200.0, "%.0f%%");
                this.stepper("Pitch", () -> c.soundPitch, v -> {
                    c.soundPitch = (float)v;
                }, 0.1, 0.5, 2.0, "%.1f");
                this.stepper("Repeat", () -> c.soundRepeat, v -> {
                    c.soundRepeat = (int)Math.round(v);
                }, 1.0, 1.0, 4.0, "%.0fx");
                this.toggle("Also when queued", () -> c.soundForQueued, v -> {
                    c.soundForQueued = v;
                });
                this.button(() -> "Preview popup sound", Sounds::playPopup);
                this.skip();
                this.toggle("Confirm sound", () -> c.confirmSoundEnabled, v -> {
                    c.confirmSoundEnabled = v;
                });
                this.soundCycle("Confirm", () -> c.confirmSoundId, v -> {
                    c.confirmSoundId = v;
                });
                this.button(() -> "Preview confirm sound", Sounds::playConfirm);
                break;
            }
            case 14: {
                this.toggle("Ask before /pay", () -> c.confirmEnabled, v -> {
                    c.confirmEnabled = v;
                });
                this.amountRow("Ask from", () -> c.confirmMin, v -> {
                    c.confirmMin = v;
                });
                this.stepper("Delay", () -> c.confirmDelaySec, v -> {
                    c.confirmDelaySec = (float)v;
                }, 0.5, 0.0, 5.0, "%.1fs");
                this.stepper("Tax %", () -> c.confirmTaxPercent, v -> {
                    c.confirmTaxPercent = (float)v;
                }, 0.5, 0.0, 10.0, "%.1f");
                this.toggle("Show tax", () -> c.confirmShowTax, v -> {
                    c.confirmShowTax = v;
                });
                this.toggle("Skin face", () -> c.confirmShowFace, v -> {
                    c.confirmShowFace = v;
                });
                this.toggle("Rainbow border", () -> c.confirmRainbow, v -> {
                    c.confirmRainbow = v;
                });
                this.stepper("Dim screen", () -> c.confirmDim, v -> {
                    c.confirmDim = (int)Math.round(v);
                }, 5.0, 0.0, 100.0, "%.0f%%");
                this.color("Accent", () -> c.confirmAccent, v -> {
                    c.confirmAccent = v;
                });
                this.color("Background", () -> c.confirmBg, v -> {
                    c.confirmBg = v;
                });
                this.color("Name", () -> c.confirmNameColor, v -> {
                    c.confirmNameColor = v;
                });
                this.color("Amount", () -> c.confirmAmountColor, v -> {
                    c.confirmAmountColor = v;
                });
                this.color("Confirm btn", () -> c.confirmOkColor, v -> {
                    c.confirmOkColor = v;
                });
                this.color("Cancel btn", () -> c.confirmCancelColor, v -> {
                    c.confirmCancelColor = v;
                });
                this.button(() -> "Test confirm screen", () -> {
                    DonutPayConfig.save();
                    this.minecraft.setScreenAndShow((Screen)new ConfirmPayScreen(this, "ExamplePlayer", 10000000000L, null));
                });
            }
        }
        int perPage = this.rowsPerPage * 2;
        this.pages = Math.max(1, (this.idx + perPage - 1) / perPage);
        if (this.page >= this.pages) {
            this.page = this.pages - 1;
        }
        int onPage = Math.min(perPage, this.idx - this.page * perPage);
        this.usedRows = Math.max(0, (onPage + 1) / 2);
        if (this.pages > 1) {
            int by = this.py + this.ph - 22;
            Ui.Btn prev = new Ui.Btn(this.cx0 + this.contentW - 110, by, 22, 15, () -> "<", SettingsScreen::accent, () -> {
                this.page = Math.floorMod(this.page - 1, this.pages);
                this.rebuildWidgets();
            });
            Ui.Btn next = new Ui.Btn(this.cx0 + this.contentW - 22, by, 22, 15, () -> ">", SettingsScreen::accent, () -> {
                this.page = Math.floorMod(this.page + 1, this.pages);
                this.rebuildWidgets();
            });
            prev.noIntro();
            next.noIntro();
            this.addRenderableWidget(prev);
            this.addRenderableWidget(next);
        }
        this.addRenderableWidget(new Ui.End());
        this.introPlayed = true;
    }

    private int[] cell() {
        int slot;
        int perPage = this.rowsPerPage * 2;
        this.curVisible = (slot = this.idx++) / perPage == this.page;
        int in = slot % perPage;
        return new int[]{this.cx0 + in % 2 * (this.colW + 6), this.cy0 + in / 2 * 22};
    }

    private void skip() {
        ++this.idx;
    }

    private void add(AbstractWidget w) {
        if (this.curVisible) {
            this.addRenderableWidget(w);
        }
    }

    private int stagger() {
        return 60 + (this.idx - 1) % (this.rowsPerPage * 2) * 22;
    }

    private void toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        int[] p = this.cell();
        this.add(new Ui.Toggle(p[0], p[1], this.colW, label, get, v -> {
            set.accept((Boolean)v);
            DonutPayConfig.save();
        }, SettingsScreen::accent).delayed(this.stagger()));
    }

    private void button(Supplier<String> label, Runnable run) {
        int[] p = this.cell();
        this.add(new Ui.Btn(p[0], p[1], this.colW, 20, label, SettingsScreen::accent, () -> {
            run.run();
            DonutPayConfig.save();
        }).delayed(this.stagger()));
    }

    private void stepper(String label, DoubleSupplier get, DoubleConsumer set, double step, double min, double max, String fmt) {
        int[] p = this.cell();
        this.add(new Ui.Stepper(p[0], p[1], this.colW, label, get, v -> {
            set.accept(v);
            DonutPayConfig.save();
        }, step, min, max, fmt).delayed(this.stagger()));
    }

    private void soundCycle(String label, Supplier<String> get, Consumer<String> set) {
        int[] p = this.cell();
        this.add(new Ui.Cycle(p[0], p[1], this.colW, label, () -> Sounds.byKey((String)get.get()).label(), () -> {
            set.accept(Sounds.step((String)get.get(), 1).key());
            DonutPayConfig.save();
            Sounds.play((String)get.get());
        }, () -> {
            set.accept(Sounds.step((String)get.get(), -1).key());
            DonutPayConfig.save();
            Sounds.play((String)get.get());
        }, SettingsScreen::accent).delayed(this.stagger()));
    }

    private static String trimNum(double d) {
        return d == Math.floor(d) ? Long.toString((long)d) : Double.toString(d);
    }

    private void numberField(String label, Supplier<String> get, Consumer<String> set) {
        int[] p = this.cell();
        int d = this.stagger();
        this.add(new Ui.Label(p[0], p[1], this.colW, 20, label).delayed(d));
        Ui.AnimEditBox box = new Ui.AnimEditBox(this.font, p[0] + 58, p[1], this.colW - 58, 20, (Component)Component.literal((String)label));
        box.delayed(d);
        box.setMaxLength(9);
        box.setValue(get.get());
        box.setResponder(s -> {
            set.accept((String)s);
            DonutPayConfig.save();
        });
        this.add((AbstractWidget)box);
    }

    private void amountRow(String label, LongSupplier get, LongConsumer set) {
        int[] p = this.cell();
        int d = this.stagger();
        if (!this.curVisible) {
            return;
        }
        AmountInput.add(w -> this.addRenderableWidget(w), p[0], p[1], this.colW, 58, label, get, set, d);
    }

    private void themeCycle(DonutPayConfig c) {
        int[] p = this.cell();
        Runnable next = () -> this.applyTheme(c, 1);
        Runnable prev = () -> this.applyTheme(c, -1);
        this.add(new Ui.Cycle(p[0], p[1], this.colW, "Theme", () -> {
            for (int i = 0; i < THEME_KEYS.length; ++i) {
                if (!THEME_KEYS[i].equals(c.uiTheme)) continue;
                return THEME_NAMES[i];
            }
            return "Custom";
        }, next, prev, SettingsScreen::accent).delayed(this.stagger()));
    }

    private void applyTheme(DonutPayConfig c, int dir) {
        int i = -1;
        for (int k = 0; k < THEME_KEYS.length; ++k) {
            if (!THEME_KEYS[k].equals(c.uiTheme)) continue;
            i = k;
        }
        int n = Math.floorMod(i + dir, THEME_KEYS.length);
        c.uiTheme = THEME_KEYS[n];
        c.uiBgTop = THEME_COLORS[n][0];
        c.uiBgBottom = THEME_COLORS[n][1];
        c.uiAccent = THEME_COLORS[n][2];
        DonutPayConfig.save();
        Ui.later(() -> {
            if (this.minecraft != null && this.minecraft.gui.screen() == this) {
                this.rebuildWidgets();
            }
        });
    }

    private void stringCycle(String label, String[] keys, String[] names, Supplier<String> get, Consumer<String> set) {
        int[] p = this.cell();
        Runnable next = () -> SettingsScreen.shiftKey(keys, get, set, 1);
        Runnable prev = () -> SettingsScreen.shiftKey(keys, get, set, -1);
        this.add(new Ui.Cycle(p[0], p[1], this.colW, label, () -> {
            for (int i = 0; i < keys.length; ++i) {
                if (!keys[i].equals(get.get())) continue;
                return names[i];
            }
            return names[0];
        }, next, prev, SettingsScreen::accent).delayed(this.stagger()));
    }

    private static void shiftKey(String[] keys, Supplier<String> get, Consumer<String> set, int dir) {
        int i = 0;
        for (int k = 0; k < keys.length; ++k) {
            if (!keys[k].equals(get.get())) continue;
            i = k;
            break;
        }
        set.accept(keys[Math.floorMod(i + dir, keys.length)]);
        DonutPayConfig.save();
    }

    private void color(String label, Supplier<String> get, Consumer<String> set) {
        int[] p = this.cell();
        int d = this.stagger();
        this.add(new Ui.Label(p[0], p[1], this.colW, 20, label).delayed(d));
        Ui.AnimEditBox box = new Ui.AnimEditBox(this.font, p[0] + 66, p[1], this.colW - 66 - 24, 20, (Component)Component.literal((String)label));
        box.delayed(d);
        box.setMaxLength(7);
        box.setValue(get.get());
        box.setResponder(s -> {
            if (DonutPayConfig.validHex(s)) {
                set.accept(DonutPayConfig.normalize(s));
                DonutPayConfig.save();
            }
        });
        this.add((AbstractWidget)box);
        this.add(new Ui.Swatch(p[0] + this.colW - 22, p[1], () -> ((Ui.AnimEditBox)box).getValue(), arg_0 -> ((Ui.AnimEditBox)box).setValue(arg_0)).delayed(d));
    }

    private void textField(String label, Supplier<String> get, Consumer<String> set) {
        if (this.idx % 2 == 1) {
            ++this.idx;
        }
        int[] p = this.cell();
        ++this.idx;
        int d = this.stagger();
        int w = this.colW * 2 + 6;
        this.add(new Ui.Label(p[0], p[1], 70, 20, label).delayed(d));
        Ui.AnimEditBox box = new Ui.AnimEditBox(this.font, p[0] + 72, p[1], w - 72, 20, (Component)Component.literal((String)label));
        box.delayed(d);
        box.setMaxLength(32);
        box.setValue(get.get() == null ? "" : get.get());
        box.setResponder(s -> {
            set.accept((String)s);
            DonutPayConfig.save();
        });
        this.add((AbstractWidget)box);
    }

    private void particles(GuiGraphicsExtractor g, DonutPayConfig c, long now, float a, int accent) {
        String style;
        String string = style = c.uiParticleStyle == null ? "dots" : c.uiParticleStyle;
        if (style.equals("off")) {
            return;
        }
        int n = Mth.clamp((int)c.uiParticleCount, (int)0, (int)60);
        block12: for (int i = 0; i < n; ++i) {
            float sp = 0.6f + (float)(i % 4) * 0.25f;
            switch (style) {
                case "snow": {
                    float fy = ((float)now * 0.012f * sp + (float)(i * 41)) % (float)this.ph;
                    float fx = (float)(i * 53 % this.pw) + (float)Math.sin((double)now / 900.0 + (double)i) * 6.0f;
                    int x = this.px + Mth.clamp((int)((int)fx), (int)0, (int)(this.pw - 3));
                    int y = this.py + (int)fy;
                    g.fill(x, y, x + 2, y + 2, Gfx.argb(0.28f * a, 0xFFFFFF));
                    continue block12;
                }
                case "stars": {
                    int x = this.px + (i * 97 + 13) % (this.pw - 4);
                    int y = this.py + (i * 61 + 7) % (this.ph - 4);
                    float tw = 0.5f + 0.5f * (float)Math.sin((double)now / 400.0 + (double)i * 1.7);
                    g.fill(x, y, x + 1, y + 1, Gfx.argb(0.55f * tw * a, 0xFFFFFF));
                    if (!(tw > 0.8f)) continue block12;
                    int arm = Gfx.argb(0.3f * a, 0xFFFFFF);
                    g.fill(x - 1, y, x, y + 1, arm);
                    g.fill(x + 1, y, x + 2, y + 1, arm);
                    g.fill(x, y - 1, x + 1, y, arm);
                    g.fill(x, y + 1, x + 1, y + 2, arm);
                    continue block12;
                }
                case "bubbles": {
                    float fy = (float)this.ph - ((float)now * 0.018f * sp + (float)(i * 43)) % (float)this.ph;
                    float fx = (float)(i * 59 % this.pw) + (float)Math.sin((double)now / 700.0 + (double)i) * 5.0f;
                    int x = this.px + Mth.clamp((int)((int)fx), (int)0, (int)(this.pw - 6));
                    int y = this.py + (int)fy;
                    Gfx.outline(g, x, y, 5, 5, Gfx.argb(0.25f * a, accent));
                    continue block12;
                }
                case "embers": {
                    float fy = (float)this.ph - ((float)now * 0.022f * sp + (float)(i * 29)) % (float)this.ph;
                    float fx = (float)(i * 71 % this.pw) + (float)Math.sin((double)now / 500.0 + (double)(i * 2)) * 8.0f;
                    int x = this.px + Mth.clamp((int)((int)fx), (int)0, (int)(this.pw - 3));
                    int y = this.py + (int)fy;
                    float life = fy / (float)this.ph;
                    g.fill(x, y, x + 2, y + 2, Gfx.argb(0.5f * (1.0f - life) * a, Gfx.lerp(0xFFB000, 16723984, life) & 0xFFFFFF));
                    continue block12;
                }
                default: {
                    float fx = ((float)(i * 53) + (float)now * (0.006f + (float)(i % 3) * 0.004f)) % (float)this.pw;
                    float fy = (float)this.ph - ((float)now * (0.012f + (float)(i % 4) * 0.006f) + (float)(i * 37)) % (float)this.ph;
                    g.fill(this.px + (int)fx, this.py + (int)fy, this.px + (int)fx + 2, this.py + (int)fy + 2, Gfx.argb(0.12f * a, accent));
                }
            }
        }
    }

    /*
     * Exception decompiling
     */
    private void paint(GuiGraphicsExtractor g, int mx, int my) {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * java.lang.ClassCastException: class org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement cannot be cast to class org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement (org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement and org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement are in unnamed module of loader 'app')
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.SwitchExpressionRewriter$LValueSingleUsageCheckingRewriter.rewriteExpression(SwitchExpressionRewriter.java:96)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.LValueExpression.applyExpressionRewriter(LValueExpression.java:84)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.rewriters.AbstractExpressionRewriter.rewriteExpression(AbstractExpressionRewriter.java:14)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.ArithmeticOperation.applyExpressionRewriter(ArithmeticOperation.java:171)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.rewriters.AbstractExpressionRewriter.rewriteExpression(AbstractExpressionRewriter.java:14)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.expression.ArithmeticOperation.applyExpressionRewriter(ArithmeticOperation.java:171)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.rewriters.AbstractExpressionRewriter.rewriteExpression(AbstractExpressionRewriter.java:14)
         *     at org.benf.cfr.reader.bytecode.analysis.parse.statement.AssignmentSimple.rewriteExpressions(AssignmentSimple.java:167)
         *     at org.benf.cfr.reader.bytecode.analysis.structured.statement.StructuredFor.rewriteExpressions(StructuredFor.java:194)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.transformers.ExpressionRewriterTransformer.transform(ExpressionRewriterTransformer.java:24)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.transform(Op04StructuredStatement.java:680)
         *     at org.benf.cfr.reader.bytecode.analysis.structured.statement.Block.transformStructuredChildren(Block.java:421)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.transformers.ExpressionRewriterTransformer.transform(ExpressionRewriterTransformer.java:25)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.transform(Op04StructuredStatement.java:680)
         *     at org.benf.cfr.reader.bytecode.analysis.structured.statement.AbstractStructuredBlockStatement.transformStructuredChildren(AbstractStructuredBlockStatement.java:28)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.transformers.ExpressionRewriterTransformer.transform(ExpressionRewriterTransformer.java:25)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.transform(Op04StructuredStatement.java:680)
         *     at org.benf.cfr.reader.bytecode.analysis.structured.statement.Block.transformStructuredChildren(Block.java:421)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.transformers.ExpressionRewriterTransformer.transform(ExpressionRewriterTransformer.java:25)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.transform(Op04StructuredStatement.java:680)
         *     at org.benf.cfr.reader.bytecode.analysis.structured.statement.AbstractStructuredBlockStatement.transformStructuredChildren(AbstractStructuredBlockStatement.java:28)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.transformers.ExpressionRewriterTransformer.transform(ExpressionRewriterTransformer.java:25)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.transform(Op04StructuredStatement.java:680)
         *     at org.benf.cfr.reader.bytecode.analysis.structured.statement.Block.transformStructuredChildren(Block.java:421)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.transformers.ExpressionRewriterTransformer.transform(ExpressionRewriterTransformer.java:25)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.transform(Op04StructuredStatement.java:680)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.SwitchExpressionRewriter.rewriteBlockSwitches(SwitchExpressionRewriter.java:140)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.SwitchExpressionRewriter.transform(SwitchExpressionRewriter.java:71)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.switchExpression(Op04StructuredStatement.java:101)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:909)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public void onClose() {
        DonutPayConfig.save();
        this.anim.startClose(() -> this.minecraft.setScreenAndShow(this.parent));
    }

    private static enum Cat {
        GENERAL("Menu look", "Theme, colors, animations of this menu", 12105936),
        CHAT("Chat", "How payment messages look in chat", 8191802),
        FILTER("Chat filter", "Hide small payments in chat", 5945599),
        PROFIT("Profit HUD", "The Profit of the day box", 16761856),
        STREAK("Win streak", "Win streak counter (/win, /lose or keybinds)", 16747008),
        TAX("Tax HUD", "Tax lost tracker and its box", 0xFF6B6B),
        SELLBUY("Sell & buy", "/sell and auction purchases in the profit", 0x9AFF9A),
        POPUP("Popup alert", "The alert for big payments you receive", 16736210),
        LOOK("Popup look", "Style, colors, face, glow", 16751336),
        TEXT("Popup text", "Sizes, titles, messages, record tag", 16757744),
        MOTION("Popup motion", "How the popup comes, stays and leaves", 13081599),
        FX("Popup effects", "Rays, flash, confetti, lightning ...", 16769126),
        FIREWORKS("Fireworks", "Fireworks when you get paid", 16743001),
        SOUND("Sounds", "Sound effects for alerts and confirmations", 58879),
        CONFIRM("Pay confirm", "The screen that asks before a big /pay", 0xFF5555);

        final String label;
        final String desc;
        final int rgb;

        private Cat(String label, String desc, int rgb) {
            this.label = label;
            this.desc = desc;
            this.rgb = rgb;
        }
    }
}

