package com.example.gomoku.game;

import java.util.ArrayList;
import java.util.List;

public class GameSession {

    private final List<Move> moves;

    private Player firstPlayer;

    public GameSession() {
        moves = new ArrayList<>();
        firstPlayer = Player.X;
    }

    public void setFirstPlayer(Player player) {
        firstPlayer = player;
    }

    public Player getFirstPlayer() {
        return firstPlayer;
    }

    public void addMove(Move move) {
        moves.add(move);
    }

    public void removeLastMove() {
        if (!moves.isEmpty()) {
            moves.remove(moves.size() - 1);
        }
    }

    public List<Move> getMoves() {
        return new ArrayList<>(moves);
    }

    public int getMoveCount() {
        return moves.size();
    }

    public void clear() {
        moves.clear();
        firstPlayer = Player.X;
    }
}