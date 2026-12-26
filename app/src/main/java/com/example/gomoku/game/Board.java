package com.example.gomoku.game;

import java.util.Arrays;

public class Board {

    public static final int SIZE = 10;
    public static final int EMPTY = 0;

    private final int[][] cells;
    private int occupiedCount;

    public Board() {
        cells = new int[SIZE][SIZE];
        occupiedCount = 0;
    }

    private Board(int[][] source, int sourceOccupiedCount) {
        cells = new int[SIZE][SIZE];

        for (int row = 0; row < SIZE; row++) {
            System.arraycopy(source[row], 0, cells[row], 0, SIZE);
        }

        occupiedCount = sourceOccupiedCount;
    }

    public int getCell(int row, int col) {
        if (!isInside(row, col)) {
            return EMPTY;
        }

        return cells[row][col];
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < SIZE
                && col >= 0 && col < SIZE;
    }

    public boolean isEmpty(int row, int col) {
        return isInside(row, col)
                && cells[row][col] == EMPTY;
    }

    public boolean place(int row, int col, Player player) {
        if (player == null || !isEmpty(row, col)) {
            return false;
        }

        cells[row][col] = player.getValue();
        occupiedCount++;
        return true;
    }

    /**
     * Removes a stone from the specified cell.
     * Returns false if the coordinates are invalid or the cell is empty.
     */
    public boolean remove(int row, int col) {
        if (!isInside(row, col) || cells[row][col] == EMPTY) {
            return false;
        }

        cells[row][col] = EMPTY;
        occupiedCount--;
        return true;
    }

    public boolean isFull() {
        return occupiedCount >= SIZE * SIZE;
    }

    public int getOccupiedCount() {
        return occupiedCount;
    }

    public Board copy() {
        return new Board(cells, occupiedCount);
    }

    public void clear() {
        for (int row = 0; row < SIZE; row++) {
            Arrays.fill(cells[row], EMPTY);
        }

        occupiedCount = 0;
    }
}
