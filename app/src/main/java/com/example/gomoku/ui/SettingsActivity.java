
package com.example.gomoku.ui;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import com.example.gomoku.R;
import com.example.gomoku.ai.Difficulty;
import com.example.gomoku.storage.GameSettings;

import java.util.Arrays;

public class SettingsActivity extends Activity {

    private GameSettings settings;

    private Spinner difficultySpinner;

    private Switch soundSwitch;
    private Switch vibrationSwitch;
    private Switch animationSwitch;

    private final Difficulty[] difficulties =
            Difficulty.values();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_settings);

        settings = new GameSettings(this);

        difficultySpinner = findViewById(
                R.id.spinnerDifficulty
        );

        soundSwitch = findViewById(R.id.switchSound);

        vibrationSwitch = findViewById(
                R.id.switchVibration
        );

        animationSwitch = findViewById(
                R.id.switchAnimations
        );

        ArrayAdapter<Difficulty> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        difficulties
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        difficultySpinner.setAdapter(adapter);

        int selectedPosition =
                Arrays.asList(difficulties)
                        .indexOf(settings.getDifficulty());

        difficultySpinner.setSelection(
                Math.max(0, selectedPosition)
        );

        soundSwitch.setChecked(
                settings.isSoundEnabled()
        );

        vibrationSwitch.setChecked(
                settings.isVibrationEnabled()
        );

        animationSwitch.setChecked(
                settings.isAnimationEnabled()
        );

        findViewById(R.id.btnSaveSettings)
                .setOnClickListener(v -> saveSettings());

        findViewById(R.id.btnBackToMenu)
                .setOnClickListener(v -> finish());
    }

    private void saveSettings() {

        int position =
                difficultySpinner.getSelectedItemPosition();

        if (position < 0 || position >= difficulties.length) {
            position = 0;
        }

        settings.setDifficulty(difficulties[position]);

        settings.setSoundEnabled(
                soundSwitch.isChecked()
        );

        settings.setVibrationEnabled(
                vibrationSwitch.isChecked()
        );

        settings.setAnimationEnabled(
                animationSwitch.isChecked()
        );

        Toast.makeText(
                this,
                "SETTINGS SAVED",
                Toast.LENGTH_SHORT
        ).show();

        finish();
    }
}
