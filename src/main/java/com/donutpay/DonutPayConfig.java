/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  net.fabricmc.loader.api.FabricLoader
 */
package com.donutpay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;

public final class DonutPayConfig {
    public String uiAccent = "#FFC400";
    // ---- giveaway / game menu / Twitch (added in 1.1.0)
    public String giveawayTheme = "cyan";
    public String giveawayCustomColor = "#19D3EC";
    public int giveawayGuiScale = 100;
    public boolean giveawayAnimations = true;
    public boolean giveawayParticles = true;
    public boolean giveawayHoverGlow = true;
    public boolean giveawaySounds = true;
    public boolean giveawayHud = true;
    public boolean giveawayChatHud = true;
    public int giveawayChatLines = 6;
    public boolean giveawayJoinNotices = false;
    public boolean giveawayJoinBare = false;
    public boolean giveawayAllowChange = true;
    public boolean giveawayAutoDraw = true;
    public boolean giveawayCopyWinner = false;
    public int giveawayJoinSeconds = 150;
    public int giveawayWinners = 1;
    public String giveawayPrize = "";
    public String giveawayLastGame = "Raffle";
    public String giveawayJoinCommand = "!join";
    public String giveawayOrderCommand = "orders {name}";
    public java.util.List<String> giveawayExtraGames = new java.util.ArrayList<>();
    public java.util.List<String> giveawayHiddenGames = new java.util.ArrayList<>();
    public String twitchChannel = "";
    public boolean twitchAutoConnect = true;
    public boolean limitsHud = false;
    public String limitMin = "250M";
    public String limitMax = "25B";
    public boolean uiRainbow = true;
    public boolean webSkins = true;
    public String uiTheme = "midnight";
    public String uiBgStyle = "gradient";
    public String uiBgTop = "#1C1838";
    public String uiBgBottom = "#0A0814";
    public int uiBgOpacity = 95;
    public int uiBrightness = 0;
    public int uiDim = 55;
    public boolean uiParticles = true;
    public String uiIntro = "pop";
    public int uiSpeed = 100;
    public String uiParticleStyle = "dots";
    public int uiParticleCount = 18;
    public boolean uiGlowBorder = true;
    public boolean uiBorderRainbow = false;
    public boolean uiHoverGlow = true;
    public boolean uiShine = true;
    public boolean uiScanlines = false;
    public boolean uiTabColors = true;
    public int uiCardOpacity = 100;
    public String uiHeaderStyle = "wave";
    public boolean filterEnabled = false;
    public double filterAmount = 1.0;
    public String filterUnit = "M";
    public boolean filterReceived = true;
    public boolean filterSent = true;
    public boolean chatColors = true;
    public String nameColor = "#FFA500";
    public String receivedColor = "#7CFF3A";
    public String sentColor = "#FF4040";
    public String taxColor = "#AAAAAA";
    public boolean nameBold = false;
    public boolean amountBold = false;
    public boolean colorTax = true;
    public boolean countTaxInProfit = true;
    public boolean profitEnabled = true;
    public boolean profitAutoPos = true;
    public double profitX = 1.0;
    public double profitY = 0.6;
    public float profitScale = 1.0f;
    public int profitBgOpacity = 60;
    public boolean profitAccent = true;
    public boolean profitBorder = true;
    public boolean profitShowPaused = true;
    public String profitTitleColor = "#FFC400";
    public String profitGainColor = "#7CFF3A";
    public String profitLossColor = "#FF4040";
    public String profitZeroColor = "#FFFFFF";
    public String profitBgColor = "#0B0B14";
    public String profitAccentColor = "#FFAA00";
    public boolean popupEnabled = true;
    public long popupMin = 5000000000L;
    public float popupDurationSec = 2.0f;
    public float popupScale = 1.0f;
    public double popupX = 0.5;
    public double popupY = 0.03;
    public boolean popupShowFace = true;
    public boolean popupSparkles = true;
    public boolean popupRainbow = true;
    public boolean popupShine = true;
    public boolean popupGlow = true;
    public String popupNameColor = "#FFA500";
    public String popupAmountColor = "#7CFF3A";
    public String popupBorderColor = "#FFD700";
    public String popupBgColor = "#140C28";
    public String popupAnim = "pop";
    public int popupBgOpacity = 95;
    public int popupBorderWidth = 1;
    public int popupGlowStrength = 100;
    public int popupSparkleCount = 8;
    public boolean popupShowPlus = true;
    public boolean popupCountUp = true;
    public boolean popupFaceBounce = true;
    public boolean popupTimerBar = true;
    public String popupBarColor = "#FFD700";
    public String popupStyle = "classic";
    public boolean popupBgGradient = true;
    public String popupBgColor2 = "#2A1650";
    public int popupFaceSize = 22;
    public boolean popupFaceBorder = true;
    public boolean popupCompactQueued = true;
    public String popupPreset = "custom";
    public long popupBest = 0L;
    public float popupNameScale = 1.0f;
    public float popupAmountScale = 1.0f;
    public boolean popupBold = false;
    public boolean popupTextShadow = true;
    public boolean popupAmountRainbow = false;
    public boolean popupAmountPulse = false;
    public boolean popupTitleOn = false;
    public String popupTitleText = "PAYMENT RECEIVED";
    public String popupTitleColor = "#FFFFFF";
    public boolean popupMessageOn = false;
    public String popupMessageText = "paid you";
    public boolean popupRecordTag = true;
    public String popupRecordText = "NEW RECORD!";
    public String popupRecordColor = "#FF4DFF";
    public String popupAnimOut = "fade";
    public int popupAnimInMs = 260;
    public int popupAnimOutMs = 300;
    public String popupIdle = "none";
    public boolean popupArrivalShake = false;
    public boolean popupTiers = true;
    public boolean fxRays = false;
    public boolean fxShockwave = false;
    public boolean fxFlash = false;
    public int fxFlashStrength = 35;
    public boolean fxVignette = false;
    public String fxVignetteColor = "#FFD700";
    public boolean fxLightning = false;
    public boolean fxStars = false;
    public boolean fxConfetti = false;
    public int fxConfettiCount = 60;
    public String fxConfettiFrom = "top";
    public boolean fxMoneyRain = false;
    public int fxMoneyCount = 20;
    public String fxMoneyColor = "#7CFF3A";
    public boolean fxFireworks = false;
    public int fxFireworkBursts = 3;
    public int fxFireworkSize = 100;
    public String fxFireworkShape = "sphere";
    public String fxFireworkWhere = "around";
    public String fxFireworkColors = "rainbow";
    public String fxFireworkColor = "#FFD700";
    public boolean fxFireworkTrail = true;
    public boolean fxFireworkCrackle = true;
    public boolean fxFireworkSound = true;
    public boolean fxWorld = false;
    public String fxWorldParticle = "firework";
    public int fxWorldCount = 3;
    public boolean soundEnabled = true;
    public String soundId = "levelup";
    public int soundVolume = 60;
    public float soundPitch = 1.0f;
    public int soundRepeat = 1;
    public boolean soundForQueued = true;
    public String soundId2 = "none";
    public int sound2DelayMs = 150;
    public boolean confirmSoundEnabled = true;
    public String confirmSoundId = "pling";
    public boolean confirmEnabled = true;
    public long confirmMin = 1000000000L;
    public float confirmDelaySec = 0.5f;
    public float confirmTaxPercent = 2.0f;
    public boolean confirmShowTax = true;
    public boolean confirmShowFace = true;
    public boolean confirmRainbow = true;
    public int confirmDim = 55;
    public String confirmAccent = "#FFC400";
    public String confirmBg = "#12101E";
    public String confirmNameColor = "#FFA500";
    public String confirmAmountColor = "#FF5555";
    public String confirmOkColor = "#2ECC71";
    public String confirmCancelColor = "#E74C3C";
    public boolean streakEnabled = true;
    public boolean streakSeparate = false;
    public boolean streakCommands = true;
    public boolean streakAutoPos = true;
    public double streakX = 1.0;
    public double streakY = 0.7;
    public float streakScale = 1.0f;
    public int streakBgOpacity = 60;
    public boolean streakAccentBar = true;
    public boolean streakBorder = true;
    public String streakLabelColor = "#AAAAAA";
    public String streakNumColor = "#FFD700";
    public String streakBgColor = "#0B0B14";
    public String streakAccentColor = "#FF8A00";
    public boolean sellCount = false;
    public String sellMode = "largest";
    public boolean sellAnyTime = false;
    public boolean buyCount = false;
    public boolean taxTrack = false;
    public boolean taxEstimate = false;
    public boolean taxHud = false;
    public boolean taxHudAutoPos = true;
    public double taxHudX = 1.0;
    public double taxHudY = 0.8;
    public float taxHudScale = 1.0f;
    public String taxHudColor = "#FF6B6B";
    public String taxHudAccent = "#FF4040";
    public int taxHudBgOpacity = 60;
    public boolean taxHudAccentBar = true;
    public boolean taxHudBorder = true;
    public String taxHudTitleColor = "#AAAAAA";
    public String taxHudZeroColor = "#FFFFFF";
    public String taxHudBgColor = "#0B0B14";
    public String taxHudTitleText = "TAX LOST";
    public boolean taxHudRainbow = false;
    public boolean taxHudShowPaused = false;
    public boolean trollEhxy = false;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static DonutPayConfig instance = new DonutPayConfig();

    public static DonutPayConfig get() {
        return instance;
    }

    public long filterMinValue() {
        double mult = switch (this.filterUnit == null ? "M" : this.filterUnit) {
            case "K" -> 1000.0;
            case "B" -> 1.0E9;
            default -> 1000000.0;
        };
        return Math.round(Math.max(0.0, this.filterAmount) * mult);
    }

    public static void resetAll() {
        instance = new DonutPayConfig();
        DonutPayConfig.save();
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("donutpay.json");
    }

    public static void load() {
        Path f = DonutPayConfig.path();
        if (!Files.exists(f, new LinkOption[0])) {
            DonutPayConfig.save();
            return;
        }
        try (BufferedReader r = Files.newBufferedReader(f);){
            DonutPayConfig c = (DonutPayConfig)GSON.fromJson((Reader)r, DonutPayConfig.class);
            if (c != null) {
                instance = c;
            }
        }
        catch (IOException | RuntimeException e) {
            System.err.println("[Ehxy's DonutSMP Mod] Could not read settings, using defaults: " + String.valueOf(e));
        }
    }

    public static void save() {
        try (BufferedWriter w = Files.newBufferedWriter(DonutPayConfig.path(), new OpenOption[0]);){
            GSON.toJson((Object)instance, (Appendable)w);
        }
        catch (IOException e) {
            System.err.println("[Ehxy's DonutSMP Mod] Could not save settings: " + String.valueOf(e));
        }
    }

    private static String digits(String s) {
        return s.startsWith("#") ? s.substring(1) : s;
    }

    public static boolean validHex(String s) {
        if (s == null) {
            return false;
        }
        String h = DonutPayConfig.digits(s);
        return h.length() == 6 && h.chars().allMatch(ch -> Character.digit(ch, 16) >= 0);
    }

    public static int rgb(String s) {
        return DonutPayConfig.validHex(s) ? Integer.parseInt(DonutPayConfig.digits(s), 16) : 0xFFFFFF;
    }

    public static String normalize(String s) {
        return "#" + DonutPayConfig.digits(s).toUpperCase(Locale.ROOT);
    }
}

