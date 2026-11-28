package com.youssef.fluid

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.Settings

class AppRepository(
    private val context: Context,
    private val prefs: Prefs
) {
    private val packageManager = context.packageManager
    private val installed = mutableListOf<AppInfo>()
    private val hidden = prefs.hidden().toMutableSet()

    fun load(onLoaded: () -> Unit) {
        Thread {
            val found = mutableListOf<AppInfo>()
            val seen = mutableSetOf<String>()
            val leanback = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
            val normal = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

            @Suppress("DEPRECATION")
            val leanbackResolved = packageManager.queryIntentActivities(leanback, 0)
            @Suppress("DEPRECATION")
            val normalResolved = packageManager.queryIntentActivities(normal, 0)

            for (info in leanbackResolved) {
                addApp(found, seen, info)
            }
            for (info in normalResolved) {
                val pkg = info.activityInfo.packageName
                if (seen.contains(pkg)) continue
                val appInfo = info.activityInfo.applicationInfo
                val system = (appInfo.flags and (
                    ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
                    )) != 0
                if (system) continue
                addApp(found, seen, info)
            }

            found.sortBy { it.label.lowercase() }
            installed.clear()
            installed.addAll(found)
            Handler(Looper.getMainLooper()).post(onLoaded)
        }.start()
    }

    private fun addApp(
        target: MutableList<AppInfo>,
        seen: MutableSet<String>,
        info: android.content.pm.ResolveInfo
    ) {
        val pkg = info.activityInfo.packageName
        if (pkg == context.packageName || pkg in BLOCKED || !seen.add(pkg)) return
        val appInfo = info.activityInfo.applicationInfo
        val system = (appInfo.flags and (
            ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
            )) != 0
        val label = info.loadLabel(packageManager).toString()
        if (label.isBlank() || label == "?") return
        target.add(
            AppInfo(
                packageName = pkg,
                label = label,
                icon = info.loadIcon(packageManager),
                systemApp = system
            )
        )
    }

    fun userApps(): List<AppInfo> = installed.sortedBy { it.label.lowercase() }

    fun homeApps(): List<AppInfo> {
        val ordered = prefs.order()
        val visible = installed.filter { !hidden.contains(it.packageName) }
        val byPackage = visible.associateBy { it.packageName }
        val result = mutableListOf<AppInfo>()
        for (pkg in ordered) {
            byPackage[pkg]?.let { result.add(it) }
        }
        for (app in visible.sortedBy { it.label.lowercase() }) {
            if (result.none { it.packageName == app.packageName }) result.add(app)
        }
        return result
    }

    fun isHidden(packageName: String): Boolean = hidden.contains(packageName)

    fun setHidden(packageName: String, value: Boolean) {
        if (value) hidden.add(packageName) else hidden.remove(packageName)
        prefs.setHidden(hidden)
    }

    fun move(packageName: String, direction: Int) {
        val apps = homeApps().toMutableList()
        val index = apps.indexOfFirst { it.packageName == packageName }
        if (index < 0) return
        val target = index + direction
        if (target < 0 || target >= apps.size) return
        val item = apps.removeAt(index)
        apps.add(target, item)
        prefs.setOrder(apps.map { it.packageName })
    }

    fun launch(app: AppInfo) {
        val intent = packageManager.getLeanbackLaunchIntentForPackage(app.packageName)
            ?: packageManager.getLaunchIntentForPackage(app.packageName)
            ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private companion object {
        val BLOCKED = setOf(
            "com.google.android.tvlauncher",
            "com.google.android.apps.tv.launcherx",
            "com.amazon.tv.launcher",
            "com.tcl.launcher.player.browser.capybaba",
            "com.android.tv.settings",
            "com.android.settings"
        )
    }

    fun openAppInfo(packageName: String) {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:$packageName"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
