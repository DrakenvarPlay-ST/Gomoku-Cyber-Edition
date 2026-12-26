package com.example.gomoku.ai;

public enum Difficulty {

    EASY("Новичок", 1),
    MEDIUM("Средний", 2),
    HARD("Сложный", 3),
    EXPERT("Эксперт", 4);

    private final String title;
    private final int level;

    Difficulty(String title, int level) {
        this.title = title;
        this.level = level;
    }

    public String getTitle() {
        return title;
    }

    public int getLevel() {
        return level;
    }

    @Override
    public String toString() {
        return title;
    }
}