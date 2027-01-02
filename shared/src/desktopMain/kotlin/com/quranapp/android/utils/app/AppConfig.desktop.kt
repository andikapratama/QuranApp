package com.quranapp.android.utils.app

import com.quranapp.android.shared.BuildConfig

actual val IS_DEBUG: Boolean
    get() = BuildConfig.DEBUG

actual val IS_TESTING_BUILD: Boolean
    get() = BuildConfig.IS_TESTING_BUILD

actual val APP_VERSION_CODE: Int = BuildConfig.VERSION_CODE

actual val APP_VERSION_NAME: String
    get() = if (IS_DEBUG) "${BuildConfig.VERSION_NAME}-desktop-debug" else "${BuildConfig.VERSION_NAME}-desktop"
