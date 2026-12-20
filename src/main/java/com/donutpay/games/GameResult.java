package com.donutpay.games;

import java.util.List;

/**
 * Outcome of a simulated game.
 *
 * @param game      the game that was played
 * @param winners   winners in placing order (1st first), never larger than the entrant count
 * @param events    play-by-play, ordered by tick
 * @param lastTick  tick of the final event
 */
public record GameResult(GameDef game, List<String> winners, List<GameEvent> events, int lastTick) {}
