package com.minlauncher.utils

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import java.util.Calendar

data class AppUsageInfo(
    val appName: String,
    val packageName: String,
    val totalTimeMinutes: Long
)

object UsageStatsHelper {

    fun hasPermission(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun requestPermission(context: Context) {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun getTodayUsage(context: Context): List<AppUsageInfo> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return queryUsage(context, cal.timeInMillis, System.currentTimeMillis())
    }

    fun getWeekUsage(context: Context): List<AppUsageInfo> {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -7)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return queryUsage(context, cal.timeInMillis, System.currentTimeMillis())
    }

    fun getTotalScreenTimeToday(context: Context): Long {
        return getTodayUsage(context).sumOf { it.totalTimeMinutes }
    }

    private fun queryUsage(context: Context, startTime: Long, endTime: Long): List<AppUsageInfo> {
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyList()

        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, startTime, endTime)
            ?: return emptyList()

        val pm = context.packageManager
        val aggregated = mutableMapOf<String, Long>()

        for (stat in stats) {
            val foregroundTime = stat.totalTimeInForeground
            if (foregroundTime > 0) {
                aggregated[stat.packageName] =
                    (aggregated[stat.packageName] ?: 0L) + foregroundTime
            }
        }

        return aggregated
            .map { (pkg, timeMs) ->
                val appName = try {
                    pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
                } catch (e: Exception) {
                    pkg.substringAfterLast('.')
                }
                AppUsageInfo(appName, pkg, timeMs / 60000)
            }
            .filter { it.totalTimeMinutes > 0 }
            .sortedByDescending { it.totalTimeMinutes }
            .take(20)
    }

    fun formatTime(minutes: Long): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }
}
