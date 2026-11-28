package com.youssef.fluid

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

object BoostManager {
    private const val ALWAYS_FINISH = Settings.Global.ALWAYS_FINISH_ACTIVITIES

    fun canWriteSecureSettings(context: Context): Boolean =
        context.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) ==
            PackageManager.PERMISSION_GRANTED

    fun isBoostActive(context: Context): Boolean = try {
        Settings.Global.getInt(context.contentResolver, ALWAYS_FINISH, 0) == 1
    } catch (_: Exception) {
        false
    }

    fun setBoost(context: Context, enabled: Boolean): Boolean {
        if (!canWriteSecureSettings(context)) return false
        return try {
            Settings.Global.putInt(context.contentResolver, ALWAYS_FINISH, if (enabled) 1 else 0)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun isHomeFixEnabled(context: Context): Boolean {
        val manager = context.getSystemService(AccessibilityManager::class.java)
        return manager.getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { info ->
                val serviceInfo = info.resolveInfo?.serviceInfo ?: return@any false
                val className = if (serviceInfo.name.startsWith(".")) {
                    context.packageName + serviceInfo.name
                } else {
                    serviceInfo.name
                }
                serviceInfo.packageName == context.packageName &&
                    className == HomeInterceptorService::class.java.name
            }
    }

    fun openAccessibilitySettings(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        )
    }

    fun openWifiSettings(context: Context) {
        context.startActivity(
            Intent(Settings.ACTION_WIFI_SETTINGS)
        )
    }
}
