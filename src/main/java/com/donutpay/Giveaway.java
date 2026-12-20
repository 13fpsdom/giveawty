package com.donutpay;

import com.donutpay.games.GameDef;
import com.donutpay.games.GameResult;
import com.donutpay.games.GameRunner;
import com.donutpay.games.GameSimulator;
import com.donutpay.games.GameType;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;

/** Giveaway state machine. All methods run on the client thread. */
final class Giveaway {
    enum Phase { IDLE, JOINING, CLOSED, PLAYING, DONE }

    static final long SPIN_MS = 4000L;
    private static final Pattern MC_NAME = Pattern.compile("^[A-Za-z0-9_.]{3,17}$");
    private static final SecureRandom RNG = new SecureRandom();

    /** Plays the selected game client-side, one client tick at a time. */
    static final GameRunner RUNNER = new GameRunner(new GameSimulator());

    static Phase phase = Phase.IDLE;
    static String game = "Raffle";
    static long endsAt;
    static long spinStart;
    static boolean announced;
    /** key (twitch login or "manual:name") -> Minecraft username */
    static final LinkedHashMap<String, String> ENTRIES = new LinkedHashMap<>();
    static final List<String> WINNERS = new ArrayList<>();
    private static final Set<String> EXCLUDED = new HashSet<>();

    private Giveaway() {
    }

    static void init() {
        DonutPayConfig c = DonutPayConfig.get();
        if (c.giveawayLastGame != null && !c.giveawayLastGame.isEmpty()) {
            game = c.giveawayLastGame;
        }
    }

    static void selectGame(String name) {
        game = name;
        DonutPayConfig c = DonutPayConfig.get();
        c.giveawayLastGame = name;
        DonutPayConfig.save();
    }

    static boolean start() {
        if (phase == Phase.JOINING || phase == Phase.PLAYING) {
            return false;
        }
        RUNNER.cancel();
        RUNNER.reset();
        ENTRIES.clear();
        WINNERS.clear();
        EXCLUDED.clear();
        announced = false;
        phase = Phase.JOINING;
        endsAt = System.currentTimeMillis() + DonutPayConfig.get().giveawayJoinSeconds * 1000L;
        Notices.push("Giveaway started: " + game, 0x19D3EC);
        sound("pling");
        return true;
    }

    static void extend(int seconds) {
        long now = System.currentTimeMillis();
        if (phase == Phase.JOINING) {
            endsAt += seconds * 1000L;
        } else if (phase == Phase.CLOSED) {
            phase = Phase.JOINING;
            endsAt = now + seconds * 1000L;
        }
    }

    static void closeJoins() {
        if (phase == Phase.JOINING) {
            phase = Phase.CLOSED;
            Notices.push("Joining closed: " + ENTRIES.size() + " entered", 0xFFC400);
            sound("bell");
        }
    }

    /** Entrants who may still win (unique Minecraft names, minus anyone excluded by a reroll). */
    private static List<String> eligiblePool() {
        List<String> pool = new ArrayList<>();
        for (String name : ENTRIES.values()) {
            if (!EXCLUDED.contains(name.toLowerCase(Locale.ROOT)) && !pool.contains(name)) {
                pool.add(name);
            }
        }
        return pool;
    }

    /** The game definition for the selected game (unknown or user-added games get a generic knockout). */
    static GameDef currentDef() {
        return GameInfo.def(game);
    }

    /**
     * Runs the selected game. Raffle, Spin the Wheel and the Casino are instant draws with the name roll;
     * every other game is simulated on the client with a play-by-play before the winner is announced.
     */
    static boolean draw() {
        GameType t = currentDef().type();
        return (t == GameType.DRAW || t == GameType.WHEEL) ? drawRandom() : play();
    }

    /** Plays the selected game as a timed client-side simulation using the entrants' names. */
    static boolean play() {
        if (phase == Phase.IDLE || phase == Phase.PLAYING) {
            return false;
        }
        List<String> pool = eligiblePool();
        if (pool.isEmpty()) {
            // leave joining open so entrants can still arrive
            Notices.push("No eligible entries to play with", 0xFF4040);
            return false;
        }
        if (phase == Phase.JOINING) {
            closeJoins();
        }
        int n = Math.min(DonutPayConfig.get().giveawayWinners, pool.size());
        GameDef def = currentDef();
        Phase before = phase;
        phase = Phase.PLAYING;
        WINNERS.clear();
        announced = false;
        RUNNER.reset();
        try {
            RUNNER.start(def, pool, n, Giveaway::onGameFinished);
        } catch (RuntimeException e) {
            phase = before;
            Notices.push("Could not start " + def.name(), 0xFF4040);
            return false;
        }
        Notices.push(def.name() + " has started with " + pool.size() + " players", 0x19D3EC);
        sound("pling");
        return true;
    }

    private static void onGameFinished(GameResult r) {
        if (phase != Phase.PLAYING) {
            return;
        }
        WINNERS.clear();
        WINNERS.addAll(r.winners());
        phase = Phase.DONE;
        spinStart = 0L; // the game was the reveal, so announce right away
        announced = false;
    }

    /** Jumps to the end of a running game. The winners were fixed when it started, so they do not change. */
    static void skipGame() {
        if (phase == Phase.PLAYING) {
            RUNNER.skip();
        }
    }

    /** Stops a running game without picking a winner. Entries are kept so it can be played again. */
    static void stopGame() {
        if (phase == Phase.PLAYING) {
            RUNNER.cancel();
            RUNNER.reset();
            phase = Phase.CLOSED;
            Notices.push("Game stopped", 0xFFC400);
        }
    }

    static boolean drawRandom() {
        if (phase == Phase.IDLE || phase == Phase.PLAYING) {
            return false;
        }
        if (phase == Phase.JOINING) {
            closeJoins();
        }
        List<String> pool = eligiblePool();
        if (pool.isEmpty()) {
            Notices.push("No eligible entries to draw", 0xFF4040);
            return false;
        }
        Collections.shuffle(pool, RNG);
        int n = Math.min(DonutPayConfig.get().giveawayWinners, pool.size());
        WINNERS.clear();
        WINNERS.addAll(pool.subList(0, n));
        beginSpin();
        return true;
    }

    /** Excludes the current winner(s) and draws again from the remaining entrants. */
    static boolean reroll() {
        if (phase == Phase.PLAYING) {
            return false;
        }
        for (String w : WINNERS) {
            EXCLUDED.add(w.toLowerCase(Locale.ROOT));
        }
        return draw();
    }

    /** For server-decided games: the host records who won. */
    static boolean setWinner(String mcName) {
        String n = mcName == null ? "" : mcName.trim();
        if (!MC_NAME.matcher(n).matches()) {
            Notices.push("Not a valid Minecraft username", 0xFF4040);
            return false;
        }
        if (phase == Phase.PLAYING) {
            RUNNER.cancel();
            RUNNER.reset();
        }
        if (phase == Phase.IDLE || phase == Phase.PLAYING) {
            phase = Phase.CLOSED;
        }
        if (phase == Phase.JOINING) {
            closeJoins();
        }
        WINNERS.clear();
        WINNERS.add(n);
        beginSpin();
        spinStart = 0L;
        return true;
    }

    static void end() {
        RUNNER.cancel();
        RUNNER.reset();
        phase = Phase.IDLE;
        ENTRIES.clear();
        WINNERS.clear();
        EXCLUDED.clear();
        announced = false;
    }

    static boolean remove(String key) {
        return ENTRIES.remove(key) != null;
    }

    static boolean addManual(String mcName) {
        String n = mcName == null ? "" : mcName.trim();
        if (phase != Phase.JOINING && phase != Phase.CLOSED) {
            return false;
        }
        if (!MC_NAME.matcher(n).matches() || ENTRIES.containsValue(n)) {
            return false;
        }
        ENTRIES.put("manual:" + n.toLowerCase(Locale.ROOT), n);
        return true;
    }

    private static void beginSpin() {
        phase = Phase.DONE;
        spinStart = System.currentTimeMillis();
        announced = false;
    }

    /** Called for every Twitch chat message (client thread). */
    static void onChat(TwitchChat.Msg m) {
        if (phase != Phase.JOINING) {
            return;
        }
        DonutPayConfig c = DonutPayConfig.get();
        String cmd = c.giveawayJoinCommand.toLowerCase(Locale.ROOT);
        String text = m.text().trim();
        if (!text.toLowerCase(Locale.ROOT).startsWith(cmd)) {
            return;
        }
        String rest = text.substring(cmd.length());
        if (!rest.isEmpty() && !Character.isWhitespace(rest.charAt(0))) {
            return;
        }
        rest = rest.trim();
        String mc = rest.isEmpty() ? "" : rest.split("\\s+")[0];
        if (mc.isEmpty()) {
            if (!c.giveawayJoinBare) {
                return;
            }
            mc = m.login();
        }
        if (!MC_NAME.matcher(mc).matches()) {
            return;
        }
        boolean had = ENTRIES.containsKey(m.login());
        if (had && !c.giveawayAllowChange) {
            return;
        }
        for (Map.Entry<String, String> e : ENTRIES.entrySet()) {
            if (e.getValue().equalsIgnoreCase(mc) && !e.getKey().equals(m.login())) {
                return; // that Minecraft name is already entered by someone else
            }
        }
        ENTRIES.put(m.login(), mc);
        if (c.giveawayJoinNotices && !had) {
            Notices.push(m.display() + " joined as " + mc, 0x7CFF3A);
        }
    }

    static void tick() {
        long now = System.currentTimeMillis();
        if (phase == Phase.JOINING && now >= endsAt) {
            closeJoins();
            if (DonutPayConfig.get().giveawayAutoDraw) {
                draw();
            }
        }
        if (phase == Phase.PLAYING) {
            RUNNER.tick();
        }
        if (phase == Phase.DONE && !announced && now >= spinStart + SPIN_MS && !WINNERS.isEmpty()) {
            announced = true;
            String names = String.join(", ", WINNERS);
            Notices.push("WINNER: " + names, 0xFFD700);
            sound("totem");
            if (DonutPayConfig.get().giveawayCopyWinner) {
                Minecraft.getInstance().keyboardHandler.setClipboard(WINNERS.get(0));
            }
        }
    }

    static long timeLeftMs() {
        return phase == Phase.JOINING ? Math.max(0L, endsAt - System.currentTimeMillis()) : 0L;
    }

    static boolean spinning() {
        return phase == Phase.DONE && spinStart > 0L && System.currentTimeMillis() < spinStart + SPIN_MS;
    }

    /** Decelerating name roll shown while the draw animates. */
    static String spinName() {
        List<String> names = new ArrayList<>(ENTRIES.values());
        if (names.isEmpty()) {
            return WINNERS.isEmpty() ? "" : WINNERS.get(0);
        }
        float p = Math.min(1f, (System.currentTimeMillis() - spinStart) / (float) SPIN_MS);
        float s = 1f - (1f - p) * (1f - p) * (1f - p);
        int tick = (int) (s * 48f);
        return names.get(tick % names.size());
    }

    static String fmtTime(long ms) {
        long s = (ms + 999L) / 1000L;
        return String.format(Locale.ROOT, "%d:%02d", s / 60L, s % 60L);
    }

    private static void sound(String key) {
        if (DonutPayConfig.get().giveawaySounds) {
            Sounds.play(key);
        }
    }
}
