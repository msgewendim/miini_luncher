package com.minlauncher.adapters

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.minlauncher.R
import com.minlauncher.models.AppInfo

class AppListAdapter(
    private val onClick: (AppInfo) -> Unit,
    private val onLongClick: (AppInfo) -> Unit
) : RecyclerView.Adapter<AppListAdapter.ViewHolder>() {

    private var allApps: List<AppInfo> = emptyList()
    private var filteredApps: List<AppInfo> = emptyList()
    private var typeface: Typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
    private var textColor: Int = 0xFFFFFFFF.toInt()
    private var fontScale: Float = 1.0f

    class ViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_app, parent, false) as TextView
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val app = filteredApps[position]
        holder.textView.apply {
            text = app.label
            setTypeface(typeface)
            setTextColor(textColor)
            textSize = 18f * fontScale
            setOnClickListener { onClick(app) }
            setOnLongClickListener {
                onLongClick(app)
                true
            }
        }
    }

    override fun getItemCount(): Int = filteredApps.size

    fun setApps(apps: List<AppInfo>) {
        allApps = apps
        filteredApps = apps
        notifyDataSetChanged()
    }

    fun filter(query: String) {
        filteredApps = if (query.isBlank()) {
            allApps
        } else {
            allApps.filter { it.label.contains(query, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }

    fun setStyle(typeface: Typeface, textColor: Int) {
        this.typeface = typeface
        this.textColor = textColor
        notifyDataSetChanged()
    }

    fun setFontScale(scale: Float) {
        this.fontScale = scale
        notifyDataSetChanged()
    }

    fun getItem(position: Int): AppInfo = filteredApps[position]

    fun removeAt(position: Int) {
        val mutable = filteredApps.toMutableList()
        mutable.removeAt(position)
        filteredApps = mutable
        allApps = mutable
        notifyItemRemoved(position)
    }

    fun getPositionForLetter(letter: Char): Int {
        if (letter == '#') {
            return filteredApps.indexOfFirst { !it.label.first().isLetter() }.coerceAtLeast(0)
        }
        val upper = letter.uppercaseChar()
        val pos = filteredApps.indexOfFirst { it.label.firstOrNull()?.uppercaseChar() == upper }
        return if (pos >= 0) pos else 0
    }

    fun moveItem(fromPosition: Int, toPosition: Int) {
        val mutable = filteredApps.toMutableList()
        val item = mutable.removeAt(fromPosition)
        mutable.add(toPosition, item)
        filteredApps = mutable
        allApps = mutable
        notifyItemMoved(fromPosition, toPosition)
    }
}
