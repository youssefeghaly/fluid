package com.youssef.fluid

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat

/** Fixed-size box that centers a digit by its real glyph bounds, without clipping. */
class DigitValueView(context: Context, private var value: Int) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = ResourcesCompat.getFont(context, R.font.manrope_bold) ?: Typeface.DEFAULT_BOLD
        color = ContextCompat.getColor(context, R.color.white)
    }
    private val backgroundDrawable =
        ContextCompat.getDrawable(context, R.drawable.bg_value)
    private val textBounds = Rect()

    init {
        layoutParams = android.widget.LinearLayout.LayoutParams(
            context.px(90), context.px(64)
        )
        isFocusable = false
        isClickable = false
        contentDescription = value.toString()
    }

    fun setValue(newValue: Int) {
        value = newValue
        contentDescription = newValue.toString()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        backgroundDrawable?.let {
            it.setBounds(0, 0, width, height)
            it.draw(canvas)
        }
        paint.textSize = context.px(45).toFloat()
        val text = value.toString()
        paint.getTextBounds(text, 0, text.length, textBounds)
        val baseline = height / 2f - (textBounds.top + textBounds.bottom) / 2f
        canvas.drawText(text, width / 2f, baseline, paint)
    }
}
