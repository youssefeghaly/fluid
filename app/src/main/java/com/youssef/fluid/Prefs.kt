package com.youssef.fluid

import android.content.Context

class Prefs(context: Context) {
    private val sp = context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    var appsPerRow: Int
        get() = sp.getInt(KEY_COLUMNS, 5).coerceIn(3, 6)
        set(value) = sp.edit().putInt(KEY_COLUMNS, value.coerceIn(3, 6)).apply()

    var clock24: Boolean
        get() = sp.getBoolean(KEY_CLOCK_24, true)
        set(value) = sp.edit().putBoolean(KEY_CLOCK_24, value).apply()

    var boostEnabled: Boolean
        get() = sp.getBoolean(KEY_BOOST, false)
        set(value) = sp.edit().putBoolean(KEY_BOOST, value).apply()

    var homeFixWanted: Boolean
        get() = sp.getBoolean(KEY_HOME_FIX, false)
        set(value) = sp.edit().putBoolean(KEY_HOME_FIX, value).apply()

    fun hidden(): Set<String> =
        sp.getStringSet(KEY_HIDDEN, emptySet())?.toSet() ?: emptySet()

    fun setHidden(packages: Set<String>) {
        sp.edit().putStringSet(KEY_HIDDEN, HashSet(packages)).apply()
    }

    fun order(): List<String> =
        sp.getString(KEY_ORDER, "").orEmpty().split('\n').filter { it.isNotBlank() }

    fun setOrder(packages: List<String>) {
        sp.edit().putString(KEY_ORDER, packages.joinToString("\n")).apply()
    }

    companion object {
        const val NAME = "fluid"
        const val KEY_COLUMNS = "apps_per_row"
        const val KEY_CLOCK_24 = "clock_24"
        const val KEY_HIDDEN = "hidden_packages"
        const val KEY_ORDER = "app_order"
        const val KEY_BOOST = "boost_enabled"
        const val KEY_HOME_FIX = "home_fix_wanted"
    }
}
