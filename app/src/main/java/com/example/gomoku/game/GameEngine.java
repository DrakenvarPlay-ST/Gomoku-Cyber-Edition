
package com.example.gomoku.game;

import java.util.ArrayList;
import java.util.List;

public class GameEngine {

    private Board board;

    private Player currentPlayer;

    private Player winner;

    private GameState state;

    private final List<Move> moveHistory;

    private List<Move> winningLine;

    public GameEngine() {

        board = new Board();

        currentPlayer = Player.X;
        winner = null;

        state = GameState.PLAYING;

        moveHistory = new ArrayList<>();
        winningLine = new ArrayList<>();
    }

    // ==========================================
    // MAKE MOVE
    // ==========================================

    public boolean makeMove(int row, int col) {

        if (state.isFinished()) {
            return false;
        }

        if (!board.place(row, col, currentPlayer)) {
            return false;
        }

        Move move = new Move(
                row,
                col,
                currentPlayer
        );

        moveHistory.add(move);

        winningLine = WinChecker.findWinningLine(
                board,
                row,
                col
        );

        if (!winningLine.isEmpty()) {

            winner = currentPlayer;

            state = currentPlayer == Player.X
                    ? GameState.X_WON
                    : GameState.O_WON;

        } else if (board.isFull()) {

            state = GameState.DRAW;

        } else {

            currentPlayer = currentPlayer.opposite();
        }

        return true;
    }

    // ==========================================
    // RESTORE GAME
    // ==========================================

    public boolean restoreGame(List<Move> savedMoves) {

        reset();

        if (savedMoves == null || savedMoves.isEmpty()) {
            return false;
        }

        for (Move move : savedMoves) {

            if (move == null || move.getPlayer() == null) {

                reset();
                return false;
            }

            if (state.isFinished()
                    || move.getPlayer() != currentPlayer) {

                reset();
                return false;
            }

            boolean success = makeMove(
                    move.getRow(),
                    move.getCol()
            );

            if (!success) {

                reset();
                return false;
            }
        }

        return true;
    }

    // ==========================================
    // RESET GAME
    // ==========================================

    public void reset() {

        board.clear();

        currentPlayer = Player.X;
        winner = null;

        state = GameState.PLAYING;

        moveHistory.clear();
        winningLine.clear();
    }

    // ==========================================
    // GETTERS
    // ==========================================

    public Board getBoard() {
        return board;
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Player getWinner() {
        return winner;
    }

    public GameState getState() {
        return state;
    }

    public List<Move> getMoveHistory() {
        return new ArrayList<>(moveHistory);
    }

    public List<Move> getWinningLine() {
        return new ArrayList<>(winningLine);
    }

    public Move getLastMove() {

        if (moveHistory.isEmpty()) {
            return null;
        }

        return moveHistory.get(
                moveHistory.size() - 1
        );
    }

    public boolean isGameOver() {
        return state.isFinished();
    }

    public int getMoveCount() {
        return moveHistory.size();
    }

    // ==========================================
    // UNDO LAST MOVE
    // ==========================================

    public boolean undoLastMove() {

        if (moveHistory.isEmpty()) {
            return false;
        }

        moveHistory.remove(moveHistory.size() - 1);

        board.clear();

        currentPlayer = Player.X;
        winner = null;
        state = GameState.PLAYING;
        winningLine.clear();

        for (Move move : new ArrayList<>(moveHistory)) {

            Player player = move.getPlayer();

            if (player == null) {
                return false;
            }

            board.place(
                    move.getRow(),
                    move.getCol(),
                    player
            );

            winningLine = WinChecker.findWinningLine(
                    board,
                    move.getRow(),
                    move.getCol()
            );

            if (!winningLine.isEmpty()) {

                winner = player;

                state = player == Player.X
                        ? GameState.X_WON
                        : GameState.O_WON;

                break;
            }

            if (board.isFull()) {

                state = GameState.DRAW;
                break;
            }

            currentPlayer = player.opposite();
        }

        return true;
    }
}
