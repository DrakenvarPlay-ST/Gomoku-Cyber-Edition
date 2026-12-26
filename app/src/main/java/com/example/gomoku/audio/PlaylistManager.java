
package com.example.gomoku.audio;

import android.content.Context;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlaylistManager {

    private static final String TAG = "GomokuPlaylist";

    public static class Track {

        private final String title;
        private final String artist;
        private final int resourceId;

        public Track(String title, String artist, int resourceId) {
            this.title = title;
            this.artist = artist;
            this.resourceId = resourceId;
        }

        public String getTitle() {
            return title;
        }

        public String getArtist() {
            return artist;
        }

        public int getResourceId() {
            return resourceId;
        }
    }

    private final List<Track> tracks = new ArrayList<>();

    public PlaylistManager(Context context) {

        Context appContext = context.getApplicationContext();

        // Загружаем ровно 14 файлов:
        // track_01.m4a — track_14.m4a

        for (int i = 1; i <= 14; i++) {

            String resourceName = String.format(
                    Locale.US,
                    "track_%02d",
                    i
            );

            int resourceId = appContext.getResources().getIdentifier(
                    resourceName,
                    "raw",
                    appContext.getPackageName()
            );

            if (resourceId == 0) {

                Log.e(TAG, "FILE NOT FOUND: " + resourceName);

                continue;
            }

            String title = String.format(
                    Locale.US,
                    "TRACK %02d",
                    i
            );

            tracks.add(new Track(
                    title,
                    "P.S. HOTLINE MIAMI",
                    resourceId
            ));

            Log.d(TAG, "LOADED: " + title);
        }

        Log.d(
                TAG,
                "TOTAL TRACKS: " + tracks.size()
        );
    }

    public List<Track> getTracks() {
        return new ArrayList<>(tracks);
    }

    public Track getTrack(int position) {

        if (position < 0 || position >= tracks.size()) {
            return null;
        }

        return tracks.get(position);
    }

    public int getSize() {
        return tracks.size();
    }

    public boolean isEmpty() {
        return tracks.isEmpty();
    }
}
