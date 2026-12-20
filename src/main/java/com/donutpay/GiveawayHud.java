package com.donutpay;

import java.util.List;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** On-screen elements for stream capture: join instructions, countdown, winner banner, Twitch chat, pay limits. */
final class GiveawayHud {
    private GiveawayHud() {
    }

    static void render(GuiGraphicsExtractor g, DeltaTracker dt) {
        DonutPayConfig c = DonutPayConfig.get();
        Minecraft mc = Minecraft.getInstance();
        // F1 (hide GUI) already skips every HUD element, so no extra check is needed here.
        int sw = g.guiWidth();
        long now = System.currentTimeMillis();
        int accent = GTheme.accent();

        if (c.limitsHud) {
            String t = "Min " + c.limitMin + "  |  Max " + c.limitMax;
            int w = mc.font.width(t) + 10;
            Gfx.rounded(g, 4, 4, w, 14, Gfx.argb(0.7f, 0x0B0F1C));
            g.fill(4, 6, 6, 16, Gfx.argb(1f, accent));
            Gfx.text(g, mc.font, t, 9, 8, 1.0f, 0xFFFFFF, 1f, true);
        }

        if (c.giveawayHud && Giveaway.phase != Giveaway.Phase.IDLE) {
            List<String> lines = new java.util.ArrayList<>();
            int[] colors;
            if (Giveaway.phase == Giveaway.Phase.DONE) {
                String w = Giveaway.spinning() ? Giveaway.spinName() : String.join(", ", Giveaway.WINNERS);
                lines.add("WINNER");
                lines.add(w);
                if (!c.giveawayPrize.isBlank()) {
                    lines.add("Prize: " + c.giveawayPrize);
                }
                colors = new int[] {0xFFD700, Giveaway.spinning() ? Gfx.rainbow(now, 0f) : 0xFFFFFF, 0xBBBBBB};
            } else if (Giveaway.phase == Giveaway.Phase.PLAYING) {
                lines.add(Giveaway.game.toUpperCase(java.util.Locale.ROOT));
                if (!c.giveawayPrize.isBlank()) {
                    lines.add("Winner gets: " + c.giveawayPrize);
                }
                List<com.donutpay.games.GameEvent> feed = Giveaway.RUNNER.feed();
                int from = Math.max(0, feed.size() - 6);
                int[] cols = new int[2 + feed.size() - from];
                cols[0] = accent;
                cols[1] = 0xBBBBBB;
                for (int i = from; i < feed.size(); i++) {
                    com.donutpay.games.GameEvent ev = feed.get(i);
                    lines.add(ev.text());
                    cols[2 + i - from] = switch (ev.kind()) {
                        case ELIMINATED -> 0xFF7070;
                        case FINISH, ADVANCE -> 0x7CFF3A;
                        case WINNER -> 0xFFD700;
                        default -> 0xDDE6F5;
                    };
                }
                colors = cols;
            } else {
                lines.add("GIVEAWAY: " + Giveaway.game);
                if (!c.giveawayPrize.isBlank()) {
                    lines.add("Winner gets: " + c.giveawayPrize);
                }
                if (Giveaway.phase == Giveaway.Phase.JOINING) {
                    String where = TwitchChat.channel().isEmpty() ? "chat" : "twitch.tv/" + TwitchChat.channel();
                    lines.add("Type " + c.giveawayJoinCommand + " <your username> in " + where);
                    lines.add("Time left " + Giveaway.fmtTime(Giveaway.timeLeftMs()) + "   |   " + Giveaway.ENTRIES.size() + " joined");
                } else {
                    lines.add("Joining closed   |   " + Giveaway.ENTRIES.size() + " joined");
                }
                colors = new int[] {accent, 0xFFFFFF, 0xDDE6F5, 0xFFC400};
            }
            int wmax = 0;
            for (String l : lines) {
                wmax = Math.max(wmax, mc.font.width(l));
            }
            if (Giveaway.phase == Giveaway.Phase.PLAYING) {
                wmax = Math.max(wmax, 170);
            }
            int w = wmax + 16;
            int h = lines.size() * 11 + 8;
            int x = sw - w - 6;
            int y = 6;
            for (int k = 3; k >= 1; k--) {
                Gfx.rounded(g, x - k, y - k, w + 2 * k, h + 2 * k, Gfx.argb(0.05f * (4 - k), accent));
            }
            Gfx.rounded(g, x, y, w, h, Gfx.argb(0.85f, accent));
            Gfx.rounded(g, x + 1, y + 1, w - 2, h - 2, Gfx.argb(0.92f, 0x0A0F1E));
            for (int i = 0; i < lines.size(); i++) {
                int col = colors[Math.min(i, colors.length - 1)];
                Gfx.text(g, mc.font, lines.get(i), x + 8, y + 5 + i * 11, 1.0f, col, 1f, true);
            }
            if (Giveaway.phase == Giveaway.Phase.JOINING) {
                long total = c.giveawayJoinSeconds * 1000L;
                float p = Math.min(1f, Giveaway.timeLeftMs() / (float) Math.max(1L, total + 1L));
                g.fill(x + 4, y + h - 3, x + 4 + (int) ((w - 8) * p), y + h - 1, Gfx.argb(1f, accent));
            }
        }

        if (c.giveawayChatHud && TwitchChat.active()) {
            List<TwitchChat.Msg> msgs = TwitchChat.recent(c.giveawayChatLines);
            int y = g.guiHeight() / 2 - msgs.size() * 5;
            for (TwitchChat.Msg m : msgs) {
                long age = now - m.ms();
                float a = age > 45000L ? Math.max(0.15f, 1f - (age - 45000L) / 15000f) : 1f;
                String name = m.display() + ": ";
                String text = Gfx.width(mc.font, m.text(), 1f) > 190 ? m.text().substring(0, Math.min(m.text().length(), 32)) + "..." : m.text();
                int w = mc.font.width(name) + mc.font.width(text) + 8;
                Gfx.rounded(g, 4, y - 1, w, 11, Gfx.argb(0.55f * a, 0x0B0F1C));
                Gfx.text(g, mc.font, name, 7, y + 1, 1f, m.rgb(), a, true);
                Gfx.text(g, mc.font, text, 7 + mc.font.width(name), y + 1, 1f, 0xFFFFFF, a, true);
                y += 12;
            }
        }
    }
}
