package com.youssef.fluid

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.widget.FrameLayout
import android.widget.LinearLayout

/** Rectangular toggle with slightly rounded corners. Focus stays on the parent row. */
class RectSwitchView(context: Context) : FrameLayout(context) {

    private val track = FrameLayout(context)
    private val thumb = FrameLayout(context)
    private var on = false

    init {
        isFocusable = false
        isClickable = false
        layoutParams = LinearLayout.LayoutParams(context.px(110), context.px(56))
        track.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        addView(track)
        thumb.layoutParams = LayoutParams(context.px(42), context.px(42)).apply {
            topMargin = context.px(7)
        }
        addView(thumb)
        setChecked(false, animate = false)
    }

    fun setChecked(value: Boolean, animate: Boolean = true) {
        on = value
        track.background = GradientDrawable().apply {
            cornerRadius = context.px(6).toFloat()
            setColor(if (on) 0xFFF5F5F5.toInt() else 0xFF3A3A3E.toInt())
        }
        thumb.background = GradientDrawable().apply {
            cornerRadius = context.px(4).toFloat()
            setColor(if (on) 0xFF121212.toInt() else 0xFFB4B4B8.toInt())
        }
        val target = context.px(if (on) 61 else 7).toFloat()
        if (animate) {
            thumb.animate().translationX(target).setDuration(130).start()
        } else {
            thumb.translationX = target
        }
    }

    fun isOn(): Boolean = on

    fun toggle() = setChecked(!on)
}
