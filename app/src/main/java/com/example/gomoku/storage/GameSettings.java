package com.example.gomoku.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.gomoku.ai.Difficulty;

public class GameSettings {

    private static final String PREFS = "cyber_settings";

    private final SharedPreferences preferences;

    public GameSettings(Context context) {

        preferences = context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    public void setDifficulty(Difficulty difficulty) {

        preferences.edit()
                .putString("difficulty", difficulty.name())
                .apply();
    }

    public Difficulty getDifficulty() {

        String value = preferences.getString(
                "difficulty",
                Difficulty.MEDIUM.name()
        );

        try {
            return Difficulty.valueOf(value);
        } catch (Exception e) {
            return Difficulty.MEDIUM;
        }
    }

    public void setSoundEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean("sound", enabled)
                .apply();
    }

    public boolean isSoundEnabled() {
        return preferences.getBoolean("sound", true);
    }

    public void setVibrationEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean("vibration", enabled)
                .apply();
    }

    public boolean isVibrationEnabled() {
        return preferences.getBoolean("vibration", true);
    }

    public void setAnimationEnabled(boolean enabled) {
        preferences.edit()
                .putBoolean("animations", enabled)
                .apply();
    }

    public boolean isAnimationEnabled() {
        return preferences.getBoolean("animations", true);
    }

    public void setAnimationSpeed(int speed) {
        preferences.edit()
                .putInt("animation_speed", speed)
                .apply();
    }

    public int getAnimationSpeed() {
        return preferences.getInt("animation_speed", 300);
    }
}