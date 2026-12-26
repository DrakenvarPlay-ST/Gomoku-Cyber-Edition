
package com.example.gomoku.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.TextView;

import com.example.gomoku.R;
import com.example.gomoku.game.GameEngine;
import com.example.gomoku.game.GameState;
import com.example.gomoku.game.Player;
import com.example.gomoku.game.UndoManager;

public class MultiplayerActivity extends Activity {

    private GameEngine engine;

    private UndoManager undo;

    private GameBoardView board;

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_multiplayer);

        engine = new GameEngine();

        undo = new UndoManager(engine);

        board = findViewById(R.id.multiplayerBoard);

        status = findViewById(R.id.txtMultiplayerStatus);

        board.setBoard(engine.getBoard());

        board.setOnCellClickListener(this::makeMove);

        findViewById(R.id.btnMultiplayerUndo)
                .setOnClickListener(v -> undoMove());

        findViewById(R.id.btnMultiplayerNew)
                .setOnClickListener(v -> resetGame());

        findViewById(R.id.btnBackToMenu)
                .setOnClickListener(v -> finish());

        updateScreen();
    }

    private void makeMove(int row, int col) {

        if (!engine.makeMove(row, col)) {
            return;
        }

        updateScreen();

        if (engine.isGameOver()) {

            String message;

            if (engine.getState() == GameState.X_WON) {
                message = "PLAYER X WINS!";
            } else if (engine.getState() == GameState.O_WON) {
                message = "PLAYER O WINS!";
            } else {
                message = "DRAW!";
            }

            new AlertDialog.Builder(this)
                    .setTitle("GOMOKU")
                    .setMessage(message)
                    .setPositiveButton(
                            "NEW GAME",
                            (dialog, which) -> resetGame()
                    )
                    .setNegativeButton("CLOSE", null)
                    .show();
        }
    }

    private void undoMove() {

        if (engine.isGameOver()) {
            return;
        }

        undo.undo();

        updateScreen();
    }

    private void resetGame() {

        engine.reset();

        updateScreen();
    }

    private void updateScreen() {

        board.setBoard(engine.getBoard());

        board.setLastMove(engine.getLastMove());

        board.setWinningLine(engine.getWinningLine());

        if (engine.isGameOver()) {

            status.setText("GAME OVER");

        } else {

            status.setText(
                    engine.getCurrentPlayer() == Player.X
                            ? "PLAYER X TURN"
                            : "PLAYER O TURN"
            );
        }
    }
}
