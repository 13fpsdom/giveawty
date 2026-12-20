package com.donutpay.games;

import java.util.ArrayList;
import java.util.List;

import static com.donutpay.games.GameType.*;

/**
 * The 31 built-in games, listed column by column exactly as in the PICK A GAME screenshot
 * (column 1 = 11 games, column 2 = 10, column 3 = 10). Extra games can be appended at runtime.
 */
public final class GameCatalog {
    public static final int[] COLUMN_SIZES = {11, 10, 10};

    private static final List<GameDef> BUILT_IN = List.of(
        // ---- column 1 ----
        GameDef.of("Raffle", DRAW, "One name is drawn at random from everyone who joined."),
        GameDef.of("UFO Space Race", RACE, "Fly your UFO to the finish line. Fastest ships win.",
            "boosted past the asteroid belt", "slingshot around the moon"),
        GameDef.of("Guess the Drawing", ELIMINATION, "Wrong guesses are out each round.",
            "%s guessed wrong", "%s ran out of time guessing"),
        GameDef.of("Hide and Seek", ELIMINATION, "The seeker finds hiders until the last N are left.",
            "%s was found behind a tree", "%s was spotted in the bushes", "%s was caught under the bridge"),
        GameDef.of("Sumo", ELIMINATION, "Knock everyone off the platform.",
            "%s was shoved off the platform", "%s lost their footing", "%s was launched off the edge"),
        GameDef.of("Escape the Police", ELIMINATION, "Outrun the police. Caught players are out.",
            "%s was arrested", "%s got cornered in an alley", "%s was tackled by a cop"),
        GameDef.of("Speedrun", RACE, "First to complete the run wins."),
        GameDef.of("Parkour", RACE, "First to finish the parkour course wins."),
        GameDef.of("Glass Bridge", ELIMINATION, "Pick the right glass pane or fall.",
            "%s stepped on a fake pane", "%s fell through the glass", "%s picked wrong and dropped"),
        GameDef.of("Dodge Ehxy's Burp", ELIMINATION, "Dodge the burp wave or get blown away.",
            "%s was blown away by the burp", "%s got a face full of burp", "%s didn't dodge in time"),
        GameDef.of("Pink Cookie", ELIMINATION, "Dodge the cookie. Hit players are out.",
            "%s was squashed by the pink cookie", "%s got a cookie to the face"),
        // ---- column 2 ----
        GameDef.of("Spin the Wheel", WHEEL, "The wheel spins and lands on one name."),
        GameDef.of("PvP Tournament", BRACKET, "1v1 bracket. Win your match to advance."),
        GameDef.of("Pass the Bomb", ELIMINATION, "Whoever holds the bomb when it blows is out.",
            "%s was holding the bomb when it blew", "%s blew up", "%s couldn't pass the bomb in time"),
        GameDef.of("Boss Kill", ELIMINATION, "The boss wipes players until the last N stand.",
            "%s was crushed by the boss", "%s got one-shot by the boss", "%s ran out of health"),
        GameDef.of("King of the Hill", ELIMINATION, "Hold the hill. Knocked-off players are out.",
            "%s was knocked off the hill", "%s lost the hill", "%s got pushed down"),
        GameDef.of("Fortnite Prime", ELIMINATION, "Battle royale. Last players standing win.",
            "%s was eliminated", "%s got sniped", "%s was caught in the storm"),
        GameDef.of("Chess Tournament", BRACKET, "Chess bracket. Win your match to advance."),
        GameDef.of("Backrooms", ELIMINATION, "Survive the Backrooms. Caught players are out.",
            "%s was caught by an entity", "%s got lost in the yellow halls", "%s wandered into the dark"),
        GameDef.of("Boat Race", RACE, "First boats over the line win."),
        GameDef.of("Musical Chairs", ELIMINATION, "When the music stops, the player without a chair is out.",
            "%s had no chair", "%s was too slow to sit", "%s lost the last chair"),
        // ---- column 3 ----
        GameDef.of("Horse Race", RACE, "First horses past the post win."),
        GameDef.of("Zombie Apocalypse", ELIMINATION, "Survive the horde. Bitten players are out.",
            "%s was bitten", "%s was overrun by zombies", "%s got surrounded"),
        GameDef.of("Elytra Course", RACE, "Fly through the rings. First to land wins."),
        GameDef.of("50/50 Doors", ELIMINATION, "Pick a door. Wrong door means you're out.",
            "%s picked the wrong door", "%s opened the trap door", "%s chose badly"),
        GameDef.of("Spleef", ELIMINATION, "Break the floor under your rivals.",
            "%s fell through the floor", "%s lost their footing in the snow", "%s was spleefed"),
        GameDef.of("Cart Race", RACE, "First minecarts home win."),
        GameDef.of("Red Light Green Light", ELIMINATION, "Move on green, freeze on red.",
            "%s moved on red light", "%s was caught moving", "%s didn't freeze in time"),
        GameDef.of("Last to Poop", ELIMINATION, "Last player to finish is out each round.",
            "%s was last to the toilet", "%s didn't make it in time", "%s held it too long"),
        GameDef.of("Water Slide", RACE, "First down the water slide wins."),
        GameDef.of("NeeIsNee's Casino", DRAW, "The casino picks a random winner.")
    );

    private GameCatalog() {}

    /** Built-in games in screenshot order. */
    public static List<GameDef> builtIn() {
        return BUILT_IN;
    }

    /** Built-in games followed by any user-added games. */
    public static List<GameDef> withExtras(List<GameDef> extras) {
        List<GameDef> all = new ArrayList<>(BUILT_IN);
        if (extras != null) all.addAll(extras);
        return all;
    }

    /**
     * Splits a list into the screenshot's three columns (11/10/10). Extra games beyond the
     * built-ins are dealt to the shortest column so the grid stays tidy.
     */
    public static List<List<GameDef>> columns(List<GameDef> games) {
        List<List<GameDef>> cols = List.of(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        int i = 0;
        for (int c = 0; c < 3 && i < games.size(); c++) {
            for (int n = 0; n < COLUMN_SIZES[c] && i < games.size(); n++) cols.get(c).add(games.get(i++));
        }
        while (i < games.size()) {
            List<GameDef> shortest = cols.get(0);
            for (List<GameDef> col : cols) if (col.size() < shortest.size()) shortest = col;
            shortest.add(games.get(i++));
        }
        return cols;
    }
}
