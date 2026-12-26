
package com.example.gomoku.ui;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import com.example.gomoku.R;
import com.example.gomoku.ai.Difficulty;
import com.example.gomoku.arena.BotMatchConfig;
import com.example.gomoku.arena.BotMatchController;
import com.example.gomoku.game.Move;
import com.example.gomoku.game.Player;

public class ShowcaseActivity extends Activity {

    private BotMatchController controller;

    private GameBoardView board;

    private TextView info;
    private TextView analysis;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private boolean playing = false;

    private final Runnable loop = new Runnable() {
        @Override
        public void run() {

            if (!playing || isFinishing()) {
                return;
            }

            if (controller.getEngine().isGameOver()) {
                playing = false;
                analysis.setText("SHOWCASE FINISHED");
                return;
            }

            controller.playNextMove();

            updateBoard();

            Move move = controller.getEngine().getLastMove();

            if (move != null) {

                String player = move.getPlayer() == Player.X
                        ? "MEDIUM"
                        : "EXPERT";

                analysis.setText(
                        player
                                + " | ROW "
                                + (move.getRow() + 1)
                                + " | COL "
                                + (move.getCol() + 1)
                );
            }

            if (controller.getEngine().isGameOver()) {
                playing = false;
                analysis.setText("SHOWCASE FINISHED");
                return;
            }

            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_showcase);

        board = findViewById(R.id.showcaseBoard);
        info = findViewById(R.id.txtShowcaseInfo);
        analysis = findViewById(R.id.txtShowcaseAnalysis);

        BotMatchConfig config = new BotMatchConfig(
                Difficulty.MEDIUM,
                Difficulty.EXPERT
        );

        controller = new BotMatchController(config);

        board.setBoard(controller.getEngine().getBoard());

        findViewById(R.id.btnShowcaseStart)
                .setOnClickListener(v -> startShowcase());

        findViewById(R.id.btnShowcasePause)
                .setOnClickListener(v -> toggleShowcase());

        findViewById(R.id.btnBackToMenu)
                .setOnClickListener(v -> finish());

    }

    private void startShowcase() {

        handler.removeCallbacks(loop);

        controller.resetSeries();
        controller.start();

        playing = true;

        info.setText("MEDIUM VS EXPERT");
        analysis.setText("BATTLE STARTED");

        handler.post(loop);
    }

    private void toggleShowcase() {

        if (!playing) {

            if (controller.isPaused()) {

                controller.resume();

                playing = true;

                handler.post(loop);
            }

        } else {

            playing = false;

            controller.pause();

            handler.removeCallbacks(loop);

            analysis.setText("SHOWCASE PAUSED");
        }
    }

    private void updateBoard() {

        board.setBoard(controller.getEngine().getBoard());

        board.setLastMove(
                controller.getEngine().getLastMove()
        );

        board.setWinningLine(
                controller.getEngine().getWinningLine()
        );
    }

    @Override
    protected void onDestroy() {

        playing = false;

        handler.removeCallbacksAndMessages(null);

        if (controller != null) {
            controller.stop();
        }

        super.onDestroy();
    }
}
