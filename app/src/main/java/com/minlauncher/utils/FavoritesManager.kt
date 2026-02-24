package com.minlauncher.utils

import android.content.Context
import android.content.SharedPreferences
import com.minlauncher.models.AppInfo

object FavoritesManager {

    private const val PREFS_NAME = "minlauncher_favorites"
    private const val KEY_FAVORITES = "favorites_list"
    private const val ENTRY_SEPARATOR = "||"
    private const val FIELD_SEPARATOR = "::"
    private const val MAX_FAVORITES = 20

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getFavorites(): MutableList<AppInfo> {
        val raw = prefs.getString(KEY_FAVORITES, "") ?: ""
        if (raw.isBlank()) return mutableListOf()

        return raw.split(ENTRY_SEPARATOR)
            .mapNotNull { entry ->
                val parts = entry.split(FIELD_SEPARATOR)
                if (parts.size == 3) {
                    AppInfo(parts[0], parts[1], parts[2])
                } else null
            }
            .toMutableList()
    }

    fun saveFavorites(favorites: List<AppInfo>) {
        val raw = favorites.joinToString(ENTRY_SEPARATOR) { app ->
            val safeLabel = app.label.replace(FIELD_SEPARATOR, "").replace(ENTRY_SEPARATOR, "")
            "${safeLabel}${FIELD_SEPARATOR}${app.packageName}${FIELD_SEPARATOR}${app.activityName}"
        }
        prefs.edit().putString(KEY_FAVORITES, raw).apply()
    }

    fun addFavorite(app: AppInfo): Boolean {
        val favorites = getFavorites()
        if (favorites.size >= MAX_FAVORITES) return false
        if (favorites.any { it.packageName == app.packageName }) return false
        favorites.add(app)
        saveFavorites(favorites)
        return true
    }

    fun removeFavorite(packageName: String) {
        val favorites = getFavorites()
        favorites.removeAll { it.packageName == packageName }
        saveFavorites(favorites)
    }

    fun isFavorite(packageName: String): Boolean =
        getFavorites().any { it.packageName == packageName }

    fun moveFavorite(fromIndex: Int, toIndex: Int) {
        val favorites = getFavorites()
        if (fromIndex in favorites.indices && toIndex in favorites.indices) {
            val item = favorites.removeAt(fromIndex)
            favorites.add(toIndex, item)
            saveFavorites(favorites)
        }
    }

    fun clearAll() {
        prefs.edit().putString(KEY_FAVORITES, "").apply()
    }

    fun getCount(): Int = getFavorites().size
}
