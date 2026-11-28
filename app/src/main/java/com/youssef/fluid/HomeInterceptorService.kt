package com.youssef.fluid

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

/**
 * The stock launcher on several Android TV boxes wins HOME even when Fluid is selected.
 * Only relaunch when the stock launcher is genuinely the active window; never over Settings.
 */
class HomeInterceptorService : AccessibilityService() {

    private var lastLaunch = 0L
    private val handler = Handler(Looper.getMainLooper())

    private val launchCheck = Runnable {
        if (isStockLauncherForeground()) {
            lastLaunch = SystemClock.elapsedRealtime()
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            )
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        // Retry a few times for boot, but only when the stock launcher is actually active.
        handler.postDelayed(launchCheck, 1200)
        handler.postDelayed(launchCheck, 3000)
        handler.postDelayed(launchCheck, 6000)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString().orEmpty()
        if (pkg !in STOCK_LAUNCHERS) return

        val now = SystemClock.elapsedRealtime()
        val wait = if (now - lastLaunch < 900) 900 - (now - lastLaunch) else 180
        handler.removeCallbacks(launchCheck)
        handler.postDelayed(launchCheck, wait)
    }

    private fun isStockLauncherForeground(): Boolean {
        val pkg = getRootInActiveWindow()?.packageName?.toString()
            ?: return true // fallback: launch on the stock-launcher event
        return pkg in STOCK_LAUNCHERS
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    override fun onInterrupt() = Unit

    private companion object {
        val STOCK_LAUNCHERS = setOf(
            "com.google.android.tvlauncher",
            "com.google.android.apps.tv.launcherx",
            "com.amazon.tv.launcher",
            "com.android.tv.launcher",
            "com.tcl.launcher"
        )
    }
}
