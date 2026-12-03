package com.youssef.fluid

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.util.Log

/** Handles fluidremote://launch?package=<tv package> links from the phone remote. */
class RemoteLaunchActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pkg = intent?.data?.getQueryParameter("package")
        Log.d("FluidRemoteLaunch", "package=$pkg")
        if (!pkg.isNullOrBlank()) {
            val launch = packageManager.getLeanbackLaunchIntentForPackage(pkg)
                ?: packageManager.getLaunchIntentForPackage(pkg)
                ?: packageManager.queryIntentActivities(
                    Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
                        .setPackage(pkg),
                    0
                ).firstOrNull()?.let { info ->
                    Intent(Intent.ACTION_MAIN)
                        .setComponent(ComponentName(pkg, info.activityInfo.name))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            Log.d("FluidRemoteLaunch", "launch=$launch")
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    startActivity(launch)
                } catch (e: Exception) {
                    Log.e("FluidRemoteLaunch", "failed", e)
                }
            }
        }
        finish()
    }
}
