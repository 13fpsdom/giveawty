package com.donutpay.games;

/** The simulation style a game uses. */
public enum GameType {
    /** One uniformly random draw (Raffle, Casino). */
    DRAW,
    /** Wheel spins and lands on one entrant. */
    WHEEL,
    /** Players are knocked out in waves until the last N remain. */
    ELIMINATION,
    /** Every player advances each tick at a random pace, first N to the line win. */
    RACE,
    /** Single-elimination bracket of 1v1 matches with byes. */
    BRACKET
}
