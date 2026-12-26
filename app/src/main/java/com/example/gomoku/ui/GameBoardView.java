package com.example.gomoku.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.example.gomoku.game.Board;
import com.example.gomoku.game.Move;
import com.example.gomoku.game.Player;

import java.util.ArrayList;
import java.util.List;

public class GameBoardView extends View {

    public interface OnCellClickListener {
        void onCellClick(int row, int col);
    }

    private Board board;
    private Move lastMove;

    private final List<Move> winningLine = new ArrayList<>();

    private OnCellClickListener listener;

    private final Paint paint =
            new Paint(Paint.ANTI_ALIAS_FLAG);

    private float cellSize;
    private float left;
    private float top;
    private float boardSize;

    // Cyber Edition colors
    private final int background =
            Color.rgb(13, 18, 35);

    private final int grid =
            Color.rgb(48, 65, 98);

    private final int cyan =
            Color.rgb(34, 211, 238);

    private final int purple =
            Color.rgb(167, 139, 250);

    private final int green =
            Color.rgb(52, 211, 153);

    // Constructors

    public GameBoardView(Context context) {
        this(context, null);
    }

    public GameBoardView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public GameBoardView(
            Context context,
            AttributeSet attrs,
            int defStyleAttr) {

        super(context, attrs, defStyleAttr);

        // Hardware acceleration remains enabled.
        setClickable(true);
    }

    // Set game board

    public void setBoard(Board board) {
        this.board = board;
        invalidate();
    }

    // Set last move

    public void setLastMove(Move move) {
        lastMove = move;
        invalidate();
    }

    // Set winning combination

    public void setWinningLine(List<Move> line) {

        winningLine.clear();

        if (line != null && !line.isEmpty()) {
            winningLine.addAll(line);
        }

        invalidate();
    }

    // Click listener

    public void setOnCellClickListener(
            OnCellClickListener listener) {

        this.listener = listener;
    }

    // Convert dp to pixels

    private float dp(float value) {

        return value * getResources()
                .getDisplayMetrics().density;
    }

    // Draw board

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        float padding = dp(8);

        boardSize = Math.min(
                getWidth() - padding * 2,
                getHeight() - padding * 2
        );

        if (boardSize <= 0) {
            return;
        }

        left = (getWidth() - boardSize) / 2f;

        top = (getHeight() - boardSize) / 2f;

        cellSize = boardSize / Board.SIZE;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(background);

        float cornerRadius = dp(10);

        canvas.drawRoundRect(
                left,
                top,
                left + boardSize,
                top + boardSize,
                cornerRadius,
                cornerRadius,
                paint
        );

        drawGrid(canvas);

        drawWinningLine(canvas);

        drawPieces(canvas);
    }

    // Draw grid

    private void drawGrid(Canvas canvas) {

        paint.setColor(grid);

        paint.setStrokeWidth(dp(1));

        paint.setStyle(Paint.Style.STROKE);

        for (int i = 0; i <= Board.SIZE; i++) {

            float x = left + i * cellSize;

            float y = top + i * cellSize;

            canvas.drawLine(
                    x,
                    top,
                    x,
                    top + boardSize,
                    paint
            );

            canvas.drawLine(
                    left,
                    y,
                    left + boardSize,
                    y,
                    paint
            );
        }

        paint.setStyle(Paint.Style.FILL);
    }

    // Highlight winning cells

    private void drawWinningLine(Canvas canvas) {

        if (winningLine.isEmpty()) {
            return;
        }

        paint.setStyle(Paint.Style.FILL);

        paint.setColor(green);

        paint.setAlpha(65);

        float inset = 1f;

        float cornerRadius = dp(4);

        for (Move move : winningLine) {

            if (move == null) {
                continue;
            }

            float x = left + move.getCol() * cellSize;

            float y = top + move.getRow() * cellSize;

            canvas.drawRoundRect(
                    x + inset,
                    y + inset,
                    x + cellSize - inset,
                    y + cellSize - inset,
                    cornerRadius,
                    cornerRadius,
                    paint
            );
        }

        paint.setAlpha(255);
    }

    // Draw X and O pieces

    private void drawPieces(Canvas canvas) {

        if (board == null) {
            return;
        }

        float radius = cellSize * 0.30f;

        float pieceStrokeWidth = dp(2.5f);

        float lastMoveStrokeWidth = dp(1);

        float lastMoveRadius = cellSize * 0.44f;

        for (int row = 0; row < Board.SIZE; row++) {

            for (int col = 0; col < Board.SIZE; col++) {

                int value = board.getCell(row, col);

                if (value == Board.EMPTY) {
                    continue;
                }

                float x = left + (col + 0.5f) * cellSize;

                float y = top + (row + 0.5f) * cellSize;

                paint.setStyle(Paint.Style.STROKE);

                paint.setStrokeWidth(pieceStrokeWidth);

                paint.setStrokeCap(Paint.Cap.ROUND);

                // X

                if (value == Player.X.getValue()) {

                    paint.setColor(cyan);

                    canvas.drawLine(
                            x - radius,
                            y - radius,
                            x + radius,
                            y + radius,
                            paint
                    );

                    canvas.drawLine(
                            x + radius,
                            y - radius,
                            x - radius,
                            y + radius,
                            paint
                    );

                }

                // O

                else {

                    paint.setColor(purple);

                    canvas.drawCircle(
                            x,
                            y,
                            radius,
                            paint
                    );
                }

                // Highlight last move

                if (lastMove != null
                        && lastMove.getRow() == row
                        && lastMove.getCol() == col) {

                    paint.setColor(Color.WHITE);

                    paint.setStrokeWidth(lastMoveStrokeWidth);

                    canvas.drawCircle(
                            x,
                            y,
                            lastMoveRadius,
                            paint
                    );
                }
            }
        }

        paint.setStyle(Paint.Style.FILL);
    }

    // Handle cell clicks

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (event.getAction() == MotionEvent.ACTION_UP) {

            if (listener == null || cellSize <= 0) {
                return true;
            }

            float x = event.getX() - left;

            float y = event.getY() - top;

            if (x < 0 || y < 0
                    || x >= boardSize
                    || y >= boardSize) {

                return true;
            }

            int col = (int) (x / cellSize);

            int row = (int) (y / cellSize);

            listener.onCellClick(row, col);

            performClick();

            return true;
        }

        return true;
    }

    // Accessibility support

    @Override
    public boolean performClick() {

        super.performClick();

        return true;
    }
}