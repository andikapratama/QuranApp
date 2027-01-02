package com.quranapp.android.utils.reader

object QuranScripts {
    const val LPMQ_MSI = "lpmq_msi"
    const val UTHMANI = "uthmani"
    const val DK_INDOPAK = "dk_indopak"
    const val NASTALEEQ_INDOPAK = "nastaleeq_indopak"
    const val KFQPC_V1 = "kfqpc_v1"
    const val KFQPC_V2 = "kfqpc_v2"
    const val KFQPC_V4 = "kfqpc_v4_tajweed"
    const val DEFAULT = LPMQ_MSI

    val supported: Set<String> = setOf(
        LPMQ_MSI,
        UTHMANI,
        DK_INDOPAK,
        KFQPC_V2,
    )

    fun coerce(scriptCode: String): String = when {
        scriptCode == KFQPC_V1 || scriptCode == KFQPC_V4 -> KFQPC_V2
        scriptCode in supported -> scriptCode
        else -> DEFAULT
    }
}

enum class QuranScriptVariant(val value: String) {
    INDOPAK_16("indopak_16"),
    INDOPAK_15("indopak_15"),
    ;

    companion object {
        fun fromValue(value: String?): QuranScriptVariant? {
            return entries.find { it.value == value }
        }
    }
}
