
package com.example.gomoku.audio;

import android.content.Context;
import android.net.Uri;

import androidx.media3.common.C;
import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;

import java.util.ArrayList;
import java.util.List;

public class MusicPlayer {

    private static MusicPlayer instance;

    private final Context context;
    private final PlaylistManager playlist;

    private ExoPlayer player;

    private boolean shuffle = false;

    // false = повтор всего плейлиста
    // true = повтор одной композиции
    private boolean repeat = false;

    private float volume = 0.7f;

    // CONSTRUCTOR

    private MusicPlayer(Context context) {

        this.context = context.getApplicationContext();

        playlist = new PlaylistManager(this.context);

        initializePlayer();
    }

    // SINGLETON

    public static synchronized MusicPlayer getInstance(Context context) {

        if (instance == null) {
            instance = new MusicPlayer(context);
        }

        return instance;
    }

    // INITIALIZE PLAYER

    private void initializePlayer() {

        player = new ExoPlayer.Builder(context).build();

        List<MediaItem> mediaItems = new ArrayList<>();

        // Загружаем все 14 композиций

        for (PlaylistManager.Track track : playlist.getTracks()) {

            Uri uri = Uri.parse(
                    "android.resource://"
                            + context.getPackageName()
                            + "/"
                            + track.getResourceId()
            );

            mediaItems.add(
                    MediaItem.fromUri(uri)
            );
        }

        if (mediaItems.isEmpty()) {
            return;
        }

        // Добавляем очередь композиций

        player.setMediaItems(mediaItems);

        // Громкость

        player.setVolume(volume);

        // Перемешивание выключено

        player.setShuffleModeEnabled(false);

        // Повтор всего плейлиста

        player.setRepeatMode(Player.REPEAT_MODE_ALL);

        // Подготавливаем воспроизведение

        player.prepare();
    }

    // PLAYLIST

    public PlaylistManager getPlaylist() {
        return playlist;
    }

    // CURRENT TRACK INDEX

    public int getCurrentTrackIndex() {

        if (player == null || playlist.isEmpty()) {
            return -1;
        }

        int index = player.getCurrentMediaItemIndex();

        if (index < 0 || index >= playlist.getSize()) {
            return -1;
        }

        return index;
    }

    // CURRENT TRACK

    public PlaylistManager.Track getCurrentTrack() {

        return playlist.getTrack(
                getCurrentTrackIndex()
        );
    }

    // PLAYER STATE

    public boolean isPlaying() {

        return player != null && player.isPlaying();
    }

    public boolean isPrepared() {

        return player != null
                && player.getPlaybackState() == Player.STATE_READY;
    }

    public boolean isShuffleEnabled() {
        return shuffle;
    }

    public boolean isRepeatEnabled() {
        return repeat;
    }

    // SHUFFLE

    public void toggleShuffle() {

        shuffle = !shuffle;

        if (player != null) {

            player.setShuffleModeEnabled(shuffle);
        }
    }

    // REPEAT

    public void toggleRepeat() {

        repeat = !repeat;

        if (player != null) {

            if (repeat) {

                // Повторяем только текущий трек

                player.setRepeatMode(
                        Player.REPEAT_MODE_ONE
                );

            } else {

                // Повторяем весь плейлист

                player.setRepeatMode(
                        Player.REPEAT_MODE_ALL
                );
            }
        }
    }

    // PLAY

    public void play() {

        if (player == null || playlist.isEmpty()) {
            return;
        }

        if (player.getPlaybackState() == Player.STATE_IDLE) {

            player.prepare();
        }

        if (player.getPlaybackState() == Player.STATE_ENDED) {

            player.seekTo(0, 0);
        }

        player.play();
    }

    // PAUSE

    public void pause() {

        if (player != null) {

            player.pause();
        }
    }

    // TOGGLE PLAYBACK

    public void togglePlayback() {

        if (isPlaying()) {

            pause();

        } else {

            play();
        }
    }

    // PLAY SELECTED TRACK

    public void playTrack(int index) {

        if (player == null) {
            return;
        }

        if (index < 0 || index >= playlist.getSize()) {
            return;
        }

        // Переходим к выбранной композиции

        player.seekTo(index, 0);

        player.play();
    }

    // NEXT TRACK

    public void next() {

        if (player == null || playlist.isEmpty()) {
            return;
        }

        // ExoPlayer учитывает Shuffle и Repeat.
        // При выключенном Shuffle TRACK 14
        // автоматически сменится на TRACK 01.

        player.seekToNextMediaItem();

        player.play();
    }

    // PREVIOUS TRACK

    public void previous() {

        if (player == null || playlist.isEmpty()) {
            return;
        }

        // При выключенном Shuffle TRACK 01
        // переключится на TRACK 14.

        player.seekToPreviousMediaItem();

        player.play();
    }

    // VOLUME

    public void setVolume(float value) {

        volume = Math.max(
                0f,
                Math.min(1f, value)
        );

        if (player != null) {

            player.setVolume(volume);
        }
    }

    public float getVolume() {
        return volume;
    }

    // CURRENT POSITION

    public int getCurrentPosition() {

        if (player == null) {
            return 0;
        }

        long position = player.getCurrentPosition();

        return (int) Math.max(
                0,
                Math.min(position, Integer.MAX_VALUE)
        );
    }

    // DURATION

    public int getDuration() {

        if (player == null) {
            return 0;
        }

        long duration = player.getDuration();

        if (duration == C.TIME_UNSET || duration < 0) {
            return 0;
        }

        return (int) Math.min(
                duration,
                Integer.MAX_VALUE
        );
    }

    // SEEK

    public void seekTo(int position) {

        if (player == null) {
            return;
        }

        if (player.getPlaybackState() == Player.STATE_IDLE) {
            return;
        }

        int safePosition = Math.max(
                0,
                Math.min(position, getDuration())
        );

        // Перемотка внутри текущей композиции

        player.seekTo(safePosition);
    }

    // STOP

    public void stop() {

        if (player != null) {

            player.pause();

            player.seekTo(0, 0);
        }
    }

    // RELEASE PLAYER

    public void release() {

        if (player != null) {

            player.release();

            player = null;
        }

        instance = null;
    }
}

