package com.minlauncher

import android.app.SearchManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.provider.AlarmClock
import android.provider.MediaStore
import android.annotation.SuppressLint
import android.view.GestureDetector
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GestureDetectorCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.minlauncher.adapters.AppListAdapter
import com.minlauncher.databinding.ActivityHomeBinding
import com.minlauncher.utils.FavoritesManager
import com.minlauncher.utils.HiddenAppsManager
import com.minlauncher.utils.PrefsManager
import com.minlauncher.utils.ThemeManager
import com.minlauncher.utils.UsageStatsHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private lateinit var gestureDetector: GestureDetectorCompat
    private lateinit var favoritesAdapter: AppListAdapter

    private val timeTickReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            updateClockAndDate()
        }
    }

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val packageName = intent?.data?.schemeSpecificPart ?: return
            if (intent.action == Intent.ACTION_PACKAGE_REMOVED) {
                FavoritesManager.removeFavorite(packageName)
                HiddenAppsManager.unhideApp(packageName)
            }
            refreshFavorites()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        PrefsManager.init(this)
        FavoritesManager.init(this)
        HiddenAppsManager.init(this)
        val (colors, typeface, fontScale) = ThemeManager.applyTheme(this)

        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.rootLayout.setBackgroundColor(colors.background)

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootLayout) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Apply theme to views
        binding.clockText.apply {
            setTypeface(typeface)
            setTextColor(colors.text)
            textSize = 72f * fontScale.coerceAtMost(1.2f)
        }
        binding.dateText.apply {
            setTypeface(typeface)
            setTextColor(colors.text and 0x99FFFFFF.toInt())
            textSize = 18f * fontScale
        }
        binding.screenTimeLabel.apply {
            setTypeface(typeface)
            setTextColor(colors.text and 0x66FFFFFF.toInt())
            textSize = 14f * fontScale
        }

        // Favorites RecyclerView
        favoritesAdapter = AppListAdapter(
            onClick = { app -> launchApp(app.packageName, app.activityName) },
            onLongClick = { app ->
                FavoritesManager.removeFavorite(app.packageName)
                refreshFavorites()
                Toast.makeText(this, getString(R.string.removed_from_favorites), Toast.LENGTH_SHORT).show()
            }
        )
        favoritesAdapter.setStyle(typeface, colors.text)
        favoritesAdapter.setFontScale(fontScale)

        binding.favoritesRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter = favoritesAdapter
        }

        // Drag to reorder
        val touchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.adapterPosition
                val to = target.adapterPosition
                favoritesAdapter.moveItem(from, to)
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                // Persist new order
                val favorites = FavoritesManager.getFavorites()
                val reordered = (0 until favoritesAdapter.itemCount).map { favoritesAdapter.getItem(it) }
                FavoritesManager.saveFavorites(reordered)
            }
        })
        touchHelper.attachToRecyclerView(binding.favoritesRecyclerView)

        // Screen time tap
        binding.screenTimeLabel.setOnClickListener {
            if (UsageStatsHelper.hasPermission(this)) {
                startActivity(Intent(this, UsageStatsActivity::class.java))
                overridePendingTransition(R.anim.slide_up, R.anim.stay)
            } else {
                UsageStatsHelper.requestPermission(this)
            }
        }

        // Tap clock opens system Clock app
        binding.clockText.setOnClickListener {
            try {
                startActivity(Intent(AlarmClock.ACTION_SHOW_ALARMS))
            } catch (e: Exception) {
                Toast.makeText(this, getString(R.string.app_launch_failed), Toast.LENGTH_SHORT).show()
            }
        }

        // Long-press clock opens settings
        binding.clockText.setOnLongClickListener {
            startActivityForResult(Intent(this, SettingsActivity::class.java), REQUEST_SETTINGS)
            true
        }

        // Phone shortcut (icon)
        binding.phoneShortcut.apply {
            setColorFilter(colors.text and 0x99FFFFFF.toInt())
            setOnClickListener { openPhone() }
        }

        // Camera shortcut (icon)
        binding.cameraShortcut.apply {
            setColorFilter(colors.text and 0x99FFFFFF.toInt())
            setOnClickListener { openCamera() }
        }

        // Gesture detection
        gestureDetector = GestureDetectorCompat(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onFling(
                e1: MotionEvent?,
                e2: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                if (e1 == null) return false
                val dy = e2.y - e1.y  // positive = finger moved down
                val dx = e2.x - e1.x  // positive = finger moved right

                if (abs(dy) > abs(dx) && abs(dy) > SWIPE_THRESHOLD && abs(velocityY) > SWIPE_VELOCITY_THRESHOLD) {
                    if (dy > 0) {
                        // Swipe down — expand notification shade
                        expandNotifications()
                        return true
                    } else {
                        // Swipe up — only trigger if not scrolling in the favorites list
                        if (!isTouchInsideRecyclerView(e1)) {
                            openGoogleSearch()
                            return true
                        }
                    }
                }
                if (abs(dx) > abs(dy) && dx > SWIPE_THRESHOLD && abs(velocityX) > SWIPE_VELOCITY_THRESHOLD) {
                    // Swipe right — open app drawer
                    startActivity(Intent(this@HomeActivity, AppDrawerActivity::class.java))
                    overridePendingTransition(R.anim.slide_up, R.anim.stay)
                    return true
                }
                return false
            }
        })

        updateClockAndDate()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        gestureDetector.onTouchEvent(ev)
        return super.dispatchTouchEvent(ev)
    }

    private fun isTouchInsideRecyclerView(event: MotionEvent): Boolean {
        val rv = binding.favoritesRecyclerView
        val location = IntArray(2)
        rv.getLocationOnScreen(location)
        val x = event.rawX
        val y = event.rawY
        return x >= location[0] && x <= location[0] + rv.width &&
                y >= location[1] && y <= location[1] + rv.height &&
                rv.canScrollVertically(-1) // only block if list is scrollable
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(timeTickReceiver, IntentFilter(Intent.ACTION_TIME_TICK))

        val packageFilter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_REPLACED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, packageFilter)

        updateClockAndDate()
        updateScreenTime()
        refreshFavorites()
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(timeTickReceiver)
            unregisterReceiver(packageReceiver)
        } catch (_: Exception) {}
    }

    @Deprecated("Use onActivityResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_SETTINGS && resultCode == RESULT_OK) {
            recreate()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        // Home screen swallows back button
    }

    private fun updateClockAndDate() {
        val now = Date()
        binding.clockText.text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
        binding.dateText.text = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(now)
    }

    private fun updateScreenTime() {
        if (!PrefsManager.getShowScreenTime()) {
            binding.screenTimeLabel.visibility = android.view.View.GONE
            return
        }
        binding.screenTimeLabel.visibility = android.view.View.VISIBLE

        if (UsageStatsHelper.hasPermission(this)) {
            Thread {
                val totalMinutes = UsageStatsHelper.getTotalScreenTimeToday(this)
                val formatted = UsageStatsHelper.formatTime(totalMinutes)
                runOnUiThread {
                    binding.screenTimeLabel.text = getString(R.string.screen_time_label, formatted)
                }
            }.start()
        } else {
            binding.screenTimeLabel.text = getString(R.string.tap_to_enable_screen_time)
        }
    }

    private fun refreshFavorites() {
        val favorites = FavoritesManager.getFavorites()
        favoritesAdapter.setApps(favorites)
    }

    private fun launchApp(packageName: String, activityName: String) {
        try {
            val intent = Intent().apply {
                setClassName(packageName, activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (e: Exception) {
            // App may have been uninstalled
            FavoritesManager.removeFavorite(packageName)
            refreshFavorites()
            Toast.makeText(this, getString(R.string.app_launch_failed), Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("WrongConstant")
    private fun expandNotifications() {
        try {
            val statusBarService = getSystemService("statusbar")
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val expand = statusBarManager.getMethod("expandNotificationsPanel")
            expand.invoke(statusBarService)
        } catch (_: Exception) {
            // Fallback to cmd approach
            try {
                val process = Runtime.getRuntime().exec(arrayOf("cmd", "statusbar", "expand-notifications"))
                process.inputStream.close()
                process.errorStream.close()
                process.outputStream.close()
                process.destroy()
            } catch (_: Exception) {}
        }
    }

    private fun openGoogleSearch() {
        try {
            val intent = Intent(Intent.ACTION_WEB_SEARCH).apply {
                putExtra(SearchManager.QUERY, "")
            }
            startActivity(intent)
        } catch (_: Exception) {
            // Fallback: try opening Google app directly
            try {
                val intent = packageManager.getLaunchIntentForPackage("com.google.android.googlequicksearchbox")
                if (intent != null) {
                    startActivity(intent)
                }
            } catch (_: Exception) {
                Toast.makeText(this, getString(R.string.app_launch_failed), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun openPhone() {
        try {
            startActivity(Intent(Intent.ACTION_DIAL))
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.app_launch_failed), Toast.LENGTH_SHORT).show()
        }
    }

    private fun openCamera() {
        try {
            startActivity(Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.app_launch_failed), Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val REQUEST_SETTINGS = 1001
        private const val SWIPE_THRESHOLD = 200
        private const val SWIPE_VELOCITY_THRESHOLD = 400
    }
}
