package com.quranapp.android

import android.content.Context
import android.content.pm.ApplicationInfo
import com.quranapp.android.shared.BuildConfig

object AndroidAppContext {
    @Volatile
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
        val debuggable = (appContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        BuildConfig.DEBUG = debuggable
        // Enable testing-only features in Android debug and profile (.debug suffix) builds,
        // while keeping public release builds (com.pratamalabs.smoothquran) strictly locked down.
        BuildConfig.IS_TESTING_BUILD = debuggable || appContext.packageName.endsWith(".debug")
    }

    fun get(): Context {
        check(::appContext.isInitialized) {
            "AndroidAppContext is not initialized"
        }

        return appContext
    }
}
