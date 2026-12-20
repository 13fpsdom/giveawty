package com.donutpay;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Giveaway / game-menu settings. Everything here is saved to the mod config immediately. */
public class GiveawaySettingsScreen extends Screen {
    private static final int W = 380;
    private static final int H = 214;

    private final Screen parent;
    private final Ui.Anim anim = new Ui.Anim();
    private int px;
    private int py;

    public GiveawaySettingsScreen(Screen parent) {
        super(Component.literal("Giveaway settings"));
        this.parent = parent;
    }

    private record Row(String label, BooleanSupplier on, Runnable flip) {
    }

    @Override
    protected void init() {
        px = (width - W) / 2;
        py = Math.max(2, (height - H) / 2);
        DonutPayConfig c = DonutPayConfig.get();
        addRenderableWidget(new Ui.Begin(width, height, anim, width / 2, height / 2, () -> 0.6));
        addRenderableWidget(new Ui.Panel(0, 0, width, height, this::paint));

        List<Row> rows = new ArrayList<>();
        rows.add(new Row("Join overlay HUD", () -> c.giveawayHud, () -> c.giveawayHud = !c.giveawayHud));
        rows.add(new Row("Twitch chat HUD", () -> c.giveawayChatHud, () -> c.giveawayChatHud = !c.giveawayChatHud));
        rows.add(new Row("Join notices", () -> c.giveawayJoinNotices, () -> c.giveawayJoinNotices = !c.giveawayJoinNotices));
        rows.add(new Row("Bare !join uses Twitch name", () -> c.giveawayJoinBare, () -> c.giveawayJoinBare = !c.giveawayJoinBare));
        rows.add(new Row("Entrants may change name", () -> c.giveawayAllowChange, () -> c.giveawayAllowChange = !c.giveawayAllowChange));
        rows.add(new Row("Auto-play when joins close", () -> c.giveawayAutoDraw, () -> c.giveawayAutoDraw = !c.giveawayAutoDraw));
        rows.add(new Row("Copy winner to clipboard", () -> c.giveawayCopyWinner, () -> c.giveawayCopyWinner = !c.giveawayCopyWinner));
        rows.add(new Row("Sounds", () -> c.giveawaySounds, () -> c.giveawaySounds = !c.giveawaySounds));
        rows.add(new Row("Animations", () -> c.giveawayAnimations, () -> c.giveawayAnimations = !c.giveawayAnimations));
        rows.add(new Row("Particles", () -> c.giveawayParticles, () -> c.giveawayParticles = !c.giveawayParticles));
        rows.add(new Row("Button hover glow", () -> c.giveawayHoverGlow, () -> c.giveawayHoverGlow = !c.giveawayHoverGlow));
        rows.add(new Row("Auto-connect Twitch on start", () -> c.twitchAutoConnect, () -> c.twitchAutoConnect = !c.twitchAutoConnect));
        rows.add(new Row("Pay limits HUD (top-left)", () -> c.limitsHud, () -> c.limitsHud = !c.limitsHud));

        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            int col = i % 2;
            int row = i / 2;
            int x = px + 10 + col * 182;
            int y = py + 30 + row * 20;
            IntSupplier color = () -> r.on().getAsBoolean() ? 0x7CFF3A : 0xFF6060;
            addRenderableWidget(new Ui.Btn(x, y, 178, 17,
                () -> r.label() + ": " + (r.on().getAsBoolean() ? "ON" : "OFF"), color,
                () -> {
                    r.flip().run();
                    DonutPayConfig.save();
                }).delayed(20 + i * 12));
        }
        int idx = rows.size();
        int x = px + 10 + (idx % 2) * 182;
        int y = py + 30 + (idx / 2) * 20;
        addRenderableWidget(new Ui.Btn(x, y, 178, 17, () -> "Theme: " + c.giveawayTheme, GTheme::accent, () -> {
            c.giveawayTheme = GTheme.next(c.giveawayTheme);
            DonutPayConfig.save();
        }).delayed(200));
        y = py + 30 + (idx / 2 + 1) * 20;
        addRenderableWidget(new Ui.Btn(px + 10, y, 178, 17, () -> "Menu scale: " + c.giveawayGuiScale + "%", () -> 0xFFC400, () -> {
            c.giveawayGuiScale = c.giveawayGuiScale >= 130 ? 70 : c.giveawayGuiScale + 10;
            DonutPayConfig.save();
        }).delayed(210));
        addRenderableWidget(new Ui.Btn(px + 192, y, 178, 17, () -> "Chat HUD lines: " + c.giveawayChatLines, () -> 0xFFC400, () -> {
            c.giveawayChatLines = c.giveawayChatLines >= 12 ? 3 : c.giveawayChatLines + 1;
            DonutPayConfig.save();
        }).delayed(220));
        addRenderableWidget(new Ui.Btn(px + W / 2 - 50, py + H - 24, 100, 17, () -> "Done", () -> 0xFFFFFF, this::onClose).delayed(240));
        addRenderableWidget(new Ui.End());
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
        Gfx.text(g, font, "GIVEAWAY SETTINGS", px + 10, py + 10, 1.1f, accent, a, true);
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
