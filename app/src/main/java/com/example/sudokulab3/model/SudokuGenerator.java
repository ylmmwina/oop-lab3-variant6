package com.example.sudokulab3.model;

import java.util.Random;

/** Creates a valid completed board, then removes clues while keeping exactly one solution. */
public final class SudokuGenerator {
    private static final int MAX_ATTEMPTS = 18;

    private SudokuGenerator() { }

    public static SudokuGame generate(Difficulty difficulty) {
        return generate(difficulty, new Random());
    }

    public static SudokuGame generate(Difficulty difficulty, Random random) {
        if (difficulty == null || random == null) throw new IllegalArgumentException("difficulty and random are required");
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            int[][] solution = new int[9][9];
            if (!SudokuSolver.fillRandom(solution, random)) {
                throw new IllegalStateException("Could not create a Sudoku solution");
            }
            int[][] puzzle = SudokuSolver.copy(solution);
            int[] indexes = new int[81];
            for (int i = 0; i < indexes.length; i++) indexes[i] = i;
            for (int i = indexes.length - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                int temp = indexes[i]; indexes[i] = indexes[j]; indexes[j] = temp;
            }

            int removed = 0;
            for (int index : indexes) {
                if (removed == difficulty.getRemovedCells()) break;
                int row = index / 9, col = index % 9;
                int original = puzzle[row][col];
                puzzle[row][col] = 0;
                if (SudokuSolver.countSolutions(puzzle) == 1) {
                    removed++;
                } else {
                    puzzle[row][col] = original;
                }
            }
            if (removed == difficulty.getRemovedCells()) {
                return new SudokuGame(puzzle, solution);
            }
        }
        throw new IllegalStateException("Unable to generate a unique puzzle for " + difficulty);
    }
}
