package com.donutpay;

import com.donutpay.games.GameCatalog;
import com.donutpay.games.GameDef;
import com.donutpay.games.GameType;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Looks up how each game in the menu is played. Every game runs as a client-side simulation
 * (see the com.donutpay.games package) that uses the entrants' names; nothing is sent to the
 * server and no other players are affected.
 */
final class GameInfo {
    private static final Map<String, GameDef> BY_NAME = new HashMap<>();
    /** Used for games the user added themselves: a plain last-one-standing knockout. */
    private static final String[] GENERIC_VERBS = {"%s is out", "%s was knocked out", "%s didn't make it"};

    static {
        for (GameDef d : GameCatalog.builtIn()) {
            BY_NAME.put(key(d.name()), d);
        }
    }

    private GameInfo() {
    }

    private static String key(String name) {
        return name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
    }

    /** True if this name is one of the built-in games rather than a user-added one. */
    static boolean builtIn(String game) {
        return BY_NAME.containsKey(key(game));
    }

    static GameDef def(String game) {
        GameDef d = BY_NAME.get(key(game));
        if (d != null) {
            return d;
        }
        String name = game == null || game.isBlank() ? "Game" : game.trim();
        return new GameDef(key(name), name, GameType.ELIMINATION, "Last players standing win.", GENERIC_VERBS);
    }

    /** True for the instant name draws (Raffle, Spin the Wheel, Casino). */
    static boolean random(String game) {
        GameType t = def(game).type();
        return t == GameType.DRAW || t == GameType.WHEEL;
    }

    static String blurb(String game) {
        return def(game).blurb();
    }

    /** One-line description of how the winner is found, for the game menu. */
    static String mode(String game) {
        return switch (def(game).type()) {
            case DRAW -> "Instant random draw";
            case WHEEL -> "Wheel spin, random winner";
            case ELIMINATION -> "Simulated knockout, equal odds";
            case RACE -> "Simulated race, equal odds";
            case BRACKET -> "Simulated bracket, equal odds";
        };
    }
}
