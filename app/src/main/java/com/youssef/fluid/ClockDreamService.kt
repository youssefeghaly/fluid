package com.youssef.fluid

import android.os.Handler
import android.os.Looper
import android.service.dreams.DreamService

/** Selectable Android TV screensaver: full-screen Fluid clock. */
class ClockDreamService : DreamService() {

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var clockView: ClockScreensaverView

    private val tick = object : Runnable {
        override fun run() {
            if (::clockView.isInitialized) clockView.updateTime()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        setInteractive(false)
        setFullscreen(true)
        setScreenBright(false)
        clockView = ClockScreensaverView(this)
        setContentView(clockView)
        clockView.updateTime()
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        handler.post(tick)
    }

    override fun onDreamingStopped() {
        handler.removeCallbacks(tick)
        super.onDreamingStopped()
    }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(tick)
        super.onDetachedFromWindow()
    }
}
