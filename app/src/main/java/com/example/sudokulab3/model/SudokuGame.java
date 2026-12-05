package com.example.sudokulab3.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Holds the generated puzzle, user entries and hint cells. Does not depend on Android. */
public final class SudokuGame {
    public enum CheckResult { INCOMPLETE, INCORRECT, SOLVED }

    private final int[][] puzzle;
    private final int[][] solution;
    private final int[][] entries;
    private final boolean[][] hinted;

    public SudokuGame(int[][] puzzle, int[][] solution) {
        this(puzzle, solution, SudokuSolver.copy(puzzle), new boolean[9][9]);
    }

    public SudokuGame(int[][] puzzle, int[][] solution, int[][] entries, boolean[][] hinted) {
        if (!isNineByNine(puzzle) || !isNineByNine(solution) || !isNineByNine(entries)
                || hinted == null || hinted.length != 9 || !isBooleanGrid(hinted)) {
            throw new IllegalArgumentException("Invalid Sudoku grid dimensions");
        }
        if (!SudokuSolver.isValidBoard(puzzle) || !SudokuSolver.isValidBoard(solution)) {
            throw new IllegalArgumentException("Invalid Sudoku board");
        }
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (solution[r][c] == 0 || entries[r][c] < 0 || entries[r][c] > 9
                        || (puzzle[r][c] != 0 && puzzle[r][c] != solution[r][c])
                        || (puzzle[r][c] != 0 && entries[r][c] != puzzle[r][c])
                        || (hinted[r][c] && (puzzle[r][c] != 0 || entries[r][c] != solution[r][c]))) {
                    throw new IllegalArgumentException("Inconsistent Sudoku state");
                }
            }
        }
        this.puzzle = SudokuSolver.copy(puzzle);
        this.solution = SudokuSolver.copy(solution);
        this.entries = SudokuSolver.copy(entries);
        this.hinted = copy(hinted);
    }

    public int getValue(int row, int col) { return entries[row][col]; }
    public int getSolutionValue(int row, int col) { return solution[row][col]; }
    public boolean isGiven(int row, int col) { return puzzle[row][col] != 0; }
    public boolean isHinted(int row, int col) { return hinted[row][col]; }
    public boolean isLocked(int row, int col) { return isGiven(row, col) || hinted[row][col]; }
    public boolean isWrong(int row, int col) {
        return entries[row][col] != 0 && entries[row][col] != solution[row][col];
    }

    public boolean setCell(int row, int col, int digit) {
        if (row < 0 || row >= 9 || col < 0 || col >= 9 || digit < 0 || digit > 9 || isLocked(row, col)) {
            return false;
        }
        entries[row][col] = digit;
        return true;
    }

    /** Fills one currently empty or wrong editable cell with its correct value. */
    public boolean revealHint(Random random) {
        List<int[]> candidates = new ArrayList<>();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (!isLocked(r, c) && entries[r][c] != solution[r][c]) candidates.add(new int[]{r, c});
            }
        }
        if (candidates.isEmpty()) return false;
        int[] cell = candidates.get(random.nextInt(candidates.size()));
        entries[cell[0]][cell[1]] = solution[cell[0]][cell[1]];
        hinted[cell[0]][cell[1]] = true;
        return true;
    }

    public CheckResult check() {
        boolean hasError = false;
        boolean hasEmpty = false;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (entries[r][c] == 0) hasEmpty = true;
                else if (isWrong(r, c)) hasError = true;
            }
        }
        if (hasError) return CheckResult.INCORRECT;
        return hasEmpty ? CheckResult.INCOMPLETE : CheckResult.SOLVED;
    }

    public int getFilledCount() {
        int result = 0;
        for (int[] row : entries) for (int value : row) if (value != 0) result++;
        return result;
    }

    public int[][] getPuzzleCopy() { return SudokuSolver.copy(puzzle); }
    public int[][] getSolutionCopy() { return SudokuSolver.copy(solution); }
    public int[][] getEntriesCopy() { return SudokuSolver.copy(entries); }
    public boolean[][] getHintedCopy() { return copy(hinted); }

    private static boolean isNineByNine(int[][] board) {
        if (board == null || board.length != 9) return false;
        for (int[] row : board) if (row == null || row.length != 9) return false;
        return true;
    }

    private static boolean isBooleanGrid(boolean[][] board) {
        for (boolean[] row : board) if (row == null || row.length != 9) return false;
        return true;
    }

    private static boolean[][] copy(boolean[][] board) {
        boolean[][] result = new boolean[9][9];
        for (int r = 0; r < 9; r++) System.arraycopy(board[r], 0, result[r], 0, 9);
        return result;
    }
}
