import com.donutpay.games.*;

import java.util.*;

public class EngineTest {
    static int pass = 0, fail = 0;

    static void check(String name, boolean ok) {
        if (ok) pass++; else { fail++; System.out.println("FAIL: " + name); }
    }

    static List<String> names(int n) {
        List<String> l = new ArrayList<>();
        for (int i = 0; i < n; i++) l.add("Player" + i);
        return l;
    }

    public static void main(String[] a) {
        List<GameDef> games = GameCatalog.builtIn();

        // ---- catalog matches the screenshot
        check("31 games", games.size() == 31);
        List<List<GameDef>> cols = GameCatalog.columns(games);
        check("col sizes 11/10/10", cols.get(0).size() == 11 && cols.get(1).size() == 10 && cols.get(2).size() == 10);
        check("col1 first/last", cols.get(0).get(0).name().equals("Raffle") && cols.get(0).get(10).name().equals("Pink Cookie"));
        check("col2 first/last", cols.get(1).get(0).name().equals("Spin the Wheel") && cols.get(1).get(9).name().equals("Musical Chairs"));
        check("col3 first/last", cols.get(2).get(0).name().equals("Horse Race") && cols.get(2).get(9).name().equals("NeeIsNee's Casino"));
        check("unique ids", games.stream().map(GameDef::id).distinct().count() == 31);
        List<GameDef> extra = new ArrayList<>(games);
        extra.add(GameDef.of("Test Game", GameType.DRAW, "x"));
        extra.add(GameDef.of("Test Game 2", GameType.DRAW, "x"));
        List<List<GameDef>> c2 = GameCatalog.columns(extra);
        check("extras fill shortest columns", c2.get(1).size() == 11 && c2.get(2).size() == 11 && c2.get(0).size() == 11);

        // ---- every game, many lobby sizes, many winner counts
        GameSimulator sim = new GameSimulator();
        int[] sizes = {1, 2, 3, 5, 17, 100, 250, 600};
        int[] wins = {1, 2, 3, 5};
        for (GameDef g : games) {
            for (int size : sizes) {
                for (int w : wins) {
                    List<String> in = names(size);
                    GameResult r = sim.run(g, in, w);
                    int expect = Math.min(w, size);
                    boolean ok = r.winners().size() == expect
                        && new HashSet<>(r.winners()).size() == expect
                        && in.containsAll(r.winners());
                    boolean ordered = true;
                    int prev = -1;
                    for (GameEvent e : r.events()) { if (e.tick() < prev) ordered = false; prev = e.tick(); }
                    boolean hasWinnerEvents = r.events().stream().filter(e -> e.kind() == GameEvent.Kind.WINNER).count() == expect;
                    check(g.name() + " size=" + size + " w=" + w, ok && ordered && hasWinnerEvents && r.events().size() < 400);
                }
            }
        }

        // ---- edge cases
        try { sim.run(games.get(0), List.of(), 1); check("empty throws", false); }
        catch (IllegalArgumentException e) { check("empty throws", true); }
        try { sim.run(games.get(0), Arrays.asList(null, " ", ""), 1); check("blank throws", false); }
        catch (IllegalArgumentException e) { check("blank throws", true); }
        GameResult dup = sim.run(games.get(0), List.of("Bob", "bob", "BOB", "Alice"), 5);
        check("dedupe case-insensitive", dup.winners().size() == 2);
        check("winnerCount 0 -> 1", sim.run(games.get(0), names(5), 0).winners().size() == 1);
        check("negative winnerCount -> 1", sim.run(games.get(1), names(5), -4).winners().size() == 1);
        GameResult one = sim.run(games.get(3), List.of("Solo"), 3);
        check("single entrant wins", one.winners().equals(List.of("Solo")));

        // ---- fairness: every entrant gets an equal chance, for every game type and odd lobby sizes
        // 5 players (odd, forces byes in brackets), 60000 runs each; expect 12000 per player.
        // Allow +/- 5 standard deviations (sd = sqrt(60000*0.2*0.8) ~ 98) => +/- 490.
        Map<GameType, GameDef> samples = new LinkedHashMap<>();
        for (GameDef g : games) samples.putIfAbsent(g.type(), g);
        for (GameDef g : samples.values()) {
            for (int size : new int[] {3, 5, 6}) {
                int runs = 60000;
                int[] count = new int[size];
                GameSimulator s = new GameSimulator(new Random(12345));
                for (int i = 0; i < runs; i++) {
                    GameResult r = s.run(g, names(size), 1);
                    count[Integer.parseInt(r.winners().get(0).substring(6))]++;
                }
                double exp = runs / (double) size;
                double sd = Math.sqrt(runs * (1.0 / size) * (1 - 1.0 / size));
                boolean ok = true;
                for (int c : count) if (Math.abs(c - exp) > 5 * sd) ok = false;
                check("fair " + g.type() + " size=" + size + " " + Arrays.toString(count), ok);
            }
        }

        // fairness of the SET when several winners are drawn (2 of 5 -> each in set 40% of the time)
        for (GameDef g : samples.values()) {
            int runs = 60000, size = 5;
            int[] count = new int[size];
            GameSimulator s = new GameSimulator(new Random(777));
            for (int i = 0; i < runs; i++)
                for (String w : s.run(g, names(size), 2).winners()) count[Integer.parseInt(w.substring(6))]++;
            double p = 0.4, exp = runs * p, sd = Math.sqrt(runs * p * (1 - p));
            boolean ok = true;
            for (int c : count) if (Math.abs(c - exp) > 5 * sd) ok = false;
            check("fair 2-of-5 " + g.type() + " " + Arrays.toString(count), ok);
        }

        // entrant order must not matter
        {
            GameDef g = games.get(4); // Sumo
            int runs = 40000;
            int first = 0;
            GameSimulator s = new GameSimulator(new Random(9));
            for (int i = 0; i < runs; i++)
                if (s.run(g, names(4), 1).winners().get(0).equals("Player0")) first++;
            check("order independent (first of 4 wins ~25%): " + first, Math.abs(first - 10000) < 5 * Math.sqrt(40000 * .25 * .75));
        }

        // ---- runner end to end
        GameRunner runner = new GameRunner(new GameSimulator());
        final GameResult[] got = {null};
        final int[] calls = {0};
        runner.start(games.get(3), names(40), 2, r -> { got[0] = r; calls[0]++; });
        check("running after start", runner.running());
        check("tick 0 shows START", runner.feed().size() >= 1 && runner.feed().get(0).kind() == GameEvent.Kind.START);
        try { runner.start(games.get(3), names(3), 1, null); check("double start throws", false); }
        catch (IllegalStateException e) { check("double start throws", true); }
        int guard = 0;
        float lastP = -1; boolean mono = true;
        while (runner.running() && guard++ < 100000) {
            runner.tick();
            if (runner.progress() < lastP) mono = false;
            lastP = runner.progress();
        }
        check("runner finished", runner.state() == GameRunner.State.FINISHED);
        check("callback exactly once", calls[0] == 1);
        check("progress monotonic", mono);
        check("winners handed over", got[0] != null && got[0].winners().size() == 2);
        check("feed ends with winner", runner.latest().kind() == GameEvent.Kind.WINNER);
        runner.tick(); runner.tick();
        check("no extra callback after finish", calls[0] == 1);

        // skip keeps the same winners
        GameRunner r2 = new GameRunner(new GameSimulator());
        final GameResult[] g2 = {null};
        r2.start(games.get(5), names(30), 3, r -> g2[0] = r);
        r2.skip();
        check("skip finishes", r2.state() == GameRunner.State.FINISHED && g2[0] != null);
        check("skip shows whole feed", r2.feed().size() == g2[0].events().size());

        // cancel pays nobody
        GameRunner r3 = new GameRunner(new GameSimulator());
        final boolean[] paid = {false};
        r3.start(games.get(0), names(10), 1, r -> paid[0] = true);
        r3.cancel(); for (int i = 0; i < 5000; i++) r3.tick(); r3.skip();
        check("cancel never calls back", !paid[0] && r3.state() == GameRunner.State.CANCELLED);
        r3.reset();
        r3.start(games.get(0), names(10), 1, r -> paid[0] = true);
        check("restart after cancel/reset works", r3.running());

        // empty lobby is rejected and leaves the runner usable
        GameRunner r4 = new GameRunner(new GameSimulator());
        try { r4.start(games.get(0), List.of(), 1, null); check("empty lobby start throws", false); }
        catch (IllegalArgumentException e) { check("empty lobby start throws", r4.state() == GameRunner.State.IDLE); }

        // ---- every verb template uses %s so names appear in elimination lines
        for (GameDef g : games) {
            if (g.type() != GameType.ELIMINATION) continue;
            for (String v : g.verbs()) check("verb has %s: " + g.name() + " / " + v, v.contains("%s"));
        }

        // ---- speed: biggest lobby, every game
        long t0 = System.nanoTime();
        for (GameDef g : games) sim.run(g, names(5000), 5);
        long ms = (System.nanoTime() - t0) / 1_000_000;
        check("31 games x 5000 players under 3s (" + ms + " ms)", ms < 3000);

        System.out.println("passed " + pass + ", failed " + fail);
        // sample feed so a human can read it
        GameResult demo = new GameSimulator(new Random(1)).run(games.get(4), names(12), 1);
        demo.events().forEach(e -> System.out.println(String.format("%5d %-10s %s", e.tick(), e.kind(), e.text())));
        System.exit(fail == 0 ? 0 : 1);
    }
}
