package com.example.sudokulab3.model;

import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;

public class SudokuSolverTest {
    @Test public void completedBoardIsValidAndUnique() {
        int[][] solution = new int[9][9];
        assertTrue(SudokuSolver.fillRandom(solution, new Random(17)));
        assertTrue(SudokuSolver.isValidBoard(solution));
        assertEquals(1, SudokuSolver.countSolutions(solution));
    }

    @Test public void invalidBoardHasNoSolutions() {
        int[][] board = new int[9][9];
        board[0][0] = 1;
        board[0][1] = 1;
        assertFalse(SudokuSolver.isValidBoard(board));
        assertEquals(0, SudokuSolver.countSolutions(board));
    }

    @Test public void generatedPuzzleHasOneSolutionAndCorrectNumberOfBlanks() {
        for (Difficulty difficulty : Difficulty.values()) {
            SudokuGame game = SudokuGenerator.generate(difficulty, new Random(120 + difficulty.ordinal()));
            int[][] puzzle = game.getPuzzleCopy();
            int blanks = 0;
            for (int[] row : puzzle) for (int value : row) if (value == 0) blanks++;
            assertEquals(difficulty.getRemovedCells(), blanks);
            assertEquals(1, SudokuSolver.countSolutions(puzzle));
            assertTrue(SudokuSolver.isValidBoard(game.getSolutionCopy()));
        }
    }
}
