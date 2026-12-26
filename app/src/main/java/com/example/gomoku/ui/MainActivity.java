
package com.example.gomoku.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;

import com.example.gomoku.R;
import com.example.gomoku.ai.BotAI;
import com.example.gomoku.ai.Difficulty;
import com.example.gomoku.game.GameEngine;
import com.example.gomoku.game.GameState;
import com.example.gomoku.game.Move;
import com.example.gomoku.game.Player;
import com.example.gomoku.game.UndoManager;
import com.example.gomoku.storage.GameSettings;
import com.example.gomoku.storage.GameStorage;
import com.example.gomoku.performance.PerformanceMonitor;
import com.example.gomoku.nativefeatures.HapticManager;
import com.example.gomoku.nativefeatures.ShareManager;

public class MainActivity extends Activity {

    private final PerformanceMonitor performanceMonitor =
            new PerformanceMonitor();

    private static final String PERFORMANCE_TAG =
            "GOMOKU_PERFORMANCE";

    private GameEngine engine;
    private BotAI bot;
    private UndoManager undoManager;

    private GameBoardView boardView;

    private TextView status;
    private TextView score;

    private Button undoButton;

    private GameSettings settings;
    private GameStorage storage;

    private HapticManager hapticManager;

    private Difficulty difficulty;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private boolean roundSaved;

    // ==========================================
    // ACTIVITY CREATION
    // ==========================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_game);

        engine = new GameEngine();

        bot = new BotAI();

        undoManager = new UndoManager(engine);

        settings = new GameSettings(this);

        storage = new GameStorage(this);

        hapticManager = new HapticManager(this);

        hapticManager.setEnabled(
                settings.isVibrationEnabled()
        );

        difficulty = settings.getDifficulty();

        // Restore saved game
        if (storage.hasSavedGame()) {

            boolean restored = engine.restoreGame(
                    storage.loadGame()
            );

            if (!restored || engine.isGameOver()) {

                storage.clearSavedGame();

                Log.i(
                        PERFORMANCE_TAG,
                        "NO VALID SAVED GAME"
                );

            } else {

                Log.i(
                        PERFORMANCE_TAG,
                        "GAME RESTORED: "
                                + engine.getMoveCount()
                                + " MOVES"
                );
            }
        }

        // Initialize interface
        boardView = findViewById(R.id.gameBoard);

        status = findViewById(R.id.txtGameStatus);

        score = findViewById(R.id.txtGameScore);

        undoButton = findViewById(R.id.btnUndo);

        boardView.setBoard(engine.getBoard());

        boardView.setOnCellClickListener(
                this::playerMove
        );

        findViewById(R.id.btnNewGame)
                .setOnClickListener(v -> resetGame());

        undoButton.setOnClickListener(
                v -> undoMoves()
        );

        findViewById(R.id.btnShareResult)
                .setOnClickListener(v -> shareCurrentResult());

        // SAVE BEFORE RETURNING TO MENU
        findViewById(R.id.btnBack)
                .setOnClickListener(v -> {
                    saveCurrentGame();
                    finish();
                });

        updateScreen();

        // Continue AI turn if the app was closed
        // after the player's move.
        if (!engine.isGameOver()
                && engine.getCurrentPlayer() == Player.O) {

            status.setText("BOT THINKING...");

            handler.postDelayed(
                    this::botMove,
                    450
            );
        }

        Log.i(
                PERFORMANCE_TAG,
                "GOMOKU GAME INITIALIZED"
        );
    }

    // ==========================================
    // SAVE GAME
    // ==========================================

    private void saveCurrentGame() {

        if (engine == null || storage == null) {
            return;
        }

        if (engine.isGameOver()) {

            storage.clearSavedGame();

            return;
        }

        storage.saveGame(
                engine.getMoveHistory()
        );

        Log.i(
                PERFORMANCE_TAG,
                "GAME SAVED: "
                        + engine.getMoveCount()
                        + " MOVES"
        );
    }

    // ==========================================
    // LIFECYCLE
    // ==========================================

    @Override
    protected void onResume() {

        super.onResume();

        performanceMonitor.start();
    }

    @Override
    protected void onPause() {

        // Save before leaving the screen
        saveCurrentGame();

        super.onPause();

        PerformanceMonitor.Result result =
                performanceMonitor.stop();

        if (result != null) {

            Log.i(
                    PERFORMANCE_TAG,
                    result.toString()
            );
        }
    }

    // ==========================================
    // PLAYER MOVE
    // ==========================================

    private void playerMove(int row, int col) {

        if (engine.isGameOver()) return;

        if (engine.getCurrentPlayer() != Player.X) {
            return;
        }

        if (!engine.makeMove(row, col)) return;

        hapticManager.setEnabled(
                settings.isVibrationEnabled()
        );

        hapticManager.onMove();

        // Save immediately after player move
        saveCurrentGame();

        updateScreen();

        if (checkFinish()) return;

        status.setText("BOT THINKING...");

        handler.postDelayed(
                this::botMove,
                450
        );
    }

    // ==========================================
    // AI MOVE
    // ==========================================

    private void botMove() {

        if (isFinishing() || engine.isGameOver()) {
            return;
        }

        Move move = bot.chooseMove(
                engine.getBoard(),
                Player.O,
                difficulty
        );

        if (move == null) return;

        if (!engine.makeMove(
                move.getRow(),
                move.getCol()
        )) {
            return;
        }

        hapticManager.setEnabled(
                settings.isVibrationEnabled()
        );

        hapticManager.onMove();

        // Save immediately after AI move
        saveCurrentGame();

        updateScreen();

        checkFinish();
    }

    // ==========================================
    // SHARE
    // ==========================================

    private void shareCurrentResult() {

        GameState state = engine.getState();

        String result;

        if (state == GameState.X_WON) {

            result = "YOU WIN!";

        } else if (state == GameState.O_WON) {

            result = "BOT WINS!";

        } else if (state.isFinished()) {

            result = "DRAW!";

        } else {

            result = "GAME IN PROGRESS";
        }

        String shareText =
                "GOMOKU CYBER\n\n"
                        + "Result: " + result + "\n"
                        + "Moves: " + engine.getMoveCount()
                        + "\n\n"
                        + "Challenge me in Gomoku!";

        ShareManager.shareText(
                this,
                "Gomoku CYBER Result",
                shareText
        );
    }

    // ==========================================
    // CHECK GAME FINISH
    // ==========================================

    private boolean checkFinish() {

        GameState state = engine.getState();

        if (!state.isFinished()) return false;

        // Completed game must not be restored
        storage.clearSavedGame();

        if (!roundSaved) {

            if (state == GameState.X_WON) {

                storage.addPlayerWin();

            } else if (state == GameState.O_WON) {

                storage.addBotWin();

            } else {

                storage.addDraw();
            }

            hapticManager.setEnabled(
                    settings.isVibrationEnabled()
            );

            hapticManager.onGameFinished();

            roundSaved = true;
        }

        String message;

        if (state == GameState.X_WON) {

            message = "YOU WIN!";

        } else if (state == GameState.O_WON) {

            message = "BOT WINS!";

        } else {

            message = "DRAW!";
        }

        status.setText(message);

        new AlertDialog.Builder(this)

                .setTitle("GOMOKU CYBER")

                .setMessage(message)

                .setPositiveButton(
                        "NEW GAME",
                        (dialog, which) -> resetGame()
                )

                .setNeutralButton(
                        "SHARE",
                        (dialog, which) -> shareCurrentResult()
                )

                .setNegativeButton(
                        "MENU",
                        (dialog, which) -> finish()
                )

                .show();

        return true;
    }

    // ==========================================
    // UPDATE SCREEN
    // ==========================================

    private void updateScreen() {

        boardView.setBoard(engine.getBoard());

        boardView.setLastMove(
                engine.getLastMove()
        );

        boardView.setWinningLine(
                engine.getWinningLine()
        );

        if (!engine.isGameOver()) {

            status.setText(
                    engine.getCurrentPlayer() == Player.X
                            ? "YOUR TURN"
                            : "BOT THINKING..."
            );
        }

        score.setText(
                "X   " + storage.getPlayerWins()
                        + " : " + storage.getBotWins()
                        + "   O"
        );

        undoButton.setEnabled(
                engine.getMoveCount() >= 2
                        && !engine.isGameOver()
        );
    }

    // ==========================================
    // UNDO
    // ==========================================

    private void undoMoves() {

        handler.removeCallbacksAndMessages(null);

        if (engine.getMoveCount() < 2
                || engine.isGameOver()) {
            return;
        }

        undoManager.undoTwoMoves();

        roundSaved = false;

        saveCurrentGame();

        updateScreen();
    }

    // ==========================================
    // NEW GAME
    // ==========================================

    private void resetGame() {

        handler.removeCallbacksAndMessages(null);

        engine.reset();

        storage.clearSavedGame();

        roundSaved = false;

        updateScreen();

        Log.i(
                PERFORMANCE_TAG,
                "NEW GAME STARTED"
        );
    }

    // ==========================================
    // DESTROY
    // ==========================================

    @Override
    protected void onDestroy() {

        saveCurrentGame();

        handler.removeCallbacksAndMessages(null);

        super.onDestroy();
    }
}
