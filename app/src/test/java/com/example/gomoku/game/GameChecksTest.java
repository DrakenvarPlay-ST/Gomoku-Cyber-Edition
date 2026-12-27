package com.example.gomoku.game;

import org.junit.Test;

public class GameChecksTest {

    @Test
    public void first() {
        GameChecks.first();
    }

    @Test
    public void empty() {
        GameChecks.empty();
    }

    @Test
    public void corner() {
        GameChecks.corner();
    }

    @Test
    public void negative() {
        GameChecks.negative();
    }

    @Test
    public void outside() {
        GameChecks.outside();
    }

    @Test
    public void nullPiece() {
        GameChecks.nullPiece();
    }

    @Test
    public void busy() {
        GameChecks.busy();
    }

    @Test
    public void turn() {
        GameChecks.turn();
    }

    @Test
    public void history() {
        GameChecks.history();
    }

    @Test
    public void copy() {
        GameChecks.copy();
    }

    @Test
    public void remove() {
        GameChecks.remove();
    }

    @Test
    public void full() {
        GameChecks.full();
    }

    @Test
    public void four() {
        GameChecks.four();
    }

    @Test
    public void horizontal() {
        GameChecks.horizontal();
    }

    @Test
    public void vertical() {
        GameChecks.vertical();
    }

    @Test
    public void diagonal() {
        GameChecks.diagonal();
    }

    @Test
    public void reverse() {
        GameChecks.reverse();
    }

    @Test
    public void gap() {
        GameChecks.gap();
    }

    @Test
    public void six() {
        GameChecks.six();
    }

    @Test
    public void winner() {
        GameChecks.winner();
    }

    @Test
    public void lock() {
        GameChecks.lock();
    }

    @Test
    public void undoEmpty() {
        GameChecks.undoEmpty();
    }

    @Test
    public void undoPair() {
        GameChecks.undoPair();
    }

    @Test
    public void reset() {
        GameChecks.reset();
    }

    @Test
    public void oWins() {
        GameChecks.oWins();
    }

    @Test
    public void draw() {
        GameChecks.draw();
    }
}