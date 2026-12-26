
package com.example.gomoku.ai;

import com.example.gomoku.game.Board;
import com.example.gomoku.game.Player;

public class MoveEvaluator {

    private static final int[][] DIRECTIONS = {

            {0, 1},
            {1, 0},
            {1, 1},
            {1, -1}

    };

    // ======================================
    // EVALUATE A POTENTIAL MOVE
    // ======================================

    public double evaluateMove(
            Board board,
            int row,
            int col,
            Player player) {

        if (!board.isEmpty(row, col)) {

            return Double.NEGATIVE_INFINITY;
        }

        double score = 0;

        // Анализируем все окна из пяти клеток,
        // содержащие рассматриваемую позицию.

        for (int[] direction : DIRECTIONS) {

            int dr = direction[0];
            int dc = direction[1];

            for (int start = -4; start <= 0; start++) {

                int own = 0;
                int opponent = 0;

                boolean valid = true;

                for (int i = 0; i < 5; i++) {

                    int offset = start + i;

                    int r = row + offset * dr;
                    int c = col + offset * dc;

                    if (!board.isInside(r, c)) {

                        valid = false;
                        break;
                    }

                    int value;

                    if (r == row && c == col) {

                        value = player.getValue();

                    } else {

                        value = board.getCell(r, c);
                    }

                    if (value == player.getValue()) {

                        own++;

                    } else if (value != Board.EMPTY) {

                        opponent++;
                    }
                }

                if (valid) {

                    score += scoreWindow(
                            own,
                            opponent
                    );
                }
            }
        }

        score += centerBonus(row, col);

        return score;
    }

    // ======================================
    // SCORE A FIVE-CELL WINDOW
    // ======================================

    private double scoreWindow(
            int own,
            int opponent) {

        // Смешанная линия не создаёт
        // непрерывной угрозы для одного игрока.

        if (own > 0 && opponent > 0) {
            return 0;
        }

        if (own == 5) {
            return 1_000_000_000;
        }

        switch (own) {

            case 4:
                return 100_000;

            case 3:
                return 6_000;

            case 2:
                return 300;

            case 1:
                return 10;

            default:
                return 0;
        }
    }

    // ======================================
    // CENTER BONUS
    // ======================================

    private double centerBonus(
            int row,
            int col) {

        double center =
                (Board.SIZE - 1) / 2.0;

        double distance =
                Math.abs(row - center)
                        + Math.abs(col - center);

        return 10 - distance * 0.5;
    }

    // ======================================
    // EVALUATE ENTIRE BOARD
    // ======================================

    public double evaluateBoard(
            Board board,
            Player player) {

        double score = 0;

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                for (int[] direction : DIRECTIONS) {

                    int dr = direction[0];
                    int dc = direction[1];

                    int endRow = row + 4 * dr;
                    int endCol = col + 4 * dc;

                    if (!board.isInside(
                            endRow,
                            endCol)) {

                        continue;
                    }

                    int own = 0;
                    int opponent = 0;

                    for (int i = 0; i < 5; i++) {

                        int r = row + i * dr;
                        int c = col + i * dc;

                        int value =
                                board.getCell(r, c);

                        if (value == player.getValue()) {

                            own++;

                        } else if (value != Board.EMPTY) {

                            opponent++;
                        }
                    }

                    score += scoreWindow(
                            own,
                            opponent
                    );
                }
            }
        }

        return score;
    }
}
