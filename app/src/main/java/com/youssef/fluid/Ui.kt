package com.youssef.fluid

import android.content.Context
import android.util.TypedValue
import android.widget.TextView
import kotlin.math.roundToInt

/** Design dimensions are authored for a 1920x1080 canvas and scaled by screen height. */
fun Context.px(value: Int): Int =
    (value * resources.displayMetrics.heightPixels / 1080f).roundToInt()

fun TextView.sizePx(value: Int) {
    setTextSize(TypedValue.COMPLEX_UNIT_PX, context.px(value).toFloat())
}
