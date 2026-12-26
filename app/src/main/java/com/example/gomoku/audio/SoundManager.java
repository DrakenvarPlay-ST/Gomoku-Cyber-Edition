package com.example.gomoku.audio;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

public class SoundManager {

    private final SoundPool soundPool;

    private int moveSound = 0;
    private int winSound = 0;

    private boolean enabled = true;

    public SoundManager(Context context) {

        AudioAttributes attributes =
                new AudioAttributes.Builder()
                        .setUsage(
                                AudioAttributes.USAGE_GAME
                        )
                        .setContentType(
                                AudioAttributes.CONTENT_TYPE_SONIFICATION
                        )
                        .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attributes)
                .build();
    }

    public void setMoveSound(int soundId) {
        moveSound = soundId;
    }

    public void setWinSound(int soundId) {
        winSound = soundId;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void playMove() {
        if (enabled && moveSound != 0) {
            soundPool.play(
                    moveSound, 1f, 1f, 1, 0, 1f
            );
        }
    }

    public void playWin() {
        if (enabled && winSound != 0) {
            soundPool.play(
                    winSound, 1f, 1f, 1, 0, 1f
            );
        }
    }

    public void release() {
        soundPool.release();
    }
}