package com.quranapp.android.reader


enum class ReaderMode(val value: String) {
    Guided("mode_guided"),
    VerseByVerse("mode_vbv"),
    Reading("mode_reading");

    companion object {
        fun fromValue(value: String): ReaderMode {
            return entries.find { it.value == value } ?: Guided
        }

        fun fromLegacyStyleInt(style: Int): ReaderMode = when (style) {
            0x2 -> Reading
            else -> VerseByVerse
        }
    }
}
