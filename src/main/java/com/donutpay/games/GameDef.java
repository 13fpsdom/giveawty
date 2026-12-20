package com.donutpay.games;

/**
 * One entry in the PICK A GAME menu. Pure data, no Minecraft classes, so the list can be
 * loaded from the JSON config and extended without code changes.
 *
 * @param id      stable key used in config and saves
 * @param name    label shown on the button
 * @param type    which simulation drives the game
 * @param blurb   one-line instruction shown to the host and on the HUD
 * @param verbs   elimination/finish flavour text; "%s" is the player name
 */
public record GameDef(String id, String name, GameType type, String blurb, String[] verbs) {

    public static GameDef of(String name, GameType type, String blurb, String... verbs) {
        return new GameDef(name.toLowerCase().replaceAll("[^a-z0-9]+", "_").replaceAll("^_|_$", ""),
                name, type, blurb, verbs);
    }
}
