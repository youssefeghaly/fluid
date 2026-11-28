package com.youssef.fluid

import android.app.Application

class FluidApp : Application() {
    lateinit var prefs: Prefs
    lateinit var repository: AppRepository

    override fun onCreate() {
        super.onCreate()
        instance = this
        prefs = Prefs(this)
        repository = AppRepository(this, prefs)
    }

    companion object {
        lateinit var instance: FluidApp
            private set
    }
}
