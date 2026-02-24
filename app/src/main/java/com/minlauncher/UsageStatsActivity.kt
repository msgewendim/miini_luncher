package com.minlauncher

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.minlauncher.adapters.UsageStatsAdapter
import com.minlauncher.databinding.ActivityUsageStatsBinding
import com.minlauncher.utils.FavoritesManager
import com.minlauncher.utils.HiddenAppsManager
import com.minlauncher.utils.PrefsManager
import com.minlauncher.utils.ThemeManager
import com.minlauncher.utils.UsageStatsHelper

class UsageStatsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUsageStatsBinding
    private lateinit var adapter: UsageStatsAdapter
    private var showingToday = true

    override fun onCreate(savedInstanceState: Bundle?) {
        PrefsManager.init(this)
        FavoritesManager.init(this)
        HiddenAppsManager.init(this)
        val (colors, typeface, fontScale) = ThemeManager.applyTheme(this)

        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityUsageStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.root.setBackgroundColor(colors.background)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                systemBars.left + 24,
                systemBars.top + 24,
                systemBars.right + 24,
                systemBars.bottom + 24
            )
            insets
        }

        // Apply theme
        binding.totalTimeText.apply {
            setTypeface(typeface)
            setTextColor(colors.text)
            textSize = 36f * fontScale
        }
        binding.periodToggle.apply {
            setTypeface(typeface)
            setTextColor(colors.text and 0x99FFFFFF.toInt())
            textSize = 16f * fontScale
        }

        // Adapter
        adapter = UsageStatsAdapter()
        adapter.setStyle(typeface, colors.text, colors.accent)
        adapter.setFontScale(fontScale)

        binding.usageRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@UsageStatsActivity)
            adapter = this@UsageStatsActivity.adapter
        }

        // Period toggle
        binding.periodToggle.setOnClickListener {
            showingToday = !showingToday
            binding.periodToggle.text = if (showingToday) {
                getString(R.string.today_label)
            } else {
                getString(R.string.this_week_label)
            }
            loadUsageData()
        }

        // Permission grant button
        binding.grantPermissionButton.setOnClickListener {
            UsageStatsHelper.requestPermission(this)
        }
    }

    override fun onResume() {
        super.onResume()
        if (UsageStatsHelper.hasPermission(this)) {
            binding.permissionGroup.visibility = View.GONE
            binding.totalTimeText.visibility = View.VISIBLE
            binding.periodToggle.visibility = View.VISIBLE
            binding.usageRecyclerView.visibility = View.VISIBLE
            loadUsageData()
        } else {
            binding.permissionGroup.visibility = View.VISIBLE
            binding.totalTimeText.visibility = View.GONE
            binding.periodToggle.visibility = View.GONE
            binding.usageRecyclerView.visibility = View.GONE
        }
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.stay, R.anim.slide_down)
    }

    private fun loadUsageData() {
        Thread {
            val data = if (showingToday) {
                UsageStatsHelper.getTodayUsage(this)
            } else {
                UsageStatsHelper.getWeekUsage(this)
            }
            val totalMinutes = data.sumOf { it.totalTimeMinutes }
            val formatted = UsageStatsHelper.formatTime(totalMinutes)

            runOnUiThread {
                binding.totalTimeText.text = formatted
                adapter.setData(data)
            }
        }.start()
    }
}
