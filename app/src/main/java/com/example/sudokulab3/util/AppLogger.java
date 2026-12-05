package com.example.sudokulab3.util;

import android.util.Log;

import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

/** Single configured java.util.logging.Logger routed to Android Logcat. */
public final class AppLogger {
    private static final String TAG = "SudokuLab3";
    private static final Logger LOGGER = Logger.getLogger("com.example.sudokulab3");

    static {
        LOGGER.setUseParentHandlers(false);
        for (Handler handler : LOGGER.getHandlers()) LOGGER.removeHandler(handler);
        LOGGER.setLevel(Level.INFO);
        Handler logcatHandler = new Handler() {
            @Override public void publish(LogRecord record) {
                if (!isLoggable(record)) return;
                String message = record.getMessage() == null ? "" : record.getMessage();
                Throwable thrown = record.getThrown();
                if (thrown != null) message += "\n" + Log.getStackTraceString(thrown);
                if (record.getLevel().intValue() >= Level.SEVERE.intValue()) Log.e(TAG, message);
                else if (record.getLevel().intValue() >= Level.WARNING.intValue()) Log.w(TAG, message);
                else if (record.getLevel().intValue() >= Level.INFO.intValue()) Log.i(TAG, message);
                else Log.d(TAG, message);
            }
            @Override public void flush() { }
            @Override public void close() { }
        };
        logcatHandler.setLevel(Level.ALL);
        LOGGER.addHandler(logcatHandler);
    }

    private AppLogger() { }
    public static Logger get() { return LOGGER; }
}
