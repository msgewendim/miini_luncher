package com.minlauncher.adapters

import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.minlauncher.R
import com.minlauncher.utils.ThemeManager

class FontPreviewAdapter(
    private val onFontSelected: (String) -> Unit
) : RecyclerView.Adapter<FontPreviewAdapter.ViewHolder>() {

    private val fontFamilies = ThemeManager.fontFamilies
    private var selectedFont: String = ""
    private var accentColor: Int = 0xFFFFFFFF.toInt()
    private var textColor: Int = 0xFFFFFFFF.toInt()
    private var fontScale: Float = 1.0f

    class ViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_font_preview, parent, false) as TextView
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val fontFamily = fontFamilies[position]
        val displayName = ThemeManager.getFontDisplayName(fontFamily)
        holder.textView.apply {
            text = displayName
            typeface = Typeface.create(fontFamily, Typeface.NORMAL)
            textSize = 18f * fontScale
            setTextColor(if (fontFamily == selectedFont) accentColor else textColor)
            setOnClickListener {
                val oldSelected = selectedFont
                selectedFont = fontFamily
                notifyItemChanged(fontFamilies.indexOf(oldSelected))
                notifyItemChanged(position)
                onFontSelected(fontFamily)
            }
        }
    }

    override fun getItemCount(): Int = fontFamilies.size

    fun setSelectedFont(font: String) {
        selectedFont = font
        notifyDataSetChanged()
    }

    fun setColors(textColor: Int, accentColor: Int) {
        this.textColor = textColor
        this.accentColor = accentColor
        notifyDataSetChanged()
    }

    fun setFontScale(scale: Float) {
        this.fontScale = scale
        notifyDataSetChanged()
    }
}
