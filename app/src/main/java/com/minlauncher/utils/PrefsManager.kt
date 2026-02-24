package com.minlauncher.utils

import android.content.Context
import android.content.SharedPreferences

object PrefsManager {

    private const val PREFS_NAME = "minlauncher_settings"
    private const val KEY_FONT = "selected_font"
    private const val KEY_THEME = "selected_theme"
    private const val KEY_SHOW_SCREEN_TIME = "show_screen_time"

    private const val DEFAULT_FONT = "sans-serif-light"
    private const val DEFAULT_THEME = "midnight"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getSelectedFont(): String = prefs.getString(KEY_FONT, DEFAULT_FONT) ?: DEFAULT_FONT

    fun setSelectedFont(font: String) {
        prefs.edit().putString(KEY_FONT, font).apply()
    }

    fun getSelectedTheme(): String = prefs.getString(KEY_THEME, DEFAULT_THEME) ?: DEFAULT_THEME

    fun setSelectedTheme(theme: String) {
        prefs.edit().putString(KEY_THEME, theme).apply()
    }

    fun getShowScreenTime(): Boolean = prefs.getBoolean(KEY_SHOW_SCREEN_TIME, true)

    fun setShowScreenTime(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_SCREEN_TIME, show).apply()
    }

    fun resetToDefaults() {
        prefs.edit()
            .putString(KEY_FONT, DEFAULT_FONT)
            .putString(KEY_THEME, DEFAULT_THEME)
            .putBoolean(KEY_SHOW_SCREEN_TIME, true)
            .apply()
    }
}
