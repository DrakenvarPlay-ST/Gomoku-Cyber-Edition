
package com.example.gomoku.ui;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.gomoku.R;
import com.example.gomoku.audio.MusicPlayer;
import com.example.gomoku.audio.PlaylistManager;

import java.util.Locale;

public class MusicActivity extends Activity {

    private MusicPlayer musicPlayer;

    private TextView title;
    private TextView artist;
    private TextView artwork;
    private TextView currentTime;
    private TextView duration;
    private TextView playlistCount;

    private Button playButton;
    private Button shuffleButton;
    private Button repeatButton;

    private SeekBar seekBar;
    private SeekBar volumeBar;

    private boolean userSeeking = false;

    private int lastTrackIndex = -1;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable progressUpdater = new Runnable() {

        @Override
        public void run() {

            if (isFinishing()) {
                return;
            }

            updateScreen();

            handler.postDelayed(this, 200);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(
                android.graphics.Color.rgb(15, 8, 25)
        );

        getWindow().setNavigationBarColor(
                android.graphics.Color.rgb(15, 8, 25)
        );

        setContentView(R.layout.activity_music);

        musicPlayer = MusicPlayer.getInstance(this);

        title = findViewById(R.id.txtMusicTitle);
        artist = findViewById(R.id.txtMusicArtist);
        artwork = findViewById(R.id.txtMusicArtwork);

        currentTime = findViewById(R.id.txtMusicCurrentTime);
        duration = findViewById(R.id.txtMusicDuration);

        playlistCount = findViewById(R.id.txtPlaylistCount);

        playButton = findViewById(R.id.btnMusicPlay);
        shuffleButton = findViewById(R.id.btnMusicShuffle);
        repeatButton = findViewById(R.id.btnMusicRepeat);

        seekBar = findViewById(R.id.seekMusic);
        volumeBar = findViewById(R.id.seekMusicVolume);

        setupButtons();
        setupSeekBars();

        updatePlaylistCount();
        updateScreen();

    }

    // BUTTONS

    private void setupButtons() {

        // PLAY / PAUSE

        playButton.setOnClickListener(v -> {

            if (musicPlayer.getPlaylist().isEmpty()) {

                Toast.makeText(
                        this,
                        "NO MUSIC FILES FOUND",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            musicPlayer.togglePlayback();

            updateScreen();
        });

        // NEXT

        findViewById(R.id.btnMusicNext)
                .setOnClickListener(v -> {

                    musicPlayer.next();

                    lastTrackIndex = -1;

                    updateScreen();
                });

        // PREVIOUS

        findViewById(R.id.btnMusicPrevious)
                .setOnClickListener(v -> {

                    musicPlayer.previous();

                    lastTrackIndex = -1;

                    updateScreen();
                });

        // SHUFFLE

        shuffleButton.setOnClickListener(v -> {

            musicPlayer.toggleShuffle();

            updateModes();
        });

        // REPEAT

        repeatButton.setOnClickListener(v -> {

            musicPlayer.toggleRepeat();

            updateModes();

            Toast.makeText(
                    this,
                    musicPlayer.isRepeatEnabled()
                            ? "REPEAT ONE: ON"
                            : "REPEAT ONE: OFF",
                    Toast.LENGTH_SHORT
            ).show();
        });

        // BACK TO MENU

        findViewById(R.id.btnMusicBack)
                .setOnClickListener(v -> finish());
    }

    // SEEKBARS

    private void setupSeekBars() {

        seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        if (fromUser) {

                            currentTime.setText(
                                    formatTime(progress)
                            );
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {

                        userSeeking = true;
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {

                        int position = seekBar.getProgress();

                        musicPlayer.seekTo(position);

                        currentTime.setText(
                                formatTime(position)
                        );

                        userSeeking = false;
                    }
                }
        );

        volumeBar.setMax(100);

        volumeBar.setProgress(
                Math.round(musicPlayer.getVolume() * 100)
        );

        volumeBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser) {

                        if (fromUser) {

                            musicPlayer.setVolume(
                                    progress / 100f
                            );
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar seekBar) {
                    }
                }
        );
    }

    // TRACK INFORMATION

    private void updateTrackInfo() {

        PlaylistManager.Track track =
                musicPlayer.getCurrentTrack();

        if (track == null) {

            title.setText("TRACK 01");

            artist.setText("P.S. HOTLINE MIAMI");

            artwork.setText("G");

            return;
        }

        title.setText(track.getTitle());

        artist.setText("P.S. HOTLINE MIAMI");

        artwork.setText("G");
    }

    // PLAYLIST COUNT

    private void updatePlaylistCount() {

        playlistCount.setText(
                "PLAYLIST: "
                        + musicPlayer.getPlaylist().getSize()
                        + " TRACKS"
        );
    }

    // PLAY BUTTON

    private void updatePlayButton() {

        playButton.setText(
                musicPlayer.isPlaying()
                        ? "PAUSE"
                        : "PLAY"
        );
    }

    // SHUFFLE / REPEAT

    private void updateModes() {

        shuffleButton.setAlpha(
                musicPlayer.isShuffleEnabled()
                        ? 1f
                        : 0.45f
        );

        repeatButton.setAlpha(
                musicPlayer.isRepeatEnabled()
                        ? 1f
                        : 0.45f
        );
    }

    // UPDATE SCREEN

    private void updateScreen() {

        int currentIndex =
                musicPlayer.getCurrentTrackIndex();

        if (currentIndex != lastTrackIndex) {

            lastTrackIndex = currentIndex;

            updateTrackInfo();

            updateProgress();
        }

        updatePlayButton();

        updateModes();

        updateProgress();
    }

    // PROGRESS

    private void updateProgress() {

        if (!musicPlayer.isPrepared()) {

            return;
        }

        int position =
                musicPlayer.getCurrentPosition();

        int total =
                musicPlayer.getDuration();

        if (!userSeeking) {

            seekBar.setMax(Math.max(total, 1));

            seekBar.setProgress(
                    Math.min(position, total)
            );

            currentTime.setText(
                    formatTime(position)
            );
        }

        duration.setText(
                formatTime(total)
        );
    }

    // TIME FORMAT

    private String formatTime(int milliseconds) {

        int seconds = milliseconds / 1000;

        int minutes = seconds / 60;

        seconds = seconds % 60;

        return String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutes,
                seconds
        );
    }

    // LIFECYCLE

    @Override
    protected void onResume() {

        super.onResume();

        handler.removeCallbacks(progressUpdater);

        updateScreen();

        handler.post(progressUpdater);
    }

    @Override
    protected void onPause() {

        handler.removeCallbacks(progressUpdater);

        super.onPause();
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacksAndMessages(null);

        // Не останавливаем ExoPlayer.
        // Музыка продолжает играть при выходе из Activity.

        super.onDestroy();
    }
}
