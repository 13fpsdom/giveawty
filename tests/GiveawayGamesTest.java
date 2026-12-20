package com.donutpay;

import com.donutpay.games.*;
import java.util.*;

/** Giveaway + client-side games, run against stubs (no Minecraft). */
public class GiveawayGamesTest {
    static int pass, fail;
    static void eq(Object a, Object b, String n) {
        boolean ok = Objects.equals(a, b);
        if (ok) pass++; else { fail++; System.out.println("FAIL " + n + " got=" + a + " want=" + b); }
    }
    static void join(int n) { for (int i = 0; i < n; i++) Giveaway.onChat(new TwitchChat.Msg("u" + i, "u" + i, "!join Pl" + i, 0xFFFFFF, 0)); }
    static void runToEnd() { int g = 0; while (Giveaway.phase == Giveaway.Phase.PLAYING && g++ < 200000) Giveaway.tick(); }

    public static void main(String[] x) {
        DonutPayConfig c = DonutPayConfig.get();

        // every menu game maps to a built-in definition with the exact same name
        List<String> menu = GameList.all(GameList.columns());
        eq(menu.size(), 31, "31 menu games");
        for (String g : menu) {
            eq(GameInfo.builtIn(g), true, "built-in def for " + g);
            eq(GameInfo.def(g).name(), g, "def name matches " + g);
            eq(GameInfo.blurb(g).isBlank(), false, "blurb for " + g);
            eq(GameInfo.mode(g).isBlank(), false, "mode for " + g);
        }
        eq(GameInfo.random("Raffle") && GameInfo.random("Spin the Wheel") && GameInfo.random("NeeIsNee's Casino"), true, "draw games");
        eq(GameInfo.random("Sumo"), false, "sumo is simulated");
        eq(GameInfo.def("My Custom Game").type(), GameType.ELIMINATION, "custom game fallback");
        eq(GameInfo.builtIn("My Custom Game"), false, "custom not built-in");
        eq(GameInfo.def("  sumo ").name(), "Sumo", "lookup trims/ignores case");

        // every menu game can be played end to end through Giveaway, incl. a custom one
        List<String> all = new ArrayList<>(menu); all.add("My Custom Game");
        for (String g : all) {
            for (int winners : new int[] {1, 3}) {
                Giveaway.end(); Giveaway.selectGame(g); c.giveawayWinners = winners; c.giveawayJoinSeconds = 60;
                Giveaway.start(); join(12);
                Giveaway.closeJoins();
                eq(Giveaway.draw(), true, g + " draw starts");
                if (GameInfo.random(g)) eq(Giveaway.phase, Giveaway.Phase.DONE, g + " instant draw done");
                else {
                    eq(Giveaway.phase, Giveaway.Phase.PLAYING, g + " playing");
                    runToEnd();
                    eq(Giveaway.phase, Giveaway.Phase.DONE, g + " finished");
                }
                eq(Giveaway.WINNERS.size(), winners, g + " winner count " + winners);
                eq(new HashSet<>(Giveaway.WINNERS).size(), winners, g + " distinct");
                boolean allEntrants = true;
                for (String w : Giveaway.WINNERS) if (!Giveaway.ENTRIES.containsValue(w)) allEntrants = false;
                eq(allEntrants, true, g + " winners are entrants");
            }
        }

        // state-machine guards
        Giveaway.end(); Giveaway.selectGame("Sumo"); c.giveawayWinners = 1;
        eq(Giveaway.play(), false, "no play when idle");
        Giveaway.start(); eq(Giveaway.play(), false, "no play with zero entrants"); 
        eq(Giveaway.phase == Giveaway.Phase.CLOSED || Giveaway.phase == Giveaway.Phase.JOINING, true, "phase intact after empty play");
        join(8); eq(Giveaway.play(), true, "play ok");
        eq(Giveaway.play(), false, "no double play"); eq(Giveaway.drawRandom(), false, "no draw while playing");
        eq(Giveaway.reroll(), false, "no reroll while playing"); eq(Giveaway.start(), false, "no restart while playing");
        Giveaway.extend(30); eq(Giveaway.phase, Giveaway.Phase.PLAYING, "extend ignored while playing");
        eq(Giveaway.WINNERS.isEmpty(), true, "no winner revealed before the end");
        for (int i = 0; i < 20; i++) Giveaway.tick();
        eq(Giveaway.RUNNER.feed().size() > 0, true, "feed fills while playing");

        // skip finishes with winners; the winner never changes between feed and payout
        Giveaway.skipGame();
        eq(Giveaway.phase, Giveaway.Phase.DONE, "skip finishes");
        String last = Giveaway.RUNNER.latest().text();
        eq(last.contains(Giveaway.WINNERS.get(0)), true, "feed winner == paid winner");
        Giveaway.tick(); eq(Giveaway.announced, true, "winner announced");

        // stop keeps entries and pays nobody
        Giveaway.end(); Giveaway.start(); join(6); Giveaway.play();
        Giveaway.stopGame();
        eq(Giveaway.phase, Giveaway.Phase.CLOSED, "stop -> closed"); eq(Giveaway.WINNERS.isEmpty(), true, "stop pays nobody");
        eq(Giveaway.ENTRIES.size(), 6, "stop keeps entries");
        for (int i = 0; i < 5000; i++) Giveaway.tick();
        eq(Giveaway.WINNERS.isEmpty(), true, "cancelled game never produces winner later");
        eq(Giveaway.play(), true, "can play again after stop"); runToEnd(); eq(Giveaway.phase, Giveaway.Phase.DONE, "second game done");

        // host override during a game cancels it
        Giveaway.end(); Giveaway.start(); join(6); Giveaway.play();
        eq(Giveaway.setWinner("Steve_99"), true, "set winner during game");
        eq(Giveaway.phase, Giveaway.Phase.DONE, "override -> done"); eq(Giveaway.WINNERS, List.of("Steve_99"), "override winner kept");
        for (int i = 0; i < 5000; i++) Giveaway.tick();
        eq(Giveaway.WINNERS, List.of("Steve_99"), "cancelled game can't overwrite override");

        // end() during a game
        Giveaway.end(); Giveaway.start(); join(6); Giveaway.play(); Giveaway.end();
        for (int i = 0; i < 5000; i++) Giveaway.tick();
        eq(Giveaway.phase, Giveaway.Phase.IDLE, "end() during game stays idle"); eq(Giveaway.WINNERS.isEmpty(), true, "no winners after end()");

        // reroll excludes previous winners on a simulated game
        Giveaway.end(); Giveaway.selectGame("Boat Race"); c.giveawayWinners = 2; Giveaway.start(); join(10); Giveaway.play(); runToEnd();
        List<String> first = new ArrayList<>(Giveaway.WINNERS);
        eq(Giveaway.reroll(), true, "reroll plays again"); runToEnd();
        boolean overlap = false; for (String w : Giveaway.WINNERS) if (first.contains(w)) overlap = true;
        eq(overlap, false, "reroll excludes previous winners (simulated)"); eq(Giveaway.WINNERS.size(), 2, "reroll winner count");
        // reroll until the pool is exhausted
        eq(Giveaway.reroll(), true, "reroll 3"); runToEnd(); eq(Giveaway.reroll(), true, "reroll 4"); runToEnd();
        eq(Giveaway.reroll(), true, "reroll 5 (last 2)"); runToEnd(); eq(Giveaway.reroll(), false, "pool exhausted -> false");

        // auto-play when joins close
        Giveaway.end(); Giveaway.selectGame("Glass Bridge"); c.giveawayAutoDraw = true; c.giveawayWinners = 1; c.giveawayJoinSeconds = 30;
        Giveaway.start(); join(5); Giveaway.endsAt = System.currentTimeMillis() - 1; Giveaway.tick();
        eq(Giveaway.phase, Giveaway.Phase.PLAYING, "auto-play on join close");
        runToEnd(); eq(Giveaway.WINNERS.size(), 1, "auto-play winner");
        c.giveawayAutoDraw = false; Giveaway.end(); Giveaway.start(); join(5); Giveaway.endsAt = System.currentTimeMillis() - 1; Giveaway.tick();
        eq(Giveaway.phase, Giveaway.Phase.CLOSED, "no auto-play when disabled");

        // one entrant, many winners requested
        Giveaway.end(); Giveaway.selectGame("Pass the Bomb"); c.giveawayWinners = 5; Giveaway.start(); join(1); Giveaway.play(); runToEnd();
        eq(Giveaway.WINNERS, List.of("Pl0"), "single entrant wins");

        // 500 entrants, every game: finishes in a sane number of ticks
        for (String g : menu) {
            Giveaway.end(); Giveaway.selectGame(g); c.giveawayWinners = 5; Giveaway.start(); join(500); Giveaway.draw(); runToEnd();
            eq(Giveaway.phase, Giveaway.Phase.DONE, g + " 500 players done");
        }
        System.out.println("passed " + pass + ", failed " + fail);
        System.exit(fail == 0 ? 0 : 1);
    }
}
