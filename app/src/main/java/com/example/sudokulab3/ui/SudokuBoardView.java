package com.example.sudokulab3.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.example.sudokulab3.model.SudokuGame;

/** Custom Android view for the Sudoku board; drawing is separate from game logic. */
public final class SudokuBoardView extends View {
    public interface OnCellSelectedListener { void onCellSelected(int row, int col); }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private SudokuGame game;
    private OnCellSelectedListener listener;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private boolean showErrors = false;

    private static final int COLOR_TEXT = Color.rgb(29, 37, 65);
    private static final int COLOR_ENTRY = Color.rgb(67, 63, 174);
    private static final int COLOR_HINT = Color.rgb(92, 68, 178);
    private static final int COLOR_MISTAKE = Color.rgb(205, 53, 65);
    private static final int COLOR_SELECTED = Color.rgb(211, 208, 255);
    private static final int COLOR_PEER = Color.rgb(242, 241, 255);
    private static final int COLOR_SAME = Color.rgb(229, 225, 255);
    private static final int COLOR_ERROR_BG = Color.rgb(255, 231, 234);
    private static final int COLOR_LINE = Color.rgb(220, 224, 234);
    private static final int COLOR_MAIN_LINE = Color.rgb(100, 99, 151);

    public SudokuBoardView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setFocusable(true);
        setClickable(true);
    }

    public void setGame(SudokuGame game) {
        this.game = game;
        selectedRow = -1;
        selectedCol = -1;
        showErrors = false;
        invalidate();
    }

    public void setOnCellSelectedListener(OnCellSelectedListener listener) {
        this.listener = listener;
    }

    public int getSelectedRow() { return selectedRow; }
    public int getSelectedCol() { return selectedCol; }
    public void setShowErrors(boolean value) { showErrors = value; invalidate(); }

    @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        if (width <= 0) width = (int)(320 * getResources().getDisplayMetrics().density);
        setMeasuredDimension(width, width);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight());
        float cellSize = size / 9f;
        float radius = 12f * getResources().getDisplayMetrics().density;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.WHITE);
        canvas.drawRoundRect(0, 0, size, size, radius, radius, paint);
        canvas.save();
        android.graphics.Path clip = new android.graphics.Path();
        clip.addRoundRect(0, 0, size, size, radius, radius, android.graphics.Path.Direction.CW);
        canvas.clipPath(clip);

        if (game != null) {
            int selectedValue = selectedRow >= 0 ? game.getValue(selectedRow, selectedCol) : 0;
            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    int value = game.getValue(r, c);
                    int background = Color.WHITE;
                    if (selectedRow == r || selectedCol == c
                            || (selectedRow >= 0 && r / 3 == selectedRow / 3 && c / 3 == selectedCol / 3)) {
                        background = COLOR_PEER;
                    }
                    if (selectedValue != 0 && selectedValue == value) background = COLOR_SAME;
                    if (showErrors && game.isWrong(r, c)) background = COLOR_ERROR_BG;
                    if (selectedRow == r && selectedCol == c) background = COLOR_SELECTED;
                    paint.setStyle(Paint.Style.FILL);
                    paint.setColor(background);
                    rect.set(c * cellSize, r * cellSize, (c + 1) * cellSize, (r + 1) * cellSize);
                    canvas.drawRect(rect, paint);

                    if (value != 0) {
                        paint.setColor(showErrors && game.isWrong(r, c) ? COLOR_MISTAKE
                                : game.isGiven(r, c) ? COLOR_TEXT : game.isHinted(r, c) ? COLOR_HINT : COLOR_ENTRY);
                        paint.setTextAlign(Paint.Align.CENTER);
                        paint.setTypeface(game.isGiven(r, c)
                                ? android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
                                : android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
                        paint.setTextSize(cellSize * 0.55f);
                        Paint.FontMetrics metrics = paint.getFontMetrics();
                        float y = (r + 0.5f) * cellSize - (metrics.ascent + metrics.descent) / 2f;
                        canvas.drawText(String.valueOf(value), (c + 0.5f) * cellSize, y, paint);
                    }
                }
            }
        }

        paint.setStyle(Paint.Style.STROKE);
        for (int i = 1; i < 9; i++) {
            paint.setColor(i % 3 == 0 ? COLOR_MAIN_LINE : COLOR_LINE);
            paint.setStrokeWidth((i % 3 == 0 ? 2.6f : 0.8f) * getResources().getDisplayMetrics().density);
            float pos = i * cellSize;
            canvas.drawLine(pos, 0, pos, size, paint);
            canvas.drawLine(0, pos, size, pos, paint);
        }
        canvas.restore();
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.3f * getResources().getDisplayMetrics().density);
        paint.setColor(COLOR_MAIN_LINE);
        canvas.drawRoundRect(0.7f, 0.7f, size - 0.7f, size - 0.7f, radius, radius, paint);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_UP && game != null) {
            float size = Math.min(getWidth(), getHeight());
            float x = event.getX(), y = event.getY();
            if (x >= 0 && y >= 0 && x < size && y < size) {
                selectedRow = Math.min(8, (int)(y * 9 / size));
                selectedCol = Math.min(8, (int)(x * 9 / size));
                invalidate();
                if (listener != null) listener.onCellSelected(selectedRow, selectedCol);
                performClick();
            }
            return true;
        }
        return super.onTouchEvent(event) || event.getAction() == MotionEvent.ACTION_DOWN;
    }

    @Override public boolean performClick() {
        super.performClick();
        return true;
    }
}
