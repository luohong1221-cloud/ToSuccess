package com.example.todo.data.preferences

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate

object SettingsPrefs {
    private const val PREFS_NAME = "settings"
    private const val KEY_THEME = "theme"
    private const val KEY_LIST_DENSITY = "list_density"

    const val THEME_LIGHT = "light"
    const val THEME_DARK = "dark"
    const val THEME_SYSTEM = "system"

    const val DENSITY_COMFORTABLE = "comfortable"
    const val DENSITY_COMPACT = "compact"

    fun getNightMode(context: Context): Int {
        return when (getTheme(context)) {
            THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
    }

    fun getTheme(context: Context): String {
        return prefs(context).getString(KEY_THEME, THEME_SYSTEM) ?: THEME_SYSTEM
    }

    fun setTheme(context: Context, theme: String) {
        prefs(context).edit().putString(KEY_THEME, theme).apply()
    }

    fun getListDensity(context: Context): String {
        return prefs(context).getString(KEY_LIST_DENSITY, DENSITY_COMFORTABLE) ?: DENSITY_COMFORTABLE
    }

    fun setListDensity(context: Context, density: String) {
        prefs(context).edit().putString(KEY_LIST_DENSITY, density).apply()
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
