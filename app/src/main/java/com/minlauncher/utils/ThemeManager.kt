package com.minlauncher.utils

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable

data class ThemeColors(
    val background: Int,
    val accent: Int,
    val text: Int
)

data class ThemeConfig(
    val colors: ThemeColors,
    val typeface: Typeface,
    val fontScale: Float
)

object ThemeManager {

    private val themes = mapOf(
        "midnight" to ThemeColors(
            Color.parseColor("#000000"),
            Color.parseColor("#FFFFFF"),
            Color.parseColor("#FFFFFF")
        ),
        "charcoal" to ThemeColors(
            Color.parseColor("#1A1A1A"),
            Color.parseColor("#CCCCCC"),
            Color.parseColor("#EEEEEE")
        ),
        "deep_blue" to ThemeColors(
            Color.parseColor("#0D1B2A"),
            Color.parseColor("#5B9BD5"),
            Color.parseColor("#E0E8F0")
        ),
        "dark_purple" to ThemeColors(
            Color.parseColor("#1A0A2E"),
            Color.parseColor("#9B72CF"),
            Color.parseColor("#E8DFF0")
        ),
        "forest" to ThemeColors(
            Color.parseColor("#0A1F0A"),
            Color.parseColor("#6BAF6B"),
            Color.parseColor("#D0E8D0")
        )
    )

    private val fonts = mapOf(
        "sans-serif-light" to "Sans Serif Light",
        "sans-serif" to "Sans Serif",
        "sans-serif-medium" to "Sans Serif Medium",
        "serif" to "Serif",
        "monospace" to "Monospace"
    )

    val themeNames: List<String> get() = themes.keys.toList()
    val fontFamilies: List<String> get() = fonts.keys.toList()

    val fontScaleOptions = listOf(
        0.8f to "Small",
        1.0f to "Normal",
        1.2f to "Large",
        1.5f to "Extra Large"
    )

    fun getFontDisplayName(fontFamily: String): String = fonts[fontFamily] ?: fontFamily

    fun getThemeColors(themeName: String = PrefsManager.getSelectedTheme()): ThemeColors =
        themes[themeName] ?: themes["midnight"]!!

    fun getTypeface(fontFamily: String = PrefsManager.getSelectedFont()): Typeface =
        Typeface.create(fontFamily, Typeface.NORMAL)

    fun applyTheme(activity: Activity): ThemeConfig {
        val colors = getThemeColors()
        val typeface = getTypeface()
        val fontScale = PrefsManager.getFontScale()

        activity.window.decorView.setBackgroundColor(colors.background)
        activity.window.statusBarColor = colors.background
        activity.window.navigationBarColor = colors.background

        return ThemeConfig(colors, typeface, fontScale)
    }

    fun createColorDot(color: Int, sizePx: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            setSize(sizePx, sizePx)
        }
    }
}
