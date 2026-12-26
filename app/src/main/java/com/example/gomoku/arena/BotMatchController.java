package com.example.gomoku.arena;

import com.example.gomoku.ai.BotAI;
import com.example.gomoku.ai.Difficulty;
import com.example.gomoku.game.GameEngine;
import com.example.gomoku.game.GameState;
import com.example.gomoku.game.Move;
import com.example.gomoku.game.Player;

public class BotMatchController {

    public interface Listener {
        void onMove(Move move);
        void onMatchFinished(GameState result);
        void onSeriesFinished(BotMatchStats stats);
    }

    private final BotMatchConfig config;
    private final BotMatchStats stats;

    private final BotAI botX;
    private final BotAI botO;

    private GameEngine engine;

    private Listener listener;

    private int completedMatches;

    private boolean paused;
    private boolean stopped;

    public BotMatchController(BotMatchConfig config) {

        this.config = config;

        stats = new BotMatchStats();

        botX = new BotAI();
        botO = new BotAI();

        engine = new GameEngine();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public GameEngine getEngine() {
        return engine;
    }

    public BotMatchStats getStats() {
        return stats;
    }

    public BotMatchConfig getConfig() {
        return config;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isStopped() {
        return stopped;
    }

    public boolean isSeriesFinished() {
        return completedMatches >= config.getTotalMatches();
    }

    public int getCompletedMatches() {
        return completedMatches;
    }

    public void pause() {
        paused = true;
    }

    public void resume() {
        if (!stopped && !isSeriesFinished()) {
            paused = false;
        }
    }

    public void stop() {
        stopped = true;
        paused = true;
    }

    public void start() {
        stopped = false;
        paused = false;
    }

    public boolean playNextMove() {

        if (paused || stopped || isSeriesFinished()) {
            return false;
        }

        if (engine.isGameOver()) {
            finishCurrentMatch();
            return false;
        }

        Player player = engine.getCurrentPlayer();

        Difficulty difficulty = player == Player.X
                ? config.getBotX()
                : config.getBotO();

        BotAI bot = player == Player.X
                ? botX
                : botO;

        Move move = bot.chooseMove(
                engine.getBoard(),
                player,
                difficulty
        );

        if (move == null) {
            finishCurrentMatch();
            return false;
        }

        boolean success = engine.makeMove(
                move.getRow(),
                move.getCol()
        );

        if (!success) {
            return false;
        }

        if (listener != null) {
            listener.onMove(move);
        }

        if (engine.isGameOver()) {
            finishCurrentMatch();
        }

        return true;
    }

    private void finishCurrentMatch() {

        GameState result = engine.getState();

        if (result == GameState.X_WON) {
            stats.recordXWin(engine.getMoveCount());

        } else if (result == GameState.O_WON) {
            stats.recordOWin(engine.getMoveCount());

        } else if (result == GameState.DRAW) {
            stats.recordDraw(engine.getMoveCount());
        }

        completedMatches++;

        if (listener != null) {
            listener.onMatchFinished(result);
        }

        if (isSeriesFinished()) {

            stopped = true;

            if (listener != null) {
                listener.onSeriesFinished(stats);
            }
        }
    }

    public void nextMatch() {

        if (isSeriesFinished()) {
            return;
        }

        engine.reset();
        paused = false;
    }

    public void resetSeries() {

        engine.reset();

        stats.reset();

        completedMatches = 0;

        paused = false;
        stopped = false;
    }
}