package com.example.game.game;

public enum GameState {

    PLAYING,
    X_WON,
    O_WON,
    DRAW;

    public boolean isFinished() {
        return this != PLAYING;
    }
}