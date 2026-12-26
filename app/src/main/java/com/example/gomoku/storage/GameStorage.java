
package com.example.gomoku.storage;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.gomoku.game.Move;
import com.example.gomoku.game.Player;

import java.util.ArrayList;
import java.util.List;

public class GameStorage {

    private static final String PREFS_NAME =
            "gomoku_statistics";

    private static final String SAVE_PREFS_NAME =
            "gomoku_saved_game";

    private static final String PLAYER_WINS = "player_wins";
    private static final String BOT_WINS = "bot_wins";
    private static final String DRAWS = "draws";
    private static final String ARENA_X_WINS = "arena_x";
    private static final String ARENA_O_WINS = "arena_o";
    private static final String MULTIPLAYER_GAMES =
            "multiplayer_games";

    private static final String SAVED_MOVES = "saved_moves";

    private final SharedPreferences preferences;
    private final SharedPreferences savePreferences;

    public GameStorage(Context context) {

        Context appContext = context.getApplicationContext();

        preferences = appContext.getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
        );

        savePreferences = appContext.getSharedPreferences(
                SAVE_PREFS_NAME,
                Context.MODE_PRIVATE
        );
    }

    // ==========================================
    // STATISTICS
    // ==========================================

    public int getPlayerWins() {
        return preferences.getInt(PLAYER_WINS, 0);
    }

    public int getBotWins() {
        return preferences.getInt(BOT_WINS, 0);
    }

    public int getDraws() {
        return preferences.getInt(DRAWS, 0);
    }

    public int getArenaXWins() {
        return preferences.getInt(ARENA_X_WINS, 0);
    }

    public int getArenaOWins() {
        return preferences.getInt(ARENA_O_WINS, 0);
    }

    public int getMultiplayerGames() {
        return preferences.getInt(MULTIPLAYER_GAMES, 0);
    }

    public void addPlayerWin() {
        increment(PLAYER_WINS);
    }

    public void addBotWin() {
        increment(BOT_WINS);
    }

    public void addDraw() {
        increment(DRAWS);
    }

    public void addArenaXWin() {
        increment(ARENA_X_WINS);
    }

    public void addArenaOWin() {
        increment(ARENA_O_WINS);
    }

    public void addMultiplayerGame() {
        increment(MULTIPLAYER_GAMES);
    }

    private void increment(String key) {

        int currentValue = preferences.getInt(key, 0);

        preferences.edit()
                .putInt(key, currentValue + 1)
                .apply();
    }

    public void resetStatistics() {

        preferences.edit()
                .clear()
                .apply();
    }

    // ==========================================
    // GAME AUTOSAVE
    // ==========================================

    public void saveGame(List<Move> moves) {

        if (moves == null || moves.isEmpty()) {
            clearSavedGame();
            return;
        }

        StringBuilder builder = new StringBuilder();

        for (Move move : moves) {

            if (move == null || move.getPlayer() == null) {
                continue;
            }

            builder.append(move.getRow())
                    .append(",")
                    .append(move.getCol())
                    .append(",")
                    .append(move.getPlayer().name())
                    .append(";");
        }

        savePreferences.edit()
                .putString(SAVED_MOVES, builder.toString())
                .apply();
    }

    // ==========================================
    // LOAD SAVED GAME
    // ==========================================

    public List<Move> loadGame() {

        List<Move> moves = new ArrayList<>();

        String savedData = savePreferences.getString(
                SAVED_MOVES,
                ""
        );

        if (savedData == null || savedData.isEmpty()) {
            return moves;
        }

        try {

            String[] entries = savedData.split(";");

            for (String entry : entries) {

                if (entry.isEmpty()) {
                    continue;
                }

                String[] parts = entry.split(",");

                if (parts.length != 3) {
                    return new ArrayList<>();
                }

                int row = Integer.parseInt(parts[0]);
                int col = Integer.parseInt(parts[1]);

                Player player = Player.valueOf(parts[2]);

                moves.add(new Move(row, col, player));
            }

        } catch (Exception e) {

            clearSavedGame();

            return new ArrayList<>();
        }

        return moves;
    }

    // ==========================================
    // CHECK SAVED GAME
    // ==========================================

    public boolean hasSavedGame() {

        String data = savePreferences.getString(
                SAVED_MOVES,
                ""
        );

        return data != null && !data.isEmpty();
    }

    // ==========================================
    // DELETE SAVED GAME
    // ==========================================

    public void clearSavedGame() {

        savePreferences.edit()
                .remove(SAVED_MOVES)
                .apply();
    }
}
