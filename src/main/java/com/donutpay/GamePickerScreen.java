package com.donutpay;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** "PICK A GAME" menu, laid out from the reference screenshot (3 columns, 170x24 buttons, cyan glow frame). */
public class GamePickerScreen extends Screen {
    // layout in "design pixels" (measured from the screenshot)
    private static final int BW = 170;
    private static final int BH = 24;
    private static final int GX = 5;
    private static final int PAD = 15;
    private static final int TOP = 43;
    private static final float PITCH = 30.6f;
    private static final int PW = PAD * 2 + BW * 3 + GX * 2;

    private final Screen parent;
    private final boolean returnOnPick;
    private final List<List<String>> cols = GameList.columns();
    private final int rows;
    private final int ph;
    private float[] hov;
    private String selected;
    private float scale = 1f;
    private float ox;
    private float oy;
    private long openedAt;
    private long lastFrame;

    public GamePickerScreen(Screen parent) {
        this(parent, false);
    }

    /** returnOnPick: just select the game and go back to the parent (used from the giveaway panel). */
    public GamePickerScreen(Screen parent, boolean returnOnPick) {
        super(Component.literal("Pick a game"));
        this.parent = parent;
        this.returnOnPick = returnOnPick;
        int r = 0;
        for (List<String> c : cols) {
            r = Math.max(r, c.size());
        }
        this.rows = r;
        this.ph = TOP + (int) (rows * PITCH) + 28;
    }

    @Override
    protected void init() {
        int total = 0;
        for (List<String> c : cols) {
            total += c.size();
        }
        hov = new float[total];
        if (selected == null) {
            selected = GameList.all(cols).contains(Giveaway.game) ? Giveaway.game : cols.get(0).get(0);
        }
        openedAt = System.currentTimeMillis();
        lastFrame = openedAt;
        layout();
    }

    private void layout() {
        float user = Mth.clamp(DonutPayConfig.get().giveawayGuiScale, 50, 150) / 100f;
        scale = Math.min(user, Math.min(width * 0.94f / PW, height * 0.94f / ph));
        ox = (width - PW * scale) / 2f;
        oy = (height - ph * scale) / 2f;
    }

    @Override
    public void resize(int w, int h) {
        super.resize(w, h);
    }

    private int bx(int col) {
        return PAD + col * (BW + GX);
    }

    private int by(int row) {
        return TOP + (int) (row * PITCH);
    }

    /** Returns the game under the (screen-space) mouse, or null. */
    private String hit(double mx, double my) {
        double lx = (mx - ox) / scale;
        double ly = (my - oy) / scale;
        for (int c = 0; c < cols.size(); c++) {
            for (int r = 0; r < cols.get(c).size(); r++) {
                int x = bx(c);
                int y = by(r);
                if (lx >= x && lx < x + BW && ly >= y && ly < y + BH) {
                    return cols.get(c).get(r);
                }
            }
        }
        return null;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        layout();
        DonutPayConfig cfg = DonutPayConfig.get();
        long now = System.currentTimeMillis();
        float dt = Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        int accent = GTheme.accent();

        String over = hit(mouseX, mouseY);
        if (over != null) {
            selected = over;
        }
        float intro = cfg.giveawayAnimations ? Ui.easeOut(Math.min(1f, (now - openedAt) / 220f)) : 1f;
        float a = intro;
        float s = scale * (0.94f + 0.06f * intro);
        float cx = ox + PW * scale / 2f;
        float cy = oy + ph * scale / 2f;

        g.pose().pushMatrix();
        g.pose().translate(cx - PW * s / 2f, cy - ph * s / 2f);
        g.pose().scale(s, s);

        // glow + frame
        for (int k = 5; k >= 1; k--) {
            Gfx.rounded(g, -k, -k, PW + 2 * k, ph + 2 * k, Gfx.argb(a * 0.07f * (6 - k) / 5f, accent));
        }
        Gfx.rounded(g, 0, 0, PW, ph, Gfx.argb(a * 0.95f, accent));
        Gfx.rounded(g, 2, 2, PW - 4, ph - 4, Gfx.argb(a, 0x080C18));
        Gfx.vgradient(g, 3, 4, PW - 6, ph - 8, Gfx.argb(a, 0x0E1630), Gfx.argb(a, 0x090E1E));
        Gfx.outline(g, 5, 5, PW - 10, ph - 10, Gfx.argb(a * 0.18f, accent));

        if (cfg.giveawayParticles) {
            for (int k = 0; k < 22; k++) {
                float speed = 28f + (k % 7) * 9f;
                int x = 8 + (k * 53) % (PW - 16);
                int y = ph - (int) (((now / 1000f) * speed + k * 37f) % ph);
                g.fill(x, y, x + 2, y + 2, Gfx.argb(a * 0.18f, accent));
            }
        }

        // title
        String title = "PICK A GAME";
        float ts = 1.7f;
        Gfx.text(g, font, title, (PW - Gfx.width(font, title, ts)) / 2, 11, ts, accent, a, true);

        // buttons
        int idx = 0;
        for (int c = 0; c < cols.size(); c++) {
            for (int r = 0; r < cols.get(c).size(); r++, idx++) {
                String name = cols.get(c).get(r);
                float target = name.equals(selected) ? 1f : 0f;
                float step = cfg.giveawayAnimations ? Math.min(1f, dt * 14f) : 1f;
                hov[idx] += (target - hov[idx]) * step;
                drawButton(g, bx(c), by(r), name, hov[idx], accent, a, cfg.giveawayHoverGlow);
            }
        }

        // description of the selected game, in the free space under columns 2 and 3
        if (selected != null) {
            int tx = bx(1) + 2;
            int ty = by(rows - 1) + 2;
            Gfx.text(g, font, selected, tx, ty, 0.9f, accent, a, true);
            Gfx.fitText(g, font, GameInfo.blurb(selected), tx, ty + 12, 0.75f, BW * 2 + GX - 4, 0x9AA6C0, a);
            String mode = GameInfo.mode(selected) + (GameInfo.builtIn(selected) ? "" : " (custom game)");
            Gfx.text(g, font, mode, tx, ty + 22, 0.7f, 0x6F7C99, a, true);
        }
        g.pose().popMatrix();
    }

    private void drawButton(GuiGraphicsExtractor g, int x, int y, String name, float h, int accent, float a, boolean glow) {
        if (glow && h > 0.02f) {
            Gfx.rounded(g, x - 2, y - 2, BW + 4, BH + 4, Gfx.argb(a * 0.22f * h, accent));
        }
        int border = Gfx.lerp(0x2A3556, accent, h) & 0xFFFFFF;
        Gfx.rounded(g, x, y, BW, BH, Gfx.argb(a, border));
        int top = Gfx.lerp(0x1A2340, accent, h) & 0xFFFFFF;
        int bot = Gfx.lerp(0x10172B, Gfx.shade(accent, -12), h) & 0xFFFFFF;
        Gfx.vgradient(g, x + 1, y + 1, BW - 2, BH - 2, Gfx.argb(a, top), Gfx.argb(a, bot));
        boolean on = h > 0.5f;
        int fg = Gfx.lerp(0xE8EEF9, 0x06202A, h) & 0xFFFFFF;
        String label = on ? "> " + name : name;
        int tw = (int) Math.ceil(font.width(label));
        int maxW = BW - 8;
        float sc = tw > maxW ? (float) maxW / tw : 1f;
        int drawW = (int) (tw * sc);
        Gfx.text(g, font, label, x + (BW - drawW) / 2, y + (int) ((BH - 8 * sc) / 2f), sc, fg, a, !on);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            String game = hit(event.x(), event.y());
            if (game != null) {
                Giveaway.selectGame(game);
                Sounds.play("pling");
                minecraft.setScreenAndShow(returnOnPick ? parent : new GiveawayScreen(this));
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        minecraft.setScreenAndShow(parent);
    }
}
