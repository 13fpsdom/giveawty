package com.donutpay;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Giveaway host panel: Twitch link + live chat, entries, join timer, draw / set winner, payout helpers. */
public class GiveawayScreen extends Screen {
    private static final int W = 440;
    private static final int H = 250;
    private static final int ROW = 10;
    private static final int LIST_ROWS = 8;
    private static final int CHAT_ROWS = 6;

    private final Screen parent;
    private final Ui.Anim anim = new Ui.Anim();
    private int px;
    private int py;
    private int scroll;
    private String link = DonutPayConfig.get().twitchChannel;
    private String winnerBox = "";
    private String amount = "";

    public GiveawayScreen(Screen parent) {
        super(Component.literal("Giveaway"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        px = (width - W) / 2;
        py = Math.max(2, (height - H) / 2);
        DonutPayConfig c = DonutPayConfig.get();
        addRenderableWidget(new Ui.Begin(width, height, anim, width / 2, height / 2, () -> 0.6));
        addRenderableWidget(new Ui.Panel(0, 0, width, height, this::paint));

        // --- Twitch link row
        Ui.AnimEditBox linkBox = new Ui.AnimEditBox(font, px + 10, py + 22, 296, 18, Component.literal("Twitch link"));
        linkBox.setMaxLength(120);
        linkBox.setHint(Component.literal("Paste your Twitch link, e.g. twitch.tv/yourname"));
        linkBox.setValue(link);
        linkBox.setResponder(v -> link = v);
        addRenderableWidget(linkBox);
        addRenderableWidget(new Ui.Btn(px + 312, py + 22, 118, 18,
            () -> TwitchChat.active() ? "Disconnect" : "Connect",
            () -> TwitchChat.active() ? 0xFF6060 : 0x7CFF3A,
            () -> {
                if (TwitchChat.active()) {
                    TwitchChat.disconnect();
                } else {
                    TwitchChat.connect(link);
                }
            }).delayed(30));

        // --- left column
        int lx = px + 10;
        int y = py + 56;
        Ui.AnimEditBox prize = new Ui.AnimEditBox(font, lx, y, 200, 17, Component.literal("Prize"));
        prize.setMaxLength(48);
        prize.setHint(Component.literal("Prize, e.g. 2 Dragon Heads"));
        prize.setValue(c.giveawayPrize);
        prize.setResponder(v -> c.giveawayPrize = v);
        addRenderableWidget(prize);

        y += 20;
        addRenderableWidget(new Ui.Btn(lx, y, 200, 17, () -> "Game: " + Giveaway.game, GTheme::accent,
            () -> minecraft.setScreenAndShow(new GamePickerScreen(this, true))).delayed(50));

        y += 20;
        addRenderableWidget(new Ui.Btn(lx, y, 22, 17, () -> "-", () -> 0xFFC400,
            () -> c.giveawayJoinSeconds = Mth.clamp(c.giveawayJoinSeconds - 30, 30, 900)).delayed(60));
        addRenderableWidget(new Ui.Btn(lx + 24, y, 152, 17, () -> "Join time: " + Giveaway.fmtTime(c.giveawayJoinSeconds * 1000L),
            () -> 0xFFFFFF, () -> { }).delayed(60));
        addRenderableWidget(new Ui.Btn(lx + 178, y, 22, 17, () -> "+", () -> 0xFFC400,
            () -> c.giveawayJoinSeconds = Mth.clamp(c.giveawayJoinSeconds + 30, 30, 900)).delayed(60));

        y += 20;
        addRenderableWidget(new Ui.Btn(lx, y, 22, 17, () -> "-", () -> 0xFFC400,
            () -> c.giveawayWinners = Mth.clamp(c.giveawayWinners - 1, 1, 10)).delayed(70));
        addRenderableWidget(new Ui.Btn(lx + 24, y, 152, 17, () -> "Winners: " + c.giveawayWinners,
            () -> 0xFFFFFF, () -> { }).delayed(70));
        addRenderableWidget(new Ui.Btn(lx + 178, y, 22, 17, () -> "+", () -> 0xFFC400,
            () -> c.giveawayWinners = Mth.clamp(c.giveawayWinners + 1, 1, 10)).delayed(70));

        y += 20;
        addRenderableWidget(new Ui.Btn(lx, y, 98, 17,
            () -> Giveaway.phase == Giveaway.Phase.JOINING ? "Close joins" : "Start giveaway",
            () -> Giveaway.phase == Giveaway.Phase.JOINING ? 0xFFC400 : 0x7CFF3A,
            () -> {
                if (Giveaway.phase == Giveaway.Phase.JOINING) {
                    Giveaway.closeJoins();
                } else {
                    Giveaway.start();
                }
            }).delayed(80));
        addRenderableWidget(new Ui.Btn(lx + 102, y, 98, 17, () -> "+30s", () -> 0xFFFFFF,
            () -> Giveaway.extend(30)).delayed(80));

        y += 20;
        addRenderableWidget(new Ui.Btn(lx, y, 98, 17,
            () -> GameInfo.random(Giveaway.game) ? "Draw winner" : "Play game", GTheme::accent,
            Giveaway::draw).delayed(90));
        addRenderableWidget(new Ui.Btn(lx + 102, y, 98, 17, () -> "Reroll", () -> 0xFF9F40,
            Giveaway::reroll).delayed(90));

        y += 20;
        Ui.AnimEditBox winBox = new Ui.AnimEditBox(font, lx, y, 130, 17, Component.literal("Winner"));
        winBox.setMaxLength(17);
        winBox.setHint(Component.literal("Minecraft name"));
        winBox.setValue(winnerBox);
        winBox.setResponder(v -> winnerBox = v);
        addRenderableWidget(winBox);
        addRenderableWidget(new Ui.Btn(lx + 134, y, 66, 17, () -> "Set winner", () -> 0xFFD700,
            () -> Giveaway.setWinner(winnerBox)).delayed(100));

        y += 20;
        addRenderableWidget(new Ui.Btn(lx, y, 98, 17, () -> "End giveaway", () -> 0xFF6060,
            Giveaway::end).delayed(110));
        addRenderableWidget(new Ui.Btn(lx + 102, y, 98, 17, () -> "Settings...", () -> 0xBBBBBB,
            () -> minecraft.setScreenAndShow(new GiveawaySettingsScreen(this))).delayed(110));

        // --- winner strip
        int sy = py + 224;
        addRenderableWidget(new Ui.Btn(px + 152, sy, 38, 17, () -> "Copy", () -> 0xFFFFFF, this::copyWinner).delayed(120));
        addRenderableWidget(new Ui.Btn(px + 194, sy, 46, 17, () -> "Order?", () -> 0x7CC8FF, this::checkOrder).delayed(120));
        Ui.AnimEditBox amt = new Ui.AnimEditBox(font, px + 244, sy, 70, 17, Component.literal("Amount"));
        amt.setMaxLength(12);
        amt.setHint(Component.literal("e.g. 174m"));
        amt.setValue(amount);
        amt.setResponder(v -> amount = v);
        addRenderableWidget(amt);
        addRenderableWidget(new Ui.Btn(px + 318, sy, 40, 17, () -> "Pay", () -> 0x7CFF3A, this::payWinner).delayed(120));
        addRenderableWidget(new Ui.Btn(px + 362, sy, 34, 17, () -> "Skip", () -> 0xFFC400, Giveaway::skipGame).delayed(120));
        addRenderableWidget(new Ui.Btn(px + 398, sy, 32, 17, () -> "Stop", () -> 0xFF6060, Giveaway::stopGame).delayed(120));

        addRenderableWidget(new Ui.End());
    }

    private String firstWinner() {
        return Giveaway.WINNERS.isEmpty() ? null : Giveaway.WINNERS.get(0);
    }

    private void copyWinner() {
        String w = firstWinner();
        if (w != null) {
            minecraft.keyboardHandler.setClipboard(w);
            Notices.push("Copied " + w, 0x7CFF3A);
        }
    }

    private void checkOrder() {
        String w = firstWinner();
        if (w == null || minecraft.player == null) {
            return;
        }
        String cmd = DonutPayConfig.get().giveawayOrderCommand.replace("{name}", w).trim();
        if (cmd.startsWith("/")) {
            cmd = cmd.substring(1);
        }
        minecraft.player.connection.sendCommand(cmd);
    }

    /** Sends /pay through the normal command path, so your existing pay-confirmation screen still applies. */
    private void payWinner() {
        String w = firstWinner();
        String amt = amount == null ? "" : amount.trim();
        if (w == null || amt.isEmpty() || minecraft.player == null) {
            Notices.push("Need a winner and an amount", 0xFF4040);
            return;
        }
        minecraft.player.connection.sendCommand("pay " + w + " " + amt);
    }

    private void paint(GuiGraphicsExtractor g, int mx, int my) {
        float a = Ui.globalAlpha;
        int accent = GTheme.accent();
        for (int k = 4; k >= 1; k--) {
            Gfx.rounded(g, px - k, py - k, W + 2 * k, H + 2 * k, Gfx.argb(a * 0.07f * (5 - k), accent));
        }
        Gfx.rounded(g, px, py, W, H, Gfx.argb(a * 0.95f, accent));
        Gfx.rounded(g, px + 2, py + 2, W - 4, H - 4, Gfx.argb(a, 0x080C18));
        Gfx.vgradient(g, px + 3, py + 4, W - 6, H - 8, Gfx.argb(a, 0x0E1630), Gfx.argb(a, 0x090E1E));

        Gfx.text(g, font, "GIVEAWAY", px + 10, py + 8, 1.1f, accent, a, true);
        String phase = switch (Giveaway.phase) {
            case IDLE -> "Idle";
            case JOINING -> "Joining  " + Giveaway.fmtTime(Giveaway.timeLeftMs());
            case CLOSED -> "Joins closed";
            case PLAYING -> "Game running";
            case DONE -> "Winner drawn";
        };
        String right = phase + "  |  " + Giveaway.ENTRIES.size() + " entered";
        Gfx.text(g, font, right, px + W - 10 - Gfx.width(font, right, 0.9f), py + 9, 0.9f, 0xDDE6F5, a, true);

        int stateColor = switch (TwitchChat.state()) {
            case CONNECTED -> 0x7CFF3A;
            case CONNECTING -> 0xFFC400;
            case ERROR -> 0xFF5050;
            default -> 0x8892A8;
        };
        Gfx.fitText(g, font, TwitchChat.status(), px + 10, py + 43, 0.8f, 420, stateColor, a);

        // entries
        List<String> keys = new ArrayList<>(Giveaway.ENTRIES.keySet());
        int ex = px + 220;
        int ey = py + 64;
        Gfx.text(g, font, "ENTRIES (" + keys.size() + ")", ex, py + 54, 0.8f, accent, a, true);
        Gfx.text(g, font, "click = winner  |  right-click = remove", ex + 70, py + 54, 0.65f, 0x6F7C99, a, true);
        Gfx.outline(g, ex - 2, ey - 2, 214, LIST_ROWS * ROW + 4, Gfx.argb(a * 0.35f, accent));
        scroll = Mth.clamp(scroll, 0, Math.max(0, keys.size() - LIST_ROWS));
        for (int i = 0; i < LIST_ROWS && scroll + i < keys.size(); i++) {
            String key = keys.get(scroll + i);
            String mc = Giveaway.ENTRIES.get(key);
            int ry = ey + i * ROW;
            boolean hot = mx >= ex && mx < ex + 210 && my >= ry && my < ry + ROW;
            if (hot) {
                g.fill(ex - 1, ry, ex + 211, ry + ROW, Gfx.argb(a * 0.25f, accent));
            }
            boolean won = Giveaway.WINNERS.contains(mc);
            Gfx.fitText(g, font, (key.startsWith("manual:") ? "* " : "") + mc, ex + 2, ry + 1, 0.85f, 100, won ? 0xFFD700 : 0xE8EEF9, a);
            if (!key.startsWith("manual:")) {
                Gfx.fitText(g, font, "@" + key, ex + 108, ry + 1, 0.7f, 98, 0x6F7C99, a);
            }
        }
        if (keys.isEmpty()) {
            Gfx.text(g, font, "No entries yet. Viewers type " + DonutPayConfig.get().giveawayJoinCommand + " <username>", ex + 2, ey + 3, 0.72f, 0x6F7C99, a, true);
        }

        // chat feed
        String head = TwitchChat.channel().isEmpty() ? "TWITCH CHAT" : "TWITCH CHAT  #" + TwitchChat.channel();
        Gfx.text(g, font, head, ex, py + 148, 0.8f, 0xB27CFF, a, true);
        int cy = py + 159;
        Gfx.outline(g, ex - 2, cy - 2, 214, CHAT_ROWS * ROW + 4, Gfx.argb(a * 0.35f, 0xB27CFF));
        List<TwitchChat.Msg> msgs = TwitchChat.recent(CHAT_ROWS);
        for (int i = 0; i < msgs.size(); i++) {
            TwitchChat.Msg m = msgs.get(i);
            int ry = cy + i * ROW;
            String name = m.display() + ": ";
            int nw = Gfx.width(font, name, 0.8f);
            Gfx.text(g, font, name, ex + 1, ry + 1, 0.8f, m.rgb(), a, true);
            Gfx.fitText(g, font, m.text(), ex + 1 + nw, ry + 1, 0.8f, 208 - nw, 0xE8EEF9, a);
        }

        // winner strip
        int sy = py + 224;
        String w;
        if (Giveaway.phase == Giveaway.Phase.DONE) {
            w = Giveaway.spinning() ? Giveaway.spinName() : String.join(", ", Giveaway.WINNERS);
        } else if (Giveaway.phase == Giveaway.Phase.PLAYING) {
            com.donutpay.games.GameEvent ev = Giveaway.RUNNER.latest();
            w = ev == null ? "..." : ev.text();
        } else {
            w = "-";
        }
        Gfx.text(g, font, "Winner:", px + 10, sy + 5, 0.85f, 0x8892A8, a, true);
        int wc = Giveaway.spinning() ? Gfx.rainbow(System.currentTimeMillis(), 0f) : 0xFFD700;
        Gfx.fitText(g, font, w, px + 52, sy + 4, 1.0f, 96, wc, a);
    }

    private boolean inList(double mx, double my) {
        int ex = px + 220;
        int ey = py + 64;
        return mx >= ex && mx < ex + 210 && my >= ey && my < ey + LIST_ROWS * ROW;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) {
            return true;
        }
        if (inList(event.x(), event.y())) {
            int row = (int) ((event.y() - (py + 64)) / ROW) + scroll;
            List<String> keys = new ArrayList<>(Giveaway.ENTRIES.keySet());
            if (row >= 0 && row < keys.size()) {
                String key = keys.get(row);
                if (event.button() == 1) {
                    Giveaway.remove(key);
                } else if (event.button() == 0) {
                    Giveaway.setWinner(Giveaway.ENTRIES.get(key));
                }
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (inList(mx, my)) {
            scroll -= (int) Math.signum(sy);
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        DonutPayConfig.save();
        anim.startClose(() -> minecraft.setScreenAndShow(parent));
    }
}
