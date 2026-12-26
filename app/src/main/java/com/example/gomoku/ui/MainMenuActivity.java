
package com.example.gomoku.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import com.example.gomoku.R;

public class MainMenuActivity extends Activity {

    private Button single;
    private Button arena;
    private Button showcase;
    private Button multiplayer;
    private Button statistics;
    private Button settings;
    private Button music;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(
                android.graphics.Color.rgb(8, 11, 22)
        );

        getWindow().setNavigationBarColor(
                android.graphics.Color.rgb(8, 11, 22)
        );

        setContentView(R.layout.activity_main_menu);

        // Получаем кнопки главного меню

        single = findViewById(R.id.btnSinglePlayer);
        arena = findViewById(R.id.btnArena);
        showcase = findViewById(R.id.btnShowcase);
        multiplayer = findViewById(R.id.btnMultiplayer);
        statistics = findViewById(R.id.btnStatistics);
        settings = findViewById(R.id.btnSettings);

        // Кнопка музыкального центра

        music = findViewById(R.id.btnOpenMusic);

        // Открытие игровых режимов

        single.setOnClickListener(v ->
                open(MainActivity.class));

        arena.setOnClickListener(v ->
                open(ArenaActivity.class));

        showcase.setOnClickListener(v ->
                open(ShowcaseActivity.class));

        multiplayer.setOnClickListener(v ->
                open(MultiplayerActivity.class));

        statistics.setOnClickListener(v ->
                open(StatisticsActivity.class));

        settings.setOnClickListener(v ->
                open(SettingsActivity.class));

        // Открытие GOMOKU RADIO

        music.setOnClickListener(v ->
                open(MusicActivity.class));
    }

    private void open(Class<?> activity) {

        Intent intent = new Intent(this, activity);

        startActivity(intent);

        overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
        );
    }
}
