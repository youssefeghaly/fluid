package com.youssef.fluid

import android.service.dreams.DreamService

/** Selectable Android TV screensaver: full-screen Fluid clock. */
class ClockDreamService : DreamService() {

    private lateinit var clockView: ClockScreensaverView

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        setInteractive(false)
        setFullscreen(true)
        setScreenBright(false)
        clockView = ClockScreensaverView(this)
        setContentView(clockView)
        clockView.updateTime()
    }
}
