package com.example.sudokulab3.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.sudokulab3.model.Difficulty;
import com.example.sudokulab3.model.SudokuGame;

/** Saves the unfinished puzzle in SharedPreferences between launches. */
public final class GameStorage {
    private static final String FILE = "sudoku_game";
    private GameStorage() { }

    public static void save(Context context, SudokuGame game, Difficulty difficulty) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
                .putString("puzzle", gridToString(game.getPuzzleCopy()))
                .putString("solution", gridToString(game.getSolutionCopy()))
                .putString("entries", gridToString(game.getEntriesCopy()))
                .putString("hinted", boolGridToString(game.getHintedCopy()))
                .putString("difficulty", difficulty.name()).apply();
    }

    public static SavedGame load(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        if (!preferences.contains("puzzle")) return null;
        try {
            int[][] puzzle = stringToGrid(preferences.getString("puzzle", null));
            int[][] solution = stringToGrid(preferences.getString("solution", null));
            int[][] entries = stringToGrid(preferences.getString("entries", null));
            boolean[][] hinted = stringToBoolGrid(preferences.getString("hinted", null));
            Difficulty difficulty = Difficulty.valueOf(preferences.getString("difficulty", "MEDIUM"));
            // Basic state validation; failed or incomplete save triggers a fresh game.
            return new SavedGame(new SudokuGame(puzzle, solution, entries, hinted), difficulty);
        } catch (RuntimeException exception) {
            AppLogger.get().warning("Saved game is missing or invalid; generating a new one");
            return null;
        }
    }

    private static String gridToString(int[][] grid) {
        StringBuilder result = new StringBuilder(81);
        for (int[] row : grid) for (int value : row) result.append((char)('0' + value));
        return result.toString();
    }

    private static String boolGridToString(boolean[][] grid) {
        StringBuilder result = new StringBuilder(81);
        for (boolean[] row : grid) for (boolean cell : row) result.append(cell ? '1' : '0');
        return result.toString();
    }

    private static int[][] stringToGrid(String text) {
        if (text == null || text.length() != 81) throw new IllegalArgumentException("Missing board");
        int[][] result = new int[9][9];
        for (int i = 0; i < 81; i++) {
            char value = text.charAt(i);
            if (value < '0' || value > '9') throw new IllegalArgumentException("Invalid character");
            result[i / 9][i % 9] = value - '0';
        }
        return result;
    }

    private static boolean[][] stringToBoolGrid(String text) {
        if (text == null || text.length() != 81) throw new IllegalArgumentException("Missing hinted grid");
        boolean[][] result = new boolean[9][9];
        for (int i = 0; i < 81; i++) {
            char value = text.charAt(i);
            if (value != '0' && value != '1') throw new IllegalArgumentException("Invalid boolean grid");
            result[i / 9][i % 9] = value == '1';
        }
        return result;
    }

    public static final class SavedGame {
        public final SudokuGame game;
        public final Difficulty difficulty;
        SavedGame(SudokuGame game, Difficulty difficulty) {
            this.game = game;
            this.difficulty = difficulty;
        }
    }
}
