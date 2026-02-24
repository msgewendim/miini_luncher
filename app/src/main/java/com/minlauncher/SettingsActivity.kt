package com.minlauncher

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.minlauncher.adapters.FontPreviewAdapter
import com.minlauncher.databinding.ActivitySettingsBinding
import android.widget.Toast
import com.minlauncher.utils.FavoritesManager
import com.minlauncher.utils.HiddenAppsManager
import com.minlauncher.utils.PrefsManager
import com.minlauncher.utils.ThemeColors
import com.minlauncher.utils.ThemeManager

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var fontAdapter: FontPreviewAdapter
    private var themeChanged = false

    override fun onCreate(savedInstanceState: Bundle?) {
        PrefsManager.init(this)
        FavoritesManager.init(this)
        HiddenAppsManager.init(this)
        val (colors, typeface, fontScale) = ThemeManager.applyTheme(this)

        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.root.setBackgroundColor(colors.background)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Apply typeface to section headers and labels
        applyTypefaceToAllTextViews(binding.root, typeface, colors.text)

        // Font picker
        fontAdapter = FontPreviewAdapter { selectedFont ->
            PrefsManager.setSelectedFont(selectedFont)
            themeChanged = true
            setResult(RESULT_OK)
            recreate()
        }
        fontAdapter.setSelectedFont(PrefsManager.getSelectedFont())
        fontAdapter.setColors(colors.text, colors.accent)
        fontAdapter.setFontScale(fontScale)

        binding.fontRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@SettingsActivity)
            adapter = fontAdapter
        }

        // Theme picker
        setupThemePicker(colors)

        // Font size picker
        setupFontSizePicker(colors, fontScale)

        // Screen time switch
        binding.screenTimeSwitch.isChecked = PrefsManager.getShowScreenTime()
        binding.screenTimeSwitch.setOnCheckedChangeListener { _, isChecked ->
            PrefsManager.setShowScreenTime(isChecked)
        }

        // Favorites count
        updateFavoritesCount()

        // Hidden apps count
        updateHiddenAppsCount()

        // Manage hidden apps
        binding.manageHiddenButton.setOnClickListener {
            showManageHiddenAppsDialog()
        }

        // Unhide all
        binding.unhideAllButton.setOnClickListener {
            showConfirmDialog(
                getString(R.string.confirm_unhide_all),
                getString(R.string.confirm)
            ) {
                HiddenAppsManager.clearAll()
                updateHiddenAppsCount()
                themeChanged = true
                setResult(RESULT_OK)
            }
        }

        // Clear favorites
        binding.clearFavoritesButton.setOnClickListener {
            showConfirmDialog(
                getString(R.string.confirm_clear_favorites),
                getString(R.string.clear)
            ) {
                FavoritesManager.clearAll()
                updateFavoritesCount()
                themeChanged = true
                setResult(RESULT_OK)
            }
        }

        // Version
        binding.versionText.text = getString(R.string.version_label, "1.0")

        // Switch launcher
        binding.switchLauncherButton.setOnClickListener {
            val intent = Intent(android.provider.Settings.ACTION_HOME_SETTINGS)
            startActivity(intent)
        }

        // Reset to defaults
        binding.resetDefaultsButton.setOnClickListener {
            showConfirmDialog(
                getString(R.string.confirm_reset),
                getString(R.string.reset)
            ) {
                PrefsManager.resetToDefaults()
                FavoritesManager.clearAll()
                HiddenAppsManager.clearAll()
                themeChanged = true
                setResult(RESULT_OK)
                recreate()
            }
        }
    }

    override fun finish() {
        if (themeChanged) {
            setResult(RESULT_OK)
        }
        super.finish()
    }

    private fun setupThemePicker(currentColors: ThemeColors) {
        val container = binding.themeContainer
        container.removeAllViews()

        val currentTheme = PrefsManager.getSelectedTheme()

        for (themeName in ThemeManager.themeNames) {
            val themeColors = ThemeManager.getThemeColors(themeName)
            val displayName = themeName.replace("_", " ")
                .replaceFirstChar { it.uppercase() }

            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dpToPx(8), dpToPx(12), dpToPx(8), dpToPx(12))
                isClickable = true
                isFocusable = true
                background = getDrawable(androidx.appcompat.R.drawable.abc_item_background_holo_dark)
            }

            val dot = View(this).apply {
                layoutParams = LinearLayout.LayoutParams(dpToPx(24), dpToPx(24))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(themeColors.background)
                    setStroke(dpToPx(2), themeColors.accent)
                }
            }

            val label = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = dpToPx(16)
                }
                text = displayName
                textSize = 18f
                typeface = ThemeManager.getTypeface()
                setTextColor(if (themeName == currentTheme) currentColors.accent else currentColors.text)
            }

            row.addView(dot)
            row.addView(label)

            row.setOnClickListener {
                PrefsManager.setSelectedTheme(themeName)
                themeChanged = true
                setResult(RESULT_OK)
                recreate()
            }

            container.addView(row)
        }
    }

    private fun setupFontSizePicker(currentColors: ThemeColors, currentScale: Float) {
        val container = binding.fontSizeContainer
        container.removeAllViews()

        for ((scale, label) in ThemeManager.fontScaleOptions) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dpToPx(8), dpToPx(12), dpToPx(8), dpToPx(12))
                isClickable = true
                isFocusable = true
                background = getDrawable(androidx.appcompat.R.drawable.abc_item_background_holo_dark)
            }

            val labelView = TextView(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                text = label
                textSize = 18f
                typeface = ThemeManager.getTypeface()
                setTextColor(if (scale == currentScale) currentColors.accent else currentColors.text)
            }

            row.addView(labelView)

            row.setOnClickListener {
                PrefsManager.setFontScale(scale)
                themeChanged = true
                setResult(RESULT_OK)
                recreate()
            }

            container.addView(row)
        }
    }

    private fun updateFavoritesCount() {
        binding.favoritesCountText.text = getString(R.string.favorites_count, FavoritesManager.getCount())
    }

    private fun showConfirmDialog(message: String, positiveText: String, onConfirm: () -> Unit) {
        val colors = ThemeManager.getThemeColors()
        val dialog = AlertDialog.Builder(this, com.google.android.material.R.style.ThemeOverlay_MaterialComponents_Dialog)
            .setMessage(message)
            .setPositiveButton(positiveText) { _, _ -> onConfirm() }
            .setNegativeButton(getString(R.string.cancel), null)
            .create()
        dialog.show()
        dialog.window?.decorView?.setBackgroundColor(colors.background)
    }

    private fun applyTypefaceToAllTextViews(view: View, typeface: android.graphics.Typeface, textColor: Int) {
        if (view is TextView && view !is com.google.android.material.switchmaterial.SwitchMaterial) {
            view.typeface = typeface
            // Only set color for non-special views
            val tag = view.tag
            if (tag != "keep_color") {
                // Section headers keep muted color
                when (view.id) {
                    R.id.appearanceHeader, R.id.homeScreenHeader,
                    R.id.favoritesHeader, R.id.hiddenAppsHeader, R.id.aboutHeader -> {
                        view.setTextColor(textColor and 0x66FFFFFF.toInt())
                    }
                    R.id.clearFavoritesButton, R.id.unhideAllButton, R.id.resetDefaultsButton -> {
                        // Keep red color
                    }
                    else -> view.setTextColor(textColor)
                }
            }
        }
        if (view is android.view.ViewGroup) {
            for (i in 0 until view.childCount) {
                applyTypefaceToAllTextViews(view.getChildAt(i), typeface, textColor)
            }
        }
    }

    private fun updateHiddenAppsCount() {
        binding.hiddenAppsCountText.text = getString(R.string.hidden_apps_count, HiddenAppsManager.getCount())
    }

    private fun showManageHiddenAppsDialog() {
        val hidden = HiddenAppsManager.getHiddenPackages().toList().sorted()
        if (hidden.isEmpty()) {
            Toast.makeText(this, getString(R.string.no_hidden_apps), Toast.LENGTH_SHORT).show()
            return
        }

        val pm = packageManager
        val labels = hidden.map { pkg ->
            try {
                pm.getApplicationInfo(pkg, 0).let { pm.getApplicationLabel(it).toString() }
            } catch (_: Exception) { pkg }
        }.toTypedArray()

        val colors = ThemeManager.getThemeColors()
        val dialog = AlertDialog.Builder(this, com.google.android.material.R.style.ThemeOverlay_MaterialComponents_Dialog)
            .setTitle(getString(R.string.hidden_apps_title))
            .setItems(labels) { _, which ->
                HiddenAppsManager.unhideApp(hidden[which])
                updateHiddenAppsCount()
                Toast.makeText(this, getString(R.string.app_unhidden), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .create()
        dialog.show()
        dialog.window?.decorView?.setBackgroundColor(colors.background)
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()
}
