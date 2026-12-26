
package com.example.gomoku.nativefeatures;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

public class HapticManager {

    private final Vibrator vibrator;
    private boolean enabled = true;

    public HapticManager(Context context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {

            VibratorManager manager =
                    (VibratorManager) context.getSystemService(
                            Context.VIBRATOR_MANAGER_SERVICE
                    );

            vibrator = manager != null
                    ? manager.getDefaultVibrator()
                    : null;

        } else {

            vibrator = (Vibrator) context.getSystemService(
                    Context.VIBRATOR_SERVICE
            );
        }
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void onMove() {
        vibrate(24);
    }

    public void onGameFinished() {
        vibrate(90);
    }

    private void vibrate(long durationMs) {

        if (!enabled || vibrator == null
                || !vibrator.hasVibrator()) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            vibrator.vibrate(
                    VibrationEffect.createOneShot(
                            durationMs,
                            VibrationEffect.DEFAULT_AMPLITUDE
                    )
            );

        } else {

            vibrator.vibrate(durationMs);
        }
    }
}
