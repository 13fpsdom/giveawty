package com.donutpay.games;

import com.donutpay.games.GameEvent.Kind;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.random.RandomGenerator;

/**
 * Runs a game to completion in one call and returns the winner(s) plus a timed play-by-play.
 *
 * <p>Fairness: every game is built so each entrant has exactly the same chance of winning.
 * Elimination picks victims uniformly, races give every player the same speed distribution,
 * and brackets weight each match by how many players each side represents, so byes give no
 * advantage. Entrant order never matters because every game starts with a shuffle.
 *
 * <p>This is a client-side show: nothing here touches the server or other players. The real
 * Minecraft users are just names being fed through the simulation.
 */
public final class GameSimulator {
    public static final int TICKS_PER_SECOND = 20;

    private final RandomGenerator rng;

    public GameSimulator() {
        this(new SecureRandom());
    }

    public GameSimulator(RandomGenerator rng) {
        this.rng = rng;
    }

    /** Removes blanks and case-insensitive duplicates, keeping the first spelling and order. */
    public static List<String> cleanEntrants(List<String> raw) {
        Map<String, String> seen = new LinkedHashMap<>();
        if (raw != null) {
            for (String s : raw) {
                if (s == null) continue;
                String t = s.strip();
                if (!t.isEmpty()) seen.putIfAbsent(t.toLowerCase(), t);
            }
        }
        return new ArrayList<>(seen.values());
    }

    /**
     * @param winnerCount how many winners are wanted; clamped to 1..entrant count
     * @throws IllegalArgumentException if nobody entered
     */
    public GameResult run(GameDef game, List<String> entrants, int winnerCount) {
        List<String> players = cleanEntrants(entrants);
        if (players.isEmpty()) throw new IllegalArgumentException("Nobody has joined yet.");
        int n = Math.max(1, Math.min(winnerCount, players.size()));
        Collections.shuffle(players, rng);

        Timeline tl = new Timeline();
        tl.add(0, Kind.START, game.name() + " starts with " + players.size() + " player"
            + (players.size() == 1 ? "" : "s") + ".", players.size());

        List<String> winners;
        if (players.size() == 1) {
            winners = new ArrayList<>(players);
            tl.add(40, Kind.INFO, "Only one player joined.", 1);
        } else {
            winners = switch (game.type()) {
                case DRAW -> draw(players, n, tl);
                case WHEEL -> wheel(players, n, tl);
                case ELIMINATION -> elimination(game, players, n, tl);
                case RACE -> race(game, players, n, tl);
                case BRACKET -> bracket(game, players, n, tl);
            };
        }

        int end = tl.lastTick() + 40;
        for (int i = 0; i < winners.size(); i++) {
            tl.add(end + i * 20, Kind.WINNER, "#" + (i + 1) + " " + winners.get(i) + " wins!", winners.size());
        }
        tl.events.sort(java.util.Comparator.comparingInt(GameEvent::tick));
        return new GameResult(game, List.copyOf(winners), List.copyOf(tl.events), tl.lastTick());
    }

    // ------------------------------------------------------------------ DRAW

    private List<String> draw(List<String> players, int n, Timeline tl) {
        tl.add(40, Kind.INFO, "Drawing names...", players.size());
        return new ArrayList<>(players.subList(0, n)); // already uniformly shuffled
    }

    // ----------------------------------------------------------------- WHEEL

    private List<String> wheel(List<String> players, int n, Timeline tl) {
        List<String> pool = new ArrayList<>(players);
        List<String> winners = new ArrayList<>();
        int t = 40;
        for (int spin = 1; spin <= n; spin++) {
            Collections.shuffle(pool, rng);
            String winner = pool.remove(pool.size() - 1);
            tl.add(t, Kind.INFO, n > 1 ? "Spin " + spin + " of " + n + "..." : "The wheel is spinning...", pool.size() + 1);
            // names flick past with slowing tempo, then it lands
            int gap = 2;
            for (int i = 0; i < 9; i++) {
                t += gap;
                String passing = pool.isEmpty() ? winner : pool.get(rng.nextInt(pool.size()));
                tl.add(t, Kind.INFO, "  ... " + passing, pool.size() + 1);
                gap += 2;
            }
            t += 20;
            tl.add(t, Kind.ADVANCE, "The wheel lands on " + winner + "!", pool.size());
            winners.add(winner);
            t += 30;
        }
        return winners;
    }

    // ----------------------------------------------------------- ELIMINATION

    private List<String> elimination(GameDef game, List<String> players, int n, Timeline tl) {
        List<String> alive = new ArrayList<>(players);
        String[] verbs = game.verbs().length > 0 ? game.verbs() : new String[] {"%s is out"};
        int tick = 60;
        int round = 1;
        while (alive.size() > n) {
            int surplus = alive.size() - n;
            // each round removes roughly a quarter of the field, always at least one, never past n
            int kills = Math.min(surplus, Math.max(1, (int) Math.ceil(alive.size() * 0.25)));
            // players are exchangeable, so removing a random slice is uniformly random
            Collections.shuffle(alive, rng);
            List<String> out = new ArrayList<>(alive.subList(alive.size() - kills, alive.size()));
            alive.subList(alive.size() - kills, alive.size()).clear();

            tl.add(tick, Kind.INFO, "Round " + round + ": " + (alive.size() + kills) + " players left.", alive.size() + kills);
            tick += 20;
            if (kills <= 6) {
                int left = alive.size() + kills;
                for (String name : out) {
                    left--;
                    tl.add(tick, Kind.ELIMINATED, verbs[rng.nextInt(verbs.length)].replace("%s", name), left);
                    tick += 8;
                }
            } else {
                for (int i = 0; i < 2; i++) {
                    tl.add(tick, Kind.ELIMINATED, verbs[rng.nextInt(verbs.length)].replace("%s", out.get(i)),
                        alive.size() + kills - 1 - i);
                    tick += 8;
                }
                tl.add(tick, Kind.ELIMINATED, "...and " + (kills - 2) + " more players are out.", alive.size());
                tick += 8;
            }
            tick += 30;
            round++;
        }
        Collections.shuffle(alive, rng); // placing order among the survivors is also uniform
        tl.add(tick, Kind.INFO, alive.size() == 1 ? "One player left standing." : alive.size() + " players left standing.", alive.size());
        tl.lastTick(tick);
        return alive;
    }

    // ------------------------------------------------------------------ RACE

    private List<String> race(GameDef game, List<String> players, int n, Timeline tl) {
        int size = players.size();
        double[] pos = new double[size];
        double[] pace = new double[size];
        List<Integer> finished = new ArrayList<>();
        boolean[] done = new boolean[size];
        int tick = 60;
        tl.add(tick - 20, Kind.INFO, "Ready... set... go!", size);
        boolean q1 = false, q2 = false, q3 = false;
        int leader = -1;
        while (finished.size() < n) {
            tick += 10; // one simulation step = half a second
            List<Integer> newlyDone = new ArrayList<>();
            for (int i = 0; i < size; i++) {
                if (done[i]) continue;
                // pace drifts every step so lead changes happen, same distribution for everyone
                pace[i] = 0.6 * pace[i] + 0.4 * (0.6 + rng.nextDouble() * 0.8);
                pos[i] += 1.2 * (0.5 + pace[i]) + rng.nextDouble() * 0.6;
                if (pos[i] >= 100) {
                    done[i] = true;
                    newlyDone.add(i);
                }
            }
            // within one step, the player furthest past the line crossed first
            newlyDone.sort((a, b) -> Double.compare(pos[b], pos[a]));
            for (int idx : newlyDone) {
                if (finished.size() < n) {
                    finished.add(idx);
                    tl.add(tick, Kind.FINISH, ordinal(finished.size()) + ": " + players.get(idx) + " crosses the line!",
                        size - finished.size());
                } else {
                    finished.add(idx);
                }
            }
            int best = 0;
            for (int i = 1; i < size; i++) if (pos[i] > pos[best]) best = i;
            double lead = pos[best];
            if (!done[best] && best != leader && lead >= 20) {
                leader = best;
                tl.add(tick, Kind.ADVANCE, players.get(best) + " takes the lead!", size - finished.size());
            }
            if (!q1 && lead >= 25) { q1 = true; tl.add(tick, Kind.INFO, "25% of the way.", size); }
            if (!q2 && lead >= 50) { q2 = true; tl.add(tick, Kind.INFO, "Halfway there.", size); }
            if (!q3 && lead >= 75) { q3 = true; tl.add(tick, Kind.INFO, "The finish line is in sight.", size); }
        }
        tl.lastTick(tick);
        List<String> winners = new ArrayList<>();
        for (int i = 0; i < n; i++) winners.add(players.get(finished.get(i)));
        return winners;
    }

    // --------------------------------------------------------------- BRACKET

    private List<String> bracket(GameDef game, List<String> players, int n, Timeline tl) {
        List<String> pool = new ArrayList<>(players);
        List<String> winners = new ArrayList<>();
        int tick = 60;
        for (int place = 1; place <= n; place++) {
            if (pool.size() == 1) {
                winners.add(pool.remove(0));
                break;
            }
            if (place > 1) {
                tl.add(tick, Kind.INFO, "Playoff for place #" + place + " (" + pool.size() + " players).", pool.size());
                tick += 30;
            }
            String champ = playBracket(pool, place == 1, tl, tick);
            tick = tl.lastTick() + 20;
            pool.remove(champ);
            winners.add(champ);
        }
        tl.lastTick(tick);
        return winners;
    }

    /**
     * Single-elimination bracket. Each side carries a weight equal to the number of entrants it
     * stands for, and a match is won with probability proportional to weight. That makes every
     * entrant's chance of winning exactly 1/size, even with byes in odd-sized rounds.
     */
    private String playBracket(List<String> field, boolean narrate, Timeline tl, int startTick) {
        List<String> names = new ArrayList<>(field);
        Collections.shuffle(names, rng);
        List<Integer> weights = new ArrayList<>(Collections.nCopies(names.size(), 1));
        int tick = startTick;
        int round = 1;
        while (names.size() > 1) {
            List<String> nextNames = new ArrayList<>();
            List<Integer> nextWeights = new ArrayList<>();
            int matches = names.size() / 2;
            if (narrate) {
                tl.add(tick, Kind.INFO, roundName(names.size()) + " (" + names.size() + " players)", names.size());
                tick += 20;
            }
            for (int i = 0; i + 1 < names.size(); i += 2) {
                int wa = weights.get(i), wb = weights.get(i + 1);
                boolean aWins = rng.nextInt(wa + wb) < wa;
                String winner = aWins ? names.get(i) : names.get(i + 1);
                String loser = aWins ? names.get(i + 1) : names.get(i);
                nextNames.add(winner);
                nextWeights.add(wa + wb);
                if (narrate && (matches <= 8 || i < 4)) {
                    tl.add(tick, Kind.ADVANCE, winner + " beats " + loser, names.size() - 1 - i / 2);
                    tick += 12;
                }
            }
            if (narrate && matches > 8) {
                tl.add(tick, Kind.ADVANCE, "...and " + (matches - 2) + " more matches finish.", nextNames.size());
                tick += 12;
            }
            if (names.size() % 2 == 1) {
                int last = names.size() - 1;
                nextNames.add(names.get(last));
                nextWeights.add(weights.get(last));
                if (narrate) {
                    tl.add(tick, Kind.INFO, names.get(last) + " gets a bye.", nextNames.size());
                    tick += 12;
                }
            }
            names = nextNames;
            weights = nextWeights;
            tick += 24;
            round++;
        }
        tl.lastTick(tick);
        return names.get(0);
    }

    // ----------------------------------------------------------------- utils

    private static String roundName(int left) {
        if (left <= 2) return "Final";
        if (left <= 4) return "Semi-finals";
        if (left <= 8) return "Quarter-finals";
        return "Next round";
    }

    private static String ordinal(int n) {
        int mod100 = n % 100;
        if (mod100 >= 11 && mod100 <= 13) return n + "th";
        return switch (n % 10) {
            case 1 -> n + "st";
            case 2 -> n + "nd";
            case 3 -> n + "rd";
            default -> n + "th";
        };
    }

    /** Collects events and remembers the highest tick used so the winner reveal can follow it. */
    private static final class Timeline {
        final List<GameEvent> events = new ArrayList<>();
        private int last;

        void add(int tick, Kind kind, String text, int alive) {
            events.add(new GameEvent(tick, kind, text, alive));
            if (tick > last) last = tick;
        }

        int lastTick() { return last; }

        void lastTick(int tick) { if (tick > last) last = tick; }
    }
}
