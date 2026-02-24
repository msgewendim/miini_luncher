package com.minlauncher.utils

import android.content.Context
import android.content.Intent
import com.minlauncher.models.AppInfo

object AppLoader {

    fun loadApps(context: Context, callback: (List<AppInfo>) -> Unit) {
        Thread {
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val pm = context.packageManager
            val resolveInfos = pm.queryIntentActivities(intent, 0)
            val ownPackage = context.packageName

            val apps = resolveInfos
                .filter { it.activityInfo.packageName != ownPackage }
                .map { ri ->
                    AppInfo(
                        label = ri.loadLabel(pm).toString(),
                        packageName = ri.activityInfo.packageName,
                        activityName = ri.activityInfo.name
                    )
                }
                .sorted()
                .filter { !HiddenAppsManager.isHidden(it.packageName) }

            (context as? android.app.Activity)?.runOnUiThread {
                callback(apps)
            }
        }.start()
    }
}
