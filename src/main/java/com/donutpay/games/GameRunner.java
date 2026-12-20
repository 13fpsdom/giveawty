package com.donutpay.games;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Plays a {@link GameResult} back one client tick at a time. The screen/HUD calls {@link #tick()}
 * 20 times a second, reads {@link #feed()} for the play-by-play and gets the winners through
 * {@code onFinished}. There is no Minecraft code here, so it can be unit tested.
 *
 * <p>The winner is fixed when the game starts, before anything is shown, so what the viewers
 * watch always matches who gets paid. {@link #skip()} jumps to the end without changing it.
 */
public final class GameRunner {
    public enum State { IDLE, RUNNING, FINISHED, CANCELLED }

    private final GameSimulator simulator;
    private State state = State.IDLE;
    private GameResult result;
    private int tick;
    private int nextEvent;
    private final List<GameEvent> shown = new ArrayList<>();
    private Consumer<GameResult> onFinished = r -> {};

    public GameRunner(GameSimulator simulator) {
        this.simulator = simulator;
    }

    /**
     * Starts a game.
     *
     * @throws IllegalArgumentException if nobody entered
     * @throws IllegalStateException    if a game is already running
     */
    public void start(GameDef game, List<String> entrants, int winnerCount, Consumer<GameResult> onFinished) {
        if (state == State.RUNNING) throw new IllegalStateException("A game is already running.");
        this.result = simulator.run(game, entrants, winnerCount); // throws if the lobby is empty
        this.onFinished = onFinished == null ? r -> {} : onFinished;
        this.tick = 0;
        this.nextEvent = 0;
        this.shown.clear();
        this.state = State.RUNNING;
        advance(); // reveal the tick-0 START line right away
    }

    /** Call once per client tick. Does nothing unless a game is running. */
    public void tick() {
        if (state != State.RUNNING) return;
        tick++;
        advance();
    }

    /** Reveals everything and finishes now. The winners stay the same. */
    public void skip() {
        if (state != State.RUNNING) return;
        tick = Integer.MAX_VALUE;
        advance();
    }

    /** Stops the game without paying anyone. */
    public void cancel() {
        if (state == State.RUNNING) state = State.CANCELLED;
    }

    public void reset() {
        state = State.IDLE;
        result = null;
        shown.clear();
    }

    private void advance() {
        List<GameEvent> all = result.events();
        while (nextEvent < all.size() && all.get(nextEvent).tick() <= tick) {
            shown.add(all.get(nextEvent++));
        }
        if (nextEvent >= all.size()) {
            state = State.FINISHED;
            onFinished.accept(result);
        }
    }

    public State state() { return state; }

    public boolean running() { return state == State.RUNNING; }

    /** Events revealed so far, oldest first. */
    public List<GameEvent> feed() { return List.copyOf(shown); }

    public GameEvent latest() { return shown.isEmpty() ? null : shown.get(shown.size() - 1); }

    public int currentTick() { return tick == Integer.MAX_VALUE ? (result == null ? 0 : result.lastTick()) : tick; }

    /** 0..1 through the game, for a progress bar. */
    public float progress() {
        if (result == null || result.events().isEmpty()) return 0f;
        int total = result.events().get(result.events().size() - 1).tick();
        return total == 0 ? 1f : Math.min(1f, (float) currentTick() / total);
    }

    /** The finished result, or null while the game is still being revealed. */
    public GameResult finishedResult() { return state == State.FINISHED ? result : null; }
}
