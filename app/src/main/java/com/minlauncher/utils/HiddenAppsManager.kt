package com.minlauncher.utils

import android.content.Context
import android.content.SharedPreferences

object HiddenAppsManager {

    private const val PREFS_NAME = "minlauncher_hidden"
    private const val KEY_HIDDEN = "hidden_packages"
    private const val SEPARATOR = "||"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getHiddenPackages(): Set<String> {
        val raw = prefs.getString(KEY_HIDDEN, "") ?: ""
        if (raw.isBlank()) return emptySet()
        return raw.split(SEPARATOR).toSet()
    }

    fun hideApp(packageName: String) {
        val hidden = getHiddenPackages().toMutableSet()
        hidden.add(packageName)
        save(hidden)
    }

    fun unhideApp(packageName: String) {
        val hidden = getHiddenPackages().toMutableSet()
        hidden.remove(packageName)
        save(hidden)
    }

    fun isHidden(packageName: String): Boolean = getHiddenPackages().contains(packageName)

    fun clearAll() {
        prefs.edit().putString(KEY_HIDDEN, "").apply()
    }

    fun getCount(): Int = getHiddenPackages().size

    private fun save(packages: Set<String>) {
        prefs.edit().putString(KEY_HIDDEN, packages.joinToString(SEPARATOR)).apply()
    }
}
