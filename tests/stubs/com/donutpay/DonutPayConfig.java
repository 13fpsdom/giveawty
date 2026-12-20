package com.donutpay;
public final class DonutPayConfig {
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
    public String twitchChannel = "";
    public boolean twitchAutoConnect = true;
    public boolean limitsHud = false;
    public String limitMin = "250M";
    public String limitMax = "25B";
    public java.util.List<String> giveawayExtraGames = new java.util.ArrayList<>();
    public java.util.List<String> giveawayHiddenGames = new java.util.ArrayList<>();
    private static final DonutPayConfig I = new DonutPayConfig();
    public static DonutPayConfig get() { return I; }
    public static void save() { }
}
