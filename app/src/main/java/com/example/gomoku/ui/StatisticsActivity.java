
package com.example.gomoku.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.TextView;

import com.example.gomoku.R;
import com.example.gomoku.storage.GameStorage;

public class StatisticsActivity extends Activity {

    private GameStorage storage;

    private TextView playerWins;
    private TextView botWins;
    private TextView draws;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_statistics);

        storage = new GameStorage(this);

        playerWins = findViewById(R.id.txtPlayerWins);
        botWins = findViewById(R.id.txtBotWins);
        draws = findViewById(R.id.txtDraws);

        findViewById(R.id.btnResetStatistics)
                .setOnClickListener(v -> confirmReset());

        findViewById(R.id.btnBackToMenu)
                .setOnClickListener(v -> finish());

        updateStatistics();
    }

    private void updateStatistics() {

        playerWins.setText(
                "PLAYER WINS: " + storage.getPlayerWins()
        );

        botWins.setText(
                "BOT WINS: " + storage.getBotWins()
        );

        draws.setText(
                "DRAWS: " + storage.getDraws()
        );
    }

    private void confirmReset() {

        new AlertDialog.Builder(this)
                .setTitle("RESET STATISTICS?")
                .setMessage("All saved results will be erased.")
                .setPositiveButton(
                        "RESET",
                        (dialog, which) -> {
                            storage.resetStatistics();
                            updateStatistics();
                        }
                )
                .setNegativeButton("CANCEL", null)
                .show();
    }
}
