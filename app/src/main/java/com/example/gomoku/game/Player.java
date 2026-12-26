package com.example.gomoku.game;

public enum Player {

    X(1, "X"),
    O(2, "O");

    private final int value;
    private final String symbol;

    Player(int value, String symbol) {
        this.value = value;
        this.symbol = symbol;
    }

    public int getValue() {
        return value;
    }

    public String getSymbol() {
        return symbol;
    }

    public Player opposite() {
        return this == X ? O : X;
    }

    public static Player fromValue(int value) {
        if (value == 1) return X;
        if (value == 2) return O;
        return null;
    }
}