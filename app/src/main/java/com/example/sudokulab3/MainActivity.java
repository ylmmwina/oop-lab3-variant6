package com.example.sudokulab3;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.sudokulab3.model.Difficulty;
import com.example.sudokulab3.model.SudokuGame;
import com.example.sudokulab3.model.SudokuGenerator;
import com.example.sudokulab3.ui.SudokuBoardView;
import com.example.sudokulab3.util.AppLogger;
import com.example.sudokulab3.util.GameStorage;
import com.example.sudokulab3.util.LocaleHelper;

import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;

public final class MainActivity extends Activity {
    private static final String[] LANGUAGE_CODES = {"system", "uk", "en", "sk", "ru"};
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Random random = new Random();
    private SudokuGame game;
    private Difficulty currentDifficulty = Difficulty.MEDIUM;
    private SudokuBoardView board;
    private TextView statusText;
    private TextView progressText;
    private Spinner difficultySpinner;
    private Spinner languageSpinner;
    private Button checkButton, hintButton, eraseButton, newGameButton;
    private boolean loading;
    private boolean solved;
    private boolean languageSpinnerReady;

    @Override protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        board = findViewById(R.id.sudokuBoard);
        statusText = findViewById(R.id.statusText);
        progressText = findViewById(R.id.progressText);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        languageSpinner = findViewById(R.id.languageSpinner);
        checkButton = findViewById(R.id.checkButton);
        hintButton = findViewById(R.id.hintButton);
        eraseButton = findViewById(R.id.eraseButton);
        newGameButton = findViewById(R.id.newGameButton);

        buildNumberPad();
        board.setOnCellSelectedListener((row, col) -> {
            if (!loading && game != null && !solved) {
                if (game.isLocked(row, col)) setStatus(R.string.status_locked);
                else setStatus(R.string.status_welcome);
            }
        });
        checkButton.setOnClickListener(v -> checkSolution());
        hintButton.setOnClickListener(v -> showHint());
        eraseButton.setOnClickListener(v -> enterDigit(0));
        newGameButton.setOnClickListener(v -> confirmNewGame());

        GameStorage.SavedGame saved = GameStorage.load(this);
        if (saved != null) {
            game = saved.game;
            currentDifficulty = saved.difficulty;
            solved = game.check() == SudokuGame.CheckResult.SOLVED;
            board.setGame(game);
            AppLogger.get().info("Restored saved Sudoku game: " + currentDifficulty);
        }
        difficultySpinner.setSelection(currentDifficulty.ordinal());
        configureLanguageSpinner();
        refreshBoard();
        if (game == null) createGame(currentDifficulty);
        else setStatus(solved ? R.string.status_finished : R.string.status_welcome);
    }

    private void configureLanguageSpinner() {
        String code = LocaleHelper.getLanguage(this);
        int position = 0;
        for (int i = 0; i < LANGUAGE_CODES.length; i++) {
            if (LANGUAGE_CODES[i].equals(code)) position = i;
        }
        languageSpinner.setSelection(position);
        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int index, long id) {
                if (!languageSpinnerReady) { languageSpinnerReady = true; return; }
                String selectedLanguage = LANGUAGE_CODES[index];
                if (!selectedLanguage.equals(LocaleHelper.getLanguage(MainActivity.this))) {
                    AppLogger.get().info("Language changed to " + selectedLanguage);
                    LocaleHelper.setLanguage(MainActivity.this, selectedLanguage);
                    recreate();
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    private void buildNumberPad() {
        LinearLayout pad = findViewById(R.id.numberPad);
        for (int row = 0; row < 3; row++) {
            LinearLayout buttons = new LinearLayout(this);
            buttons.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(55));
            rowParams.bottomMargin = dp(5);
            pad.addView(buttons, rowParams);
            for (int col = 0; col < 3; col++) {
                final int digit = row * 3 + col + 1;
                Button button = new Button(this);
                button.setText(String.valueOf(digit));
                button.setTextSize(20);
                button.setAllCaps(false);
                button.setTextColor(getColor(R.color.primary_dark));
                button.setBackgroundResource(R.drawable.digit_button);
                button.setGravity(Gravity.CENTER);
                button.setPadding(0, 0, 0, 0);
                button.setMinWidth(0);
                button.setMinHeight(0);
                button.setOnClickListener(v -> enterDigit(digit));
                LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(0, dp(51), 1f);
                if (col != 0) buttonParams.leftMargin = dp(6);
                buttons.addView(button, buttonParams);
            }
        }
    }

    private void enterDigit(int digit) {
        if (loading || game == null) return;
        if (solved) { setStatus(R.string.status_finished); return; }
        int row = board.getSelectedRow(), col = board.getSelectedCol();
        if (row < 0 || col < 0) { setStatus(R.string.status_select_cell); return; }
        if (!game.setCell(row, col, digit)) { setStatus(R.string.status_locked); return; }
        board.setShowErrors(false);
        saveGame();
        refreshBoard();
        setStatus(digit == 0 ? R.string.status_erased : R.string.status_entry);
        AppLogger.get().fine("Cell edited: row=" + row + ", col=" + col);
        if (game.check() == SudokuGame.CheckResult.SOLVED) finishGame();
    }

    private void checkSolution() {
        if (loading || game == null) return;
        SudokuGame.CheckResult result = game.check();
        AppLogger.get().info("Solution check: " + result);
        if (result == SudokuGame.CheckResult.SOLVED) {
            finishGame();
        } else {
            board.setShowErrors(result == SudokuGame.CheckResult.INCORRECT);
            setStatus(result == SudokuGame.CheckResult.INCOMPLETE
                    ? R.string.status_incomplete : R.string.status_incorrect);
        }
    }

    private void showHint() {
        if (loading || game == null) return;
        if (solved) { setStatus(R.string.status_finished); return; }
        if (game.revealHint(random)) {
            board.setShowErrors(false);
            saveGame();
            refreshBoard();
            setStatus(R.string.status_hint);
            AppLogger.get().info("Hint revealed");
            if (game.check() == SudokuGame.CheckResult.SOLVED) finishGame();
        } else {
            setStatus(R.string.status_no_hint);
        }
    }

    private void finishGame() {
        solved = true;
        board.setShowErrors(false);
        setStatus(R.string.status_solved);
        saveGame();
        refreshBoard();
        AppLogger.get().info("Sudoku solved successfully");
    }

    private void confirmNewGame() {
        if (loading) return;
        Difficulty choice = Difficulty.values()[difficultySpinner.getSelectedItemPosition()];
        new AlertDialog.Builder(this)
                .setTitle(R.string.new_game_title)
                .setMessage(R.string.new_game_message)
                .setPositiveButton(R.string.confirm, (dialog, which) -> createGame(choice))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void createGame(Difficulty difficulty) {
        loading = true;
        setStatus(R.string.status_generating);
        updateButtons();
        AppLogger.get().info("Generating new Sudoku puzzle: " + difficulty);
        worker.execute(() -> {
            try {
                SudokuGame newGame = SudokuGenerator.generate(difficulty);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    game = newGame;
                    currentDifficulty = difficulty;
                    solved = false;
                    loading = false;
                    board.setGame(game);
                    saveGame();
                    refreshBoard();
                    setStatus(R.string.status_welcome);
                    AppLogger.get().info("Puzzle created: " + difficulty
                            + ", clues=" + (81 - difficulty.getRemovedCells()));
                });
            } catch (RuntimeException exception) {
                AppLogger.get().log(Level.SEVERE, "Sudoku generation failed", exception);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    loading = false;
                    updateButtons();
                    setStatus(R.string.status_generation_error);
                });
            }
        });
    }

    private void refreshBoard() {
        board.invalidate();
        progressText.setText(getString(R.string.progress, game == null ? 0 : game.getFilledCount()));
        updateButtons();
    }

    private void updateButtons() {
        boolean enabled = !loading && game != null;
        checkButton.setEnabled(enabled);
        hintButton.setEnabled(enabled && !solved);
        eraseButton.setEnabled(enabled && !solved);
        newGameButton.setEnabled(!loading);
        findViewById(R.id.numberPad).setAlpha(enabled && !solved ? 1f : 0.5f);
    }

    private void setStatus(int stringId) { statusText.setText(stringId); }
    private void saveGame() {
        if (game != null) GameStorage.save(this, game, currentDifficulty);
    }
    private int dp(int dip) {
        return Math.round(dip * getResources().getDisplayMetrics().density);
    }

    @Override protected void onPause() {
        super.onPause();
        saveGame();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        worker.shutdownNow();
    }
}
