package com.example.gomoku.game;

import java.util.ArrayList;
import java.util.List;

public class WinChecker {

    public static final int WIN_LENGTH = 5;

    private static final int[][] DIRECTIONS = {
            {0, 1},
            {1, 0},
            {1, 1},
            {1, -1}
    };

    public static List<Move> findWinningLine(
            Board board, int row, int col) {

        List<Move> empty = new ArrayList<>();

        if (!board.isInside(row, col)) {
            return empty;
        }

        Player player = Player.fromValue(
                board.getCell(row, col)
        );

        if (player == null) {
            return empty;
        }

        for (int[] direction : DIRECTIONS) {

            int dr = direction[0];
            int dc = direction[1];

            List<Move> line = new ArrayList<>();

            line.add(new Move(row, col, player));

            collect(
                    board, row, col,
                    dr, dc, player, line
            );

            collect(
                    board, row, col,
                    -dr, -dc, player, line
            );

            if (line.size() >= WIN_LENGTH) {
                return line;
            }
        }

        return empty;
    }

    private static void collect(
            Board board,
            int row,
            int col,
            int dr,
            int dc,
            Player player,
            List<Move> line) {

        int r = row + dr;
        int c = col + dc;

        while (board.isInside(r, c)
                && board.getCell(r, c) == player.getValue()) {

            line.add(new Move(r, c, player));

            r += dr;
            c += dc;
        }
    }

    public static boolean hasWon(
            Board board, int row, int col) {

        return !findWinningLine(
                board, row, col
        ).isEmpty();
    }
}