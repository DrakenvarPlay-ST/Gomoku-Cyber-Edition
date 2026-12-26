package com.example.gomoku.arena;

public class BotMatchStats {

    private int botXWins;
    private int botOWins;
    private int draws;

    private int totalMoves;

    public void recordXWin(int moves) {
        botXWins++;
        totalMoves += moves;
    }

    public void recordOWin(int moves) {
        botOWins++;
        totalMoves += moves;
    }

    public void recordDraw(int moves) {
        draws++;
        totalMoves += moves;
    }

    public int getBotXWins() {
        return botXWins;
    }

    public int getBotOWins() {
        return botOWins;
    }

    public int getDraws() {
        return draws;
    }

    public int getTotalMatches() {
        return botXWins + botOWins + draws;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public double getXWinRate() {
        int total = getTotalMatches();

        return total == 0
                ? 0
                : botXWins * 100.0 / total;
    }

    public double getOWinRate() {
        int total = getTotalMatches();

        return total == 0
                ? 0
                : botOWins * 100.0 / total;
    }

    public double getDrawRate() {
        int total = getTotalMatches();

        return total == 0
                ? 0
                : draws * 100.0 / total;
    }

    public void reset() {
        botXWins = 0;
        botOWins = 0;
        draws = 0;
        totalMoves = 0;
    }
}