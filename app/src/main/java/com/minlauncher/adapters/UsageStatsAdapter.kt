package com.minlauncher.adapters

import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.minlauncher.R
import com.minlauncher.utils.AppUsageInfo
import com.minlauncher.utils.UsageStatsHelper

class UsageStatsAdapter : RecyclerView.Adapter<UsageStatsAdapter.ViewHolder>() {

    private var items: List<AppUsageInfo> = emptyList()
    private var maxMinutes: Long = 1
    private var accentColor: Int = 0xFFFFFFFF.toInt()
    private var textColor: Int = 0xFFFFFFFF.toInt()
    private var typeface: Typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
    private var fontScale: Float = 1.0f

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val appName: TextView = view.findViewById(R.id.appNameText)
        val usageTime: TextView = view.findViewById(R.id.usageTimeText)
        val progressBar: ProgressBar = view.findViewById(R.id.usageProgressBar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_usage_stat, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.appName.apply {
            text = item.appName
            setTypeface(typeface)
            setTextColor(textColor)
            textSize = 16f * fontScale
        }
        holder.usageTime.apply {
            text = UsageStatsHelper.formatTime(item.totalTimeMinutes)
            setTypeface(typeface)
            textSize = 14f * fontScale
        }
        holder.progressBar.apply {
            max = maxMinutes.toInt().coerceAtLeast(1)
            progress = item.totalTimeMinutes.toInt()
            progressTintList = ColorStateList.valueOf(accentColor)
        }
    }

    override fun getItemCount(): Int = items.size

    fun setData(data: List<AppUsageInfo>) {
        items = data
        maxMinutes = data.maxOfOrNull { it.totalTimeMinutes } ?: 1
        notifyDataSetChanged()
    }

    fun setStyle(typeface: Typeface, textColor: Int, accentColor: Int) {
        this.typeface = typeface
        this.textColor = textColor
        this.accentColor = accentColor
        notifyDataSetChanged()
    }

    fun setFontScale(scale: Float) {
        this.fontScale = scale
        notifyDataSetChanged()
    }
}
