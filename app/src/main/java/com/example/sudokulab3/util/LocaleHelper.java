package com.example.sudokulab3.util;

import android.content.Context;
import android.content.res.Configuration;

import java.util.Locale;

public final class LocaleHelper {
    private static final String PREFS = "sudoku_settings";
    private static final String LANGUAGE = "language";

    private LocaleHelper() { }

    public static String getLanguage(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(LANGUAGE, "system");
    }

    public static void setLanguage(Context context, String language) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(LANGUAGE, language).apply();
    }

    /** Uses Android string resources (values, values-uk, values-sk, values-ru). */
    public static Context wrap(Context base) {
        String language = getLanguage(base);
        if ("system".equals(language)) return base;
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.setLocale(Locale.forLanguageTag(language));
        return base.createConfigurationContext(configuration);
    }
}
