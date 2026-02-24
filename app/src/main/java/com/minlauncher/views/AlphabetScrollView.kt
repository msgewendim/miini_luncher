package com.minlauncher.views

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View

class AlphabetScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val letters = ('A'..'Z').toList() + '#'
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 28f
    }
    private var onLetterSelectedListener: ((Char) -> Unit)? = null

    fun setOnLetterSelectedListener(listener: (Char) -> Unit) {
        onLetterSelectedListener = listener
    }

    fun setStyle(typeface: Typeface, textColor: Int, fontScale: Float = 1.0f) {
        paint.typeface = typeface
        paint.color = textColor
        paint.textSize = 28f * fontScale
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val itemHeight = height.toFloat() / letters.size
        val centerX = width / 2f

        for (i in letters.indices) {
            val y = itemHeight * i + itemHeight / 2f + paint.textSize / 3f
            canvas.drawText(letters[i].toString(), centerX, y, paint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val index = (event.y / height * letters.size).toInt()
                    .coerceIn(0, letters.size - 1)
                onLetterSelectedListener?.invoke(letters[index])
                return true
            }
        }
        return super.onTouchEvent(event)
    }
}
