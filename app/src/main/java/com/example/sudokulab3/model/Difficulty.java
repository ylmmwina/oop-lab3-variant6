package com.example.sudokulab3.model;

public enum Difficulty {
    EASY(36), MEDIUM(44), HARD(50);

    private final int removedCells;

    Difficulty(int removedCells) {
        this.removedCells = removedCells;
    }

    public int getRemovedCells() {
        return removedCells;
    }
}
