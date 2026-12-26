
package com.example.gomoku.ai;

import com.example.gomoku.game.Board;
import com.example.gomoku.game.Move;
import com.example.gomoku.game.Player;
import com.example.gomoku.game.WinChecker;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class MinimaxAI {

    private final MoveEvaluator evaluator =
            new MoveEvaluator();

    private static final double WIN_SCORE =
            1_000_000_000.0;

    private int maxDepth = 2;

    private int candidateLimit = 8;

    private long timeLimitNanos;

    private long deadline;

    private long nodes;

    private static final long MAX_NODES = 50000;

    // ======================================
    // CONFIGURATION
    // ======================================

    public void configure(int depth, int limit) {

        configure(depth, limit, 300);
    }

    public void configure(
            int depth,
            int limit,
            int timeLimitMs) {

        maxDepth = Math.max(
                1,
                Math.min(depth, 6)
        );

        candidateLimit = Math.max(
                4,
                Math.min(limit, 20)
        );

        timeLimitNanos =
                Math.max(30, Math.min(timeLimitMs, 2000))
                        * 1_000_000L;
    }

    // ======================================
    // FIND BEST MOVE
    // ======================================

    public Move findBestMove(
            Board board,
            Player player) {

        List<Move> moves = getCandidates(board);

        if (moves.isEmpty()) return null;

        List<Move> ranked =
                rankMoves(board, moves, player);

        if (ranked.size() > candidateLimit) {

            ranked = new ArrayList<>(
                    ranked.subList(0, candidateLimit)
            );
        }

        Move bestMove = ranked.get(0);

        deadline =
                System.nanoTime() + timeLimitNanos;

        nodes = 0;

        // Iterative deepening:
        // Сначала неглубокий поиск,
        // затем постепенно увеличиваем глубину.

        for (int depth = 1;
             depth <= maxDepth;
             depth++) {

            Move iterationBest = bestMove;

            double iterationBestScore =
                    Double.NEGATIVE_INFINITY;

            double alpha =
                    Double.NEGATIVE_INFINITY;

            boolean completed = true;

            try {

                for (Move move : ranked) {

                    checkBudget();

                    Board next = board.copy();

                    next.place(
                            move.getRow(),
                            move.getCol(),
                            player
                    );

                    double score;

                    if (WinChecker.hasWon(
                            next,
                            move.getRow(),
                            move.getCol())) {

                        score = WIN_SCORE + depth;

                    } else {

                        score = minimax(
                                next,
                                depth - 1,
                                alpha,
                                Double.POSITIVE_INFINITY,
                                player.opposite(),
                                player
                        );
                    }

                    if (score > iterationBestScore) {

                        iterationBestScore = score;

                        iterationBest = move;
                    }

                    alpha = Math.max(
                            alpha,
                            iterationBestScore
                    );
                }

            } catch (SearchTimeout exception) {

                completed = false;
            }

            // Сохраняем только полностью завершённый поиск
            if (completed) {

                bestMove = iterationBest;

            } else {

                break;
            }
        }

        return bestMove;
    }

    // ======================================
    // MINIMAX WITH ALPHA-BETA PRUNING
    // ======================================

    private double minimax(
            Board board,
            int depth,
            double alpha,
            double beta,
            Player current,
            Player aiPlayer) {

        checkBudget();

        if (board.isFull()) {
            return 0;
        }

        if (depth <= 0) {

            return evaluatePosition(
                    board,
                    aiPlayer
            );
        }

        List<Move> moves = rankMoves(
                board,
                getCandidates(board),
                current
        );

        if (moves.size() > candidateLimit) {

            moves = new ArrayList<>(
                    moves.subList(0, candidateLimit)
            );
        }

        if (moves.isEmpty()) {

            return evaluatePosition(
                    board,
                    aiPlayer
            );
        }

        boolean maximizing =
                current == aiPlayer;

        double best = maximizing
                ? Double.NEGATIVE_INFINITY
                : Double.POSITIVE_INFINITY;

        for (Move move : moves) {

            checkBudget();

            Board next = board.copy();

            next.place(
                    move.getRow(),
                    move.getCol(),
                    current
            );

            double score;

            if (WinChecker.hasWon(
                    next,
                    move.getRow(),
                    move.getCol())) {

                score = maximizing
                        ? WIN_SCORE + depth
                        : -WIN_SCORE - depth;

            } else {

                score = minimax(
                        next,
                        depth - 1,
                        alpha,
                        beta,
                        current.opposite(),
                        aiPlayer
                );
            }

            if (maximizing) {

                best = Math.max(best, score);

                alpha = Math.max(alpha, best);

            } else {

                best = Math.min(best, score);

                beta = Math.min(beta, best);
            }

            // Alpha-Beta pruning
            if (beta <= alpha) {
                break;
            }
        }

        return best;
    }

    // ======================================
    // POSITION EVALUATION
    // ======================================

    private double evaluatePosition(
            Board board,
            Player player) {

        double attack =
                evaluator.evaluateBoard(
                        board,
                        player
                );

        double defense =
                evaluator.evaluateBoard(
                        board,
                        player.opposite()
                );

        return attack - defense * 1.10;
    }

    // ======================================
    // RANK MOVES
    // ======================================

    private List<Move> rankMoves(
            Board board,
            List<Move> moves,
            Player player) {

        List<Move> sorted =
                new ArrayList<>(moves);

        sorted.sort(
                Comparator.comparingDouble(
                        (Move move) -> {

                            double attack =
                                    evaluator.evaluateMove(
                                            board,
                                            move.getRow(),
                                            move.getCol(),
                                            player
                                    );

                            double defense =
                                    evaluator.evaluateMove(
                                            board,
                                            move.getRow(),
                                            move.getCol(),
                                            player.opposite()
                                    );

                            return attack + defense * 1.15;
                        }
                ).reversed()
        );

        return sorted;
    }

    // ======================================
    // GENERATE CANDIDATE MOVES
    // ======================================

    private List<Move> getCandidates(Board board) {

        List<Move> moves = new ArrayList<>();

        if (board.getOccupiedCount() == 0) {

            moves.add(new Move(
                    Board.SIZE / 2,
                    Board.SIZE / 2,
                    null
            ));

            return moves;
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

                    moves.add(
                            new Move(row, col, null)
                    );
                }
            }
        }

        return moves;
    }

    // ======================================
    // TIME AND NODE LIMIT
    // ======================================

    private void checkBudget() {

        nodes++;

        if (nodes > MAX_NODES
                || System.nanoTime() >= deadline) {

            throw new SearchTimeout();
        }
    }

    private static class SearchTimeout
            extends RuntimeException {

        SearchTimeout() {
            super(null, null, false, false);
        }
    }
}
