package com.example.sudokulab3.model;

import java.util.Random;

/** Pure Java Sudoku backtracking solver with the minimum-remaining-values heuristic. */
public final class SudokuSolver {
    private static final int ALL_DIGITS = 0x3FE; // bits 1..9

    private SudokuSolver() { }

    public static boolean isValidBoard(int[][] board) {
        if (board == null || board.length != 9) return false;
        for (int[] row : board) {
            if (row == null || row.length != 9) return false;
        }
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                int value = board[row][col];
                if (value < 0 || value > 9) return false;
                if (value != 0 && !canPlace(board, row, col, value)) return false;
            }
        }
        return true;
    }

    /** Validates a value against its peers, ignoring the cell itself. */
    public static boolean canPlace(int[][] board, int row, int col, int value) {
        if (board == null || board.length != 9 || row < 0 || row > 8 || col < 0 || col > 8 || value < 1 || value > 9) {
            return false;
        }
        for (int i = 0; i < 9; i++) {
            if (i != col && board[row][i] == value) return false;
            if (i != row && board[i][col] == value) return false;
        }
        int startRow = row / 3 * 3;
        int startCol = col / 3 * 3;
        for (int r = startRow; r < startRow + 3; r++) {
            for (int c = startCol; c < startCol + 3; c++) {
                if ((r != row || c != col) && board[r][c] == value) return false;
            }
        }
        return true;
    }

    /** Returns 0, 1 or 2; 2 means at least two solutions. The input is not changed. */
    public static int countSolutions(int[][] board) {
        if (!isValidBoard(board)) return 0;
        return countRecursive(copy(board), 2);
    }

    private static int countRecursive(int[][] board, int limit) {
        int[] cell = bestEmptyCell(board);
        if (cell == null) return 1;
        int row = cell[0], col = cell[1], candidates = cell[2];
        if (candidates == 0) return 0;
        int count = 0;
        while (candidates != 0) {
            int bit = candidates & -candidates;
            candidates ^= bit;
            board[row][col] = Integer.numberOfTrailingZeros(bit);
            count += countRecursive(board, limit - count);
            if (count >= limit) {
                board[row][col] = 0;
                return count;
            }
        }
        board[row][col] = 0;
        return count;
    }

    /** Generates one complete randomized solution in place. */
    public static boolean fillRandom(int[][] board, Random random) {
        int[] cell = bestEmptyCell(board);
        if (cell == null) return true;
        int row = cell[0], col = cell[1], mask = cell[2];
        if (mask == 0) return false;
        int[] choices = new int[9];
        int length = 0;
        while (mask != 0) {
            int bit = mask & -mask;
            mask ^= bit;
            choices[length++] = Integer.numberOfTrailingZeros(bit);
        }
        for (int i = length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int temp = choices[i]; choices[i] = choices[j]; choices[j] = temp;
        }
        for (int i = 0; i < length; i++) {
            board[row][col] = choices[i];
            if (fillRandom(board, random)) return true;
        }
        board[row][col] = 0;
        return false;
    }

    private static int[] bestEmptyCell(int[][] board) {
        int bestCount = 10;
        int[] best = null;
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (board[row][col] != 0) continue;
                int mask = candidateMask(board, row, col);
                int count = Integer.bitCount(mask);
                if (count < bestCount) {
                    best = new int[]{row, col, mask};
                    bestCount = count;
                    if (count <= 1) return best;
                }
            }
        }
        return best;
    }

    private static int candidateMask(int[][] board, int row, int col) {
        int mask = ALL_DIGITS;
        for (int i = 0; i < 9; i++) {
            mask &= ~(1 << board[row][i]);
            mask &= ~(1 << board[i][col]);
        }
        int baseR = row / 3 * 3;
        int baseC = col / 3 * 3;
        for (int r = baseR; r < baseR + 3; r++) {
            for (int c = baseC; c < baseC + 3; c++) {
                mask &= ~(1 << board[r][c]);
            }
        }
        return mask;
    }

    public static int[][] copy(int[][] source) {
        int[][] copy = new int[9][9];
        for (int i = 0; i < 9; i++) {
            System.arraycopy(source[i], 0, copy[i], 0, 9);
        }
        return copy;
    }
}
