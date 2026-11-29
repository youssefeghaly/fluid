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

/** Full-screen digital clock screensaver: time only, with a small AM/PM. */
class ClockScreensaverView(context: Context) : View(context) {

    private val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(208, 208, 208)
        textAlign = Paint.Align.CENTER
        typeface = ResourcesCompat.getFont(context, R.font.manrope_bold) ?: Typeface.DEFAULT_BOLD
    }
    private val amPmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(170, 170, 170)
        textAlign = Paint.Align.LEFT
        typeface = ResourcesCompat.getFont(context, R.font.manrope_bold) ?: Typeface.DEFAULT_BOLD
    }
    private val timeBounds = Rect()
    private val amPmBounds = Rect()

    private var time = "1:50"
    private var amPm = "AM"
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
        val mainSize = h * 0.445f
        val amPmSize = mainSize * 0.30f

        timePaint.textSize = mainSize
        timePaint.getTextBounds(time, 0, time.length, timeBounds)
        val timeWidth = timePaint.measureText(time)
        amPmPaint.textSize = amPmSize
        amPmPaint.getTextBounds(amPm, 0, amPm.length, amPmBounds)
        val amWidth = amPmPaint.measureText(amPm)
        val gap = mainSize * 0.055f
        val groupWidth = timeWidth + gap + amWidth
        val groupLeft = (w - groupWidth) / 2f
        val timeBottom = h / 2f + (timeBounds.bottom - timeBounds.top) / 2f
        val timeBaseline = timeBottom - timeBounds.bottom
        canvas.drawText(time, groupLeft + timeWidth / 2f, timeBaseline, timePaint)

        val amX = groupLeft + timeWidth + gap
        val amBaseline = timeBottom - amPmBounds.bottom
        canvas.drawText(amPm, amX, amBaseline, amPmPaint)
    }
}
