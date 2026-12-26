
package com.example.gomoku.ui;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;

import com.example.gomoku.R;
import com.example.gomoku.ai.Difficulty;
import com.example.gomoku.arena.BotMatchConfig;
import com.example.gomoku.arena.BotMatchController;
import com.example.gomoku.arena.BotMatchStats;

public class ArenaActivity extends Activity {

    private BotMatchController controller;

    private GameBoardView board;

    private TextView status;
    private TextView stats;

    private Button startButton;
    private Button pauseButton;
    private Button nextButton;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private boolean running = false;

    private final Runnable matchLoop = new Runnable() {
        @Override
        public void run() {

            if (!running || isFinishing()) {
                return;
            }

            if (controller.isPaused()
                    || controller.isStopped()) {
                return;
            }

            controller.playNextMove();

            updateScreen();

            if (controller.isSeriesFinished()) {
                running = false;
                status.setText("SERIES FINISHED!");
                return;
            }

            if (controller.getEngine().isGameOver()) {
                running = false;
                status.setText("MATCH FINISHED!");
                return;
            }

            handler.postDelayed(
                    this,
                    controller.getConfig()
                            .getSpeed()
                            .getDelay()
            );
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_arena);

        board = findViewById(R.id.arenaBoard);
        status = findViewById(R.id.txtArenaStatus);
        stats = findViewById(R.id.txtArenaStats);

        startButton = findViewById(R.id.btnArenaStart);
        pauseButton = findViewById(R.id.btnArenaPause);
        nextButton = findViewById(R.id.btnArenaNext);

        BotMatchConfig config = new BotMatchConfig(
                Difficulty.MEDIUM,
                Difficulty.EXPERT
        );

        config.setSpeed(BotMatchConfig.Speed.NORMAL);
        config.setTotalMatches(10);

        controller = new BotMatchController(config);

        board.setBoard(controller.getEngine().getBoard());

        startButton.setOnClickListener(v -> startBattle());
        pauseButton.setOnClickListener(v -> togglePause());
        nextButton.setOnClickListener(v -> nextMatch());

        findViewById(R.id.btnBackToMenu)
                .setOnClickListener(v -> finish());

        updateScreen();

        status.setText("READY TO BATTLE");
    }

    private void startBattle() {

        if (controller.isSeriesFinished()) {
            controller.resetSeries();
        } else if (controller.getEngine().isGameOver()) {
            controller.nextMatch();
        }

        controller.start();

        running = true;

        status.setText("BATTLE IN PROGRESS");
        pauseButton.setText("PAUSE");

        handler.removeCallbacks(matchLoop);
        handler.post(matchLoop);
    }

    private void togglePause() {

        if (!running) {
            status.setText("PRESS START BATTLE");
            return;
        }

        if (controller.isPaused()) {

            controller.resume();

            status.setText("BATTLE IN PROGRESS");
            pauseButton.setText("PAUSE");

            handler.removeCallbacks(matchLoop);
            handler.post(matchLoop);

        } else {

            controller.pause();

            handler.removeCallbacks(matchLoop);

            status.setText("BATTLE PAUSED");
            pauseButton.setText("RESUME");
        }
    }

    private void nextMatch() {

        handler.removeCallbacks(matchLoop);
        running = false;

        if (controller.isSeriesFinished()) {
            status.setText("SERIES FINISHED!");
            return;
        }

        controller.nextMatch();
        controller.start();

        running = true;

        status.setText(
                "MATCH "
                        + (controller.getCompletedMatches() + 1)
                        + " / "
                        + controller.getConfig().getTotalMatches()
        );

        pauseButton.setText("PAUSE");

        updateScreen();

        handler.post(matchLoop);
    }

    private void updateScreen() {

        board.setBoard(controller.getEngine().getBoard());

        board.setLastMove(controller.getEngine().getLastMove());

        board.setWinningLine(
                controller.getEngine().getWinningLine()
        );

        BotMatchStats result = controller.getStats();

        stats.setText(
                "X: " + result.getBotXWins()
                        + " | O: " + result.getBotOWins()
                        + " | DRAW: " + result.getDraws()
                        + " | MATCHES: "
                        + controller.getCompletedMatches()
        );
    }

    @Override
    protected void onDestroy() {

        running = false;

        handler.removeCallbacksAndMessages(null);

        if (controller != null) {
            controller.stop();
        }

        super.onDestroy();
    }
}
