package com.quranapp.android.locale

private val RTL_LANGUAGE_CODES = setOf("ar", "ckb", "fa", "he", "iw", "ji", "sd", "ur", "yi")

internal fun isRtlLanguage(languageCode: String): Boolean =
    languageCode.lowercase() in RTL_LANGUAGE_CODES
