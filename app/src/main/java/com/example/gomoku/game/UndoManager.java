package com.example.gomoku.game;

public class UndoManager {

    private final GameEngine engine;

    public UndoManager(GameEngine engine) {
        this.engine = engine;
    }

    public boolean canUndo() {
        return engine.getMoveCount() > 0;
    }

    public boolean undo() {
        return engine.undoLastMove();
    }

    public void undoTwoMoves() {

        undo();
        undo();
    }
}