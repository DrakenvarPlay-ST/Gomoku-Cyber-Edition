package com.example.gomoku.storage;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MatchHistory {

    private static final String PREFS = "match_history";
    private static final String KEY = "matches";

    private final SharedPreferences preferences;

    public MatchHistory(Context context) {

        preferences = context.getSharedPreferences(
                PREFS,
                Context.MODE_PRIVATE
        );
    }

    public void addMatch(
            String mode,
            String result,
            int moves) {

        JSONArray history = getHistoryArray();

        JSONObject item = new JSONObject();

        try {
            item.put("mode", mode);
            item.put("result", result);
            item.put("moves", moves);
            item.put("date", System.currentTimeMillis());

            history.put(item);

            // Оставляем последние 100 партий.
            JSONArray limited = new JSONArray();

            int start = Math.max(0, history.length() - 100);

            for (int i = start; i < history.length(); i++) {
                limited.put(history.getJSONObject(i));
            }

            preferences.edit()
                    .putString(KEY, limited.toString())
                    .apply();

        } catch (Exception ignored) {
        }
    }

    public List<String> getMatches() {

        List<String> result = new ArrayList<>();

        JSONArray history = getHistoryArray();

        for (int i = history.length() - 1; i >= 0; i--) {

            JSONObject item = history.optJSONObject(i);

            if (item == null) continue;

            String mode = item.optString("mode");
            String winner = item.optString("result");
            int moves = item.optInt("moves");

            result.add(
                    mode + " | " + winner
                            + " | Ходов: " + moves
            );
        }

        return result;
    }

    private JSONArray getHistoryArray() {

        String saved = preferences.getString(KEY, "[]");

        try {
            return new JSONArray(saved);
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    public void clear() {
        preferences.edit().remove(KEY).apply();
    }
}