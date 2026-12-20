package com.donutpay;

import java.util.ArrayList;
import java.util.List;

/** Game menu contents. Defaults match the reference screenshot (3 columns, fixed order). */
final class GameList {
    static final List<List<String>> DEFAULTS = List.of(
        List.of("Raffle", "UFO Space Race", "Guess the Drawing", "Hide and Seek", "Sumo", "Escape the Police",
            "Speedrun", "Parkour", "Glass Bridge", "Dodge Ehxy's Burp", "Pink Cookie"),
        List.of("Spin the Wheel", "PvP Tournament", "Pass the Bomb", "Boss Kill", "King of the Hill",
            "Fortnite Prime", "Chess Tournament", "Backrooms", "Boat Race", "Musical Chairs"),
        List.of("Horse Race", "Zombie Apocalypse", "Elytra Course", "50/50 Doors", "Spleef", "Cart Race",
            "Red Light Green Light", "Last to Poop", "Water Slide", "NeeIsNee's Casino"));

    private GameList() {
    }

    /** Three mutable columns: defaults minus hidden games, plus user-added games (added to the shortest column). */
    static List<List<String>> columns() {
        DonutPayConfig c = DonutPayConfig.get();
        List<List<String>> cols = new ArrayList<>();
        for (List<String> d : DEFAULTS) {
            List<String> col = new ArrayList<>(d);
            col.removeIf(g -> c.giveawayHiddenGames.contains(g));
            cols.add(col);
        }
        for (String extra : c.giveawayExtraGames) {
            if (extra == null || extra.isBlank() || all(cols).contains(extra.trim())) {
                continue;
            }
            List<String> shortest = cols.get(0);
            for (List<String> col : cols) {
                if (col.size() < shortest.size()) {
                    shortest = col;
                }
            }
            shortest.add(extra.trim());
        }
        return cols;
    }

    static List<String> all(List<List<String>> cols) {
        List<String> out = new ArrayList<>();
        cols.forEach(out::addAll);
        return out;
    }

    static boolean addExtra(String name) {
        String n = name == null ? "" : name.trim();
        if (n.isEmpty() || n.length() > 28 || all(columns()).contains(n)) {
            return false;
        }
        DonutPayConfig.get().giveawayExtraGames.add(n);
        DonutPayConfig.save();
        return true;
    }
}
