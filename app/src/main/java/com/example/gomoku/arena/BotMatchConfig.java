package com.example.gomoku.arena;

import com.example.gomoku.ai.Difficulty;

public class BotMatchConfig {

    public enum Speed {
        SLOW(1500),
        NORMAL(800),
        FAST(250),
        TURBO(50);

        private final long delay;

        Speed(long delay) {
            this.delay = delay;
        }

        public long getDelay() {
            return delay;
        }
    }

    private Difficulty botX;
    private Difficulty botO;

    private Speed speed = Speed.NORMAL;

    private int totalMatches = 1;

    public BotMatchConfig(
            Difficulty botX,
            Difficulty botO) {

        this.botX = botX;
        this.botO = botO;
    }

    public Difficulty getBotX() {
        return botX;
    }

    public Difficulty getBotO() {
        return botO;
    }

    public Speed getSpeed() {
        return speed;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setBotX(Difficulty botX) {
        this.botX = botX;
    }

    public void setBotO(Difficulty botO) {
        this.botO = botO;
    }

    public void setSpeed(Speed speed) {
        this.speed = speed;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = Math.max(1, totalMatches);
    }
}