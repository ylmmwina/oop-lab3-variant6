package com.example.sudokulab3.model;

import org.junit.Before;
import org.junit.Test;
import java.util.Random;
import static org.junit.Assert.*;

public class SudokuGameTest {
    private SudokuGame game;
    private int row, col;

    @Before public void setUp() {
        game = SudokuGenerator.generate(Difficulty.EASY, new Random(99));
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (!game.isGiven(r, c)) { row = r; col = c; return; }
            }
        }
        fail("Puzzle did not contain an editable cell");
    }

    @Test public void initialPuzzleIsIncomplete() {
        assertEquals(SudokuGame.CheckResult.INCOMPLETE, game.check());
    }

    @Test public void userCanAddAndEraseNumber() {
        assertTrue(game.setCell(row, col, game.getSolutionValue(row, col)));
        assertEquals(SudokuGame.CheckResult.INCOMPLETE, game.check());
        assertTrue(game.setCell(row, col, 0));
        assertEquals(0, game.getValue(row, col));
    }

    @Test public void wrongAnswerIsDetected() {
        int wrong = game.getSolutionValue(row, col) % 9 + 1;
        assertTrue(game.setCell(row, col, wrong));
        assertTrue(game.isWrong(row, col));
        assertEquals(SudokuGame.CheckResult.INCORRECT, game.check());
    }

    @Test public void cannotEditGivenCell() {
        int[][] original = game.getPuzzleCopy();
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (original[r][c] != 0) {
                    assertFalse(game.setCell(r, c, 0));
                    assertEquals(original[r][c], game.getValue(r, c));
                    return;
                }
            }
        }
        fail("Puzzle did not contain given cells");
    }

    @Test public void hintRevealsAndLocksOneCell() {
        int originalCount = game.getFilledCount();
        assertTrue(game.revealHint(new Random(3)));
        assertEquals(originalCount + 1, game.getFilledCount());
        int hints = 0;
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (game.isHinted(r, c)) {
                    hints++;
                    assertTrue(game.isLocked(r, c));
                    assertFalse(game.setCell(r, c, 0));
                }
            }
        }
        assertEquals(1, hints);
    }

    @Test public void correctCompletedBoardPassesCheck() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (!game.isGiven(r, c)) assertTrue(game.setCell(r, c, game.getSolutionValue(r, c)));
            }
        }
        assertEquals(SudokuGame.CheckResult.SOLVED, game.check());
    }
}
