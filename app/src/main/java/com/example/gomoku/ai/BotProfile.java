package com.example.gomoku.ai;

public class BotProfile {

    private final String name;
    private final String description;
    private final Difficulty difficulty;
    private final String personality;

    public BotProfile(
            String name,
            String description,
            Difficulty difficulty,
            String personality) {

        this.name = name;
        this.description = description;
        this.difficulty = difficulty;
        this.personality = personality;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public String getPersonality() {
        return personality;
    }

    public static BotProfile create(Difficulty difficulty) {

        switch (difficulty) {

            case EASY:
                return new BotProfile(
                        "ROOKIE",
                        "Начинающий стратег",
                        Difficulty.EASY,
                        "Случайные решения"
                );

            case MEDIUM:
                return new BotProfile(
                        "NEURAL",
                        "Сбалансированный интеллект",
                        Difficulty.MEDIUM,
                        "Атака и защита"
                );

            case HARD:
                return new BotProfile(
                        "PHANTOM",
                        "Продвинутый интеллект",
                        Difficulty.HARD,
                        "Тактический анализ"
                );

            case EXPERT:
                return new BotProfile(
                        "OVERLORD",
                        "Экспертный интеллект",
                        Difficulty.EXPERT,
                        "Глубокий анализ"
                );

            default:
                throw new IllegalArgumentException(
                        "Неизвестный уровень сложности"
                );
        }
    }
}