package com.donutpay.games;

/**
 * One line of the play-by-play.
 *
 * @param tick     game tick (20 per second) at which it is revealed
 * @param kind     what happened, so the UI can pick a colour or sound
 * @param text     text for the feed
 * @param alive    players still in after this event (progress readout)
 */
public record GameEvent(int tick, Kind kind, String text, int alive) {
    public enum Kind { START, INFO, ELIMINATED, ADVANCE, FINISH, WINNER }
}
