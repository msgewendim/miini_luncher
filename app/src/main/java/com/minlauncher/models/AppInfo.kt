package com.minlauncher.models

data class AppInfo(
    val label: String,
    val packageName: String,
    val activityName: String
) : Comparable<AppInfo> {
    override fun compareTo(other: AppInfo): Int =
        label.compareTo(other.label, ignoreCase = true)
}
