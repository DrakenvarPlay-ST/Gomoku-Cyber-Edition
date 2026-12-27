package com.example.game.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.game.R;

public class MainMenuActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(
                Color.rgb(8, 11, 22)
        );

        getWindow().setNavigationBarColor(
                Color.rgb(8, 11, 22)
        );

        setContentView(R.layout.activity_main_menu);

        // SINGLE PLAYER

        findViewById(R.id.btnSinglePlayer)
                .setOnClickListener(v ->
                        open(MainActivity.class));

        // AI ARENA

        findViewById(R.id.btnArena)
                .setOnClickListener(v ->
                        open(ArenaActivity.class));

        // AI SHOWCASE

        findViewById(R.id.btnShowcase)
                .setOnClickListener(v ->
                        open(ShowcaseActivity.class));

        // MULTIPLAYER

        findViewById(R.id.btnMultiplayer)
                .setOnClickListener(v ->
                        open(MultiplayerActivity.class));

        // STATISTICS

        findViewById(R.id.btnStatistics)
                .setOnClickListener(v ->
                        open(StatisticsActivity.class));

        // SETTINGS

        findViewById(R.id.btnSettings)
                .setOnClickListener(v ->
                        open(SettingsActivity.class));

        // GOMOKU RADIO

        findViewById(R.id.btnOpenMusic)
                .setOnClickListener(v ->
                        open(MusicActivity.class));

        // GAME HUB

        findViewById(R.id.btnGameHub)
                .setOnClickListener(v ->
                        open(GameHubActivity.class));

        // GAME RULES

        findViewById(R.id.btnRules)
                .setOnClickListener(v ->
                        showRulesDialog());
    }

    // ==========================================
    // GAME RULES DIALOG
    // ==========================================

    private void showRulesDialog() {

        ScrollView scrollView = new ScrollView(this);

        LinearLayout container = new LinearLayout(this);

        container.setOrientation(
                LinearLayout.VERTICAL
        );

        container.setPadding(
                dp(24),
                dp(24),
                dp(24),
                dp(16)
        );

        // TITLE

        TextView title = new TextView(this);

        title.setText("GAME RULES");

        title.setTextColor(
                getColor(R.color.cyber_blue)
        );

        title.setTextSize(25);

        title.setTypeface(
                android.graphics.Typeface.DEFAULT_BOLD
        );

        container.addView(title);

        // RULES

        addRule(
                container,
                "01  /  ЦЕЛЬ ИГРЫ",
                "Собери пять своих знаков подряд " +
                        "раньше соперника."
        );

        addRule(
                container,
                "02  /  ИГРОВОЕ ПОЛЕ",
                "Игра проходит на поле размером " +
                        "10 × 10 клеток. Каждый участник " +
                        "использует собственный знак — X или O."
        );

        addRule(
                container,
                "03  /  ПОРЯДОК ХОДОВ",
                "Первым ходит игрок X. Участники " +
                        "по очереди занимают свободные клетки. " +
                        "За один ход можно поставить один знак."
        );

        addRule(
                container,
                "04  /  УСЛОВИЯ ПОБЕДЫ",
                "Выстрой непрерывную линию из пяти " +
                        "своих знаков в одном из направлений:\n\n" +
                        "• По горизонтали\n" +
                        "• По вертикали\n" +
                        "• По диагонали слева направо\n" +
                        "• По диагонали справа налево"
        );

        addRule(
                container,
                "05  /  НИЧЬЯ",
                "Если все клетки заполнены и никто " +
                        "не собрал победную комбинацию, " +
                        "партия заканчивается ничьей."
        );

        addRule(
                container,
                "06  /  УПРАВЛЕНИЕ",
                "UNDO — отменить два последних хода.\n\n" +
                        "NEW GAME — начать новую партию.\n\n" +
                        "SHARE RESULT — поделиться результатом.\n\n" +
                        "BACK TO MENU — вернуться в главное меню."
        );

        addRule(
                container,
                "07  /  СОВЕТ ПО СТРАТЕГИИ",
                "Контролируй центр поля, блокируй " +
                        "опасные комбинации соперника и " +
                        "создавай несколько угроз одновременно. " +
                        "Заставь противника защищаться, " +
                        "пока готовишь решающий ход."
        );

        scrollView.addView(container);

        AlertDialog dialog = new AlertDialog.Builder(this)

                .setView(scrollView)

                .setPositiveButton(
                        "ПОНЯТНО",
                        (d, which) -> d.dismiss()
                )

                .create();

        dialog.show();

        if (dialog.getWindow() != null) {

            dialog.getWindow()
                    .setBackgroundDrawableResource(
                            R.drawable.bg_card
                    );
        }

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(
                        getColor(R.color.cyber_blue)
                );
    }

    // ==========================================
    // ADD RULE SECTION
    // ==========================================

    private void addRule(
            LinearLayout container,
            String heading,
            String description
    ) {

        TextView ruleTitle = new TextView(this);

        ruleTitle.setText(heading);

        ruleTitle.setTextColor(
                getColor(R.color.cyber_purple)
        );

        ruleTitle.setTextSize(16);

        ruleTitle.setTypeface(
                android.graphics.Typeface.DEFAULT_BOLD
        );

        ruleTitle.setPadding(
                0,
                dp(22),
                0,
                dp(8)
        );

        container.addView(ruleTitle);

        TextView ruleText = new TextView(this);

        ruleText.setText(description);

        ruleText.setTextColor(
                getColor(R.color.cyber_text)
        );

        ruleText.setTextSize(15);

        ruleText.setLineSpacing(
                dp(3),
                1.0f
        );

        container.addView(ruleText);
    }

    // ==========================================
    // DP TO PIXELS
    // ==========================================

    private int dp(int value) {

        return Math.round(
                TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP,
                        value,
                        getResources().getDisplayMetrics()
                )
        );
    }

    // ==========================================
    // OPEN ACTIVITY
    // ==========================================

    private void open(Class<? extends Activity> activity) {

        Intent intent = new Intent(
                this,
                activity
        );

        startActivity(intent);

        overridePendingTransition(
                android.R.anim.fade_in,
                android.R.anim.fade_out
        );
    }
}