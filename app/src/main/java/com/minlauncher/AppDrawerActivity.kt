package com.minlauncher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.minlauncher.adapters.AppListAdapter
import com.minlauncher.databinding.ActivityAppDrawerBinding
import com.minlauncher.models.AppInfo
import com.minlauncher.utils.AppLoader
import com.minlauncher.utils.FavoritesManager
import com.minlauncher.utils.HiddenAppsManager
import com.minlauncher.utils.PrefsManager
import com.minlauncher.utils.ThemeManager
import com.minlauncher.views.AlphabetScrollView

class AppDrawerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppDrawerBinding
    private lateinit var adapter: AppListAdapter

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            loadApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        PrefsManager.init(this)
        FavoritesManager.init(this)
        HiddenAppsManager.init(this)
        val (colors, typeface, fontScale) = ThemeManager.applyTheme(this)

        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityAppDrawerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.root.setBackgroundColor(colors.background)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Apply theme
        binding.searchEditText.apply {
            setTypeface(typeface)
            setTextColor(colors.text)
            setHintTextColor(colors.text and 0x66FFFFFF.toInt())
            textSize = 16f * fontScale
        }
        binding.settingsButton.setColorFilter(colors.text and 0x66FFFFFF.toInt())
        binding.alphabetScroller.setStyle(typeface, colors.text and 0x99FFFFFF.toInt(), fontScale)

        // Adapter
        adapter = AppListAdapter(
            onClick = { app -> launchApp(app) },
            onLongClick = { app -> showAppOptions(app) }
        )
        adapter.setStyle(typeface, colors.text)
        adapter.setFontScale(fontScale)

        binding.appListRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@AppDrawerActivity)
            adapter = this@AppDrawerActivity.adapter
        }

        // Search
        binding.searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Settings gear icon
        binding.settingsButton.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Alphabet scroller
        binding.alphabetScroller.setOnLetterSelectedListener { letter ->
            val position = adapter.getPositionForLetter(letter)
            (binding.appListRecyclerView.layoutManager as LinearLayoutManager)
                .scrollToPositionWithOffset(position, 0)
        }

        loadApps()
    }

    override fun onResume() {
        super.onResume()
        val packageFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, packageFilter)

        // Show keyboard
        binding.searchEditText.requestFocus()
        binding.searchEditText.postDelayed({
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.searchEditText, InputMethodManager.SHOW_IMPLICIT)
        }, 200)
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(packageReceiver)
        } catch (_: Exception) {}

        // Hide keyboard
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.searchEditText.windowToken, 0)
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.stay, R.anim.slide_down)
    }

    private fun loadApps() {
        AppLoader.loadApps(this) { apps ->
            adapter.setApps(apps)
        }
    }

    private fun launchApp(app: AppInfo) {
        try {
            val intent = Intent().apply {
                setClassName(app.packageName, app.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.app_launch_failed), Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAppOptions(app: AppInfo) {
        val isFav = FavoritesManager.isFavorite(app.packageName)
        val favOption = if (isFav) getString(R.string.remove_from_favorites) else getString(R.string.add_to_favorites)

        val colors = ThemeManager.getThemeColors()

        val dialog = AlertDialog.Builder(this, com.google.android.material.R.style.ThemeOverlay_MaterialComponents_Dialog)
            .setTitle(app.label)
            .setItems(arrayOf(favOption, getString(R.string.hide_app), getString(R.string.app_info))) { _, which ->
                when (which) {
                    0 -> {
                        if (isFav) {
                            FavoritesManager.removeFavorite(app.packageName)
                            Toast.makeText(this, getString(R.string.removed_from_favorites), Toast.LENGTH_SHORT).show()
                        } else {
                            if (FavoritesManager.addFavorite(app)) {
                                Toast.makeText(this, getString(R.string.added_to_favorites), Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(this, getString(R.string.favorites_full), Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    1 -> {
                        HiddenAppsManager.hideApp(app.packageName)
                        if (isFav) {
                            FavoritesManager.removeFavorite(app.packageName)
                        }
                        Toast.makeText(this, getString(R.string.app_hidden), Toast.LENGTH_SHORT).show()
                        loadApps()
                    }
                    2 -> {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.parse("package:${app.packageName}")
                        }
                        startActivity(intent)
                    }
                }
            }
            .create()

        dialog.show()
        dialog.window?.decorView?.setBackgroundColor(colors.background)
    }
}
