package com.youssef.fluid

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.os.Handler
import android.os.Looper
import android.view.View
import androidx.core.content.res.ResourcesCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Full-screen digital clock: time centered independently, lowercase am/pm to its right. */
class ClockScreensaverView(context: Context) : View(context) {

    private val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(208, 208, 208)
        textAlign = Paint.Align.LEFT
        typeface = ResourcesCompat.getFont(context, R.font.manrope_bold) ?: Typeface.DEFAULT_BOLD
    }
    private val amPmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(170, 170, 170)
        textAlign = Paint.Align.LEFT
        typeface = ResourcesCompat.getFont(context, R.font.manrope_bold) ?: Typeface.DEFAULT_BOLD
    }
    private val timeBounds = Rect()
    private val amPmBounds = Rect()

    private var time = "12:48"
    private var amPm = "pm"
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            updateTime()
            handler.postDelayed(this, 1000)
        }
    }

    init {
        setBackgroundColor(Color.BLACK)
        isFocusable = false
        isClickable = false
    }

    fun updateTime() {
        val now = Date()
        time = SimpleDateFormat("h:mm", Locale.getDefault()).format(now)
        amPm = SimpleDateFormat("a", Locale.getDefault()).format(now).lowercase(Locale.getDefault())
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        updateTime()
        handler.post(tick)
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(tick)
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val mainSize = h * 0.445f * 0.80f
        val amPmSize = mainSize * 0.30f * 0.80f

        timePaint.textSize = mainSize
        amPmPaint.textSize = amPmSize
        timePaint.getTextBounds(time, 0, time.length, timeBounds)
        amPmPaint.getTextBounds(amPm, 0, amPm.length, amPmBounds)

        val timeInkWidth = timeBounds.width().toFloat()
        val timeInkHeight = timeBounds.height().toFloat()
        // Center the actual ink of the time; am/pm is not part of the centering.
        val timeX = (w - timeInkWidth) / 2f - timeBounds.left
        val timeBottom = h / 2f + timeInkHeight / 2f
        val timeBaseline = timeBottom - timeBounds.bottom
        canvas.drawText(time, timeX, timeBaseline, timePaint)

        val timeRight = timeX + timeBounds.right
        val gap = mainSize * 0.055f
        val amPmX = timeRight + gap
        val amPmBaseline = timeBottom - amPmBounds.bottom
        canvas.drawText(amPm, amPmX, amPmBaseline, amPmPaint)
    }
}
