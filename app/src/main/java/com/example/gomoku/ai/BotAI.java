
package com.example.gomoku.ai;

import com.example.gomoku.game.Board;
import com.example.gomoku.game.Move;
import com.example.gomoku.game.Player;
import com.example.gomoku.game.WinChecker;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BotAI {

    private final Random random = new Random();

    private final MoveEvaluator evaluator =
            new MoveEvaluator();

    private final MinimaxAI minimax =
            new MinimaxAI();

    public Move chooseMove(
            Board board,
            Player player,
            Difficulty difficulty) {

        if (difficulty == null) {
            difficulty = Difficulty.EASY;
        }

        List<Move> moves = getCandidates(board);

        if (moves.isEmpty()) return null;

        // EASY: простой случайный выбор
        if (difficulty == Difficulty.EASY) {
            return chooseEasy(moves);
        }

        // Сначала проверяем возможность победить
        Move winningMove =
                findImmediateMove(board, player, moves);

        if (winningMove != null) {
            return winningMove;
        }

        // Проверяем немедленную угрозу соперника
        Move blockingMove =
                findSingleThreatBlock(
                        board,
                        player.opposite(),
                        moves
                );

        if (blockingMove != null) {
            return blockingMove;
        }

        // Настраиваем силу алгоритма
        switch (difficulty) {

            case MEDIUM:

                minimax.configure(
                        2,
                        6,
                        120
                );

                break;

            case HARD:

                minimax.configure(
                        3,
                        8,
                        250
                );

                break;

            case EXPERT:

                minimax.configure(
                        4,
                        10,
                        400
                );

                break;

            default:

                minimax.configure(
                        2,
                        6,
                        120
                );
        }

        return minimax.findBestMove(board, player);
    }

    // ======================================
    // EASY
    // ======================================

    private Move chooseEasy(List<Move> moves) {

        return moves.get(
                random.nextInt(moves.size())
        );
    }

    // ======================================
    // IMMEDIATE WIN
    // ======================================

    private Move findImmediateMove(
            Board board,
            Player player,
            List<Move> moves) {

        for (Move move : moves) {

            Board test = board.copy();

            test.place(
                    move.getRow(),
                    move.getCol(),
                    player
            );

            if (WinChecker.hasWon(
                    test,
                    move.getRow(),
                    move.getCol())) {

                return move;
            }
        }

        return null;
    }

    // ======================================
    // BLOCK OPPONENT'S IMMEDIATE WIN
    // ======================================

    private Move findSingleThreatBlock(
            Board board,
            Player opponent,
            List<Move> moves) {

        Move threat = null;

        int threatsFound = 0;

        for (Move move : moves) {

            Board test = board.copy();

            test.place(
                    move.getRow(),
                    move.getCol(),
                    opponent
            );

            if (WinChecker.hasWon(
                    test,
                    move.getRow(),
                    move.getCol())) {

                threat = move;
                threatsFound++;

                if (threatsFound > 1) {
                    return null;
                }
            }
        }

        return threatsFound == 1 ? threat : null;
    }

    // ======================================
    // GENERATE CANDIDATE MOVES
    // ======================================

    private List<Move> getCandidates(Board board) {

        List<Move> result = new ArrayList<>();

        if (board.getOccupiedCount() == 0) {

            result.add(new Move(
                    Board.SIZE / 2,
                    Board.SIZE / 2,
                    null
            ));

            return result;
        }

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                if (!board.isEmpty(row, col)) {
                    continue;
                }

                boolean near = false;

                for (int dr = -2; dr <= 2 && !near; dr++) {

                    for (int dc = -2; dc <= 2; dc++) {

                        int r = row + dr;
                        int c = col + dc;

                        if (board.isInside(r, c)
                                && board.getCell(r, c)
                                != Board.EMPTY) {

                            near = true;
                            break;
                        }
                    }
                }

                if (near) {
                    result.add(
                            new Move(row, col, null)
                    );
                }
            }
        }

        return result;
    }
}
