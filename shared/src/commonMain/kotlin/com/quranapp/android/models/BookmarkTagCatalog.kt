package com.quranapp.android.models

/**
 * Curated, respectful bookmark tag helpers & emoji presets tailored for Quran study & recitation.
 *
 * All offered emojis are strictly respectful and appropriate for the Quran — crude, profane,
 * or disrespectful emojis are excluded from both presets and sanitized from custom inputs.
 */
object BookmarkTagCatalog {
    const val TAG_DELIMITER = "|"

    data class QuickReasonPreset(
        val emoji: String,
        val labelEn: String,
        val labelId: String,
    ) {
        fun formattedTag(langCode: String): String {
            val label = if (isIndonesian(langCode)) labelId else labelEn
            return "$emoji $label"
        }
    }

    /** High-signal 1-tap reasons why people save an ayah. */
    val quickReasons: List<QuickReasonPreset> = listOf(
        QuickReasonPreset("❤️", "Favorite", "Favorit"),
        QuickReasonPreset("🤲", "Dua", "Doa"),
        QuickReasonPreset("🧠", "Memorize", "Hafalkan"),
        QuickReasonPreset("✨", "Reflect", "Tadabbur"),
        QuickReasonPreset("📖", "Practice", "Latihan"),
        QuickReasonPreset("💡", "Reminder", "Pengingat"),
        QuickReasonPreset("🌿", "Peace", "Tenang"),
        QuickReasonPreset("⭐", "Important", "Penting"),
    )

    /**
     * Curated, strictly respectful emoji palette for quick emoji tagging or pairing with custom tags.
     * Deliberately excludes all disrespectful, vulgar, or inappropriate emojis.
     */
    val respectfulEmojis: List<String> = listOf(
        "❤️", "🤲", "✨", "🧠", "📖", "💡",
        "🌿", "⭐", "🌙", "🕌", "🕊️", "🌸",
        "🤍", "💎", "🧭", "🌊", "☀️", "🌱",
        "🤝", "🛡️", "📜", "🎓", "📌", "🔖",
    )

    /** Guardrail filtering out crude/disrespectful emojis if pasted manually into custom tags. */
    private val disallowedEmojis: Set<String> = setOf(
        "💩", "🖕", "🤮", "🤢", "😈", "👿", "👹", "👺", "🤡", "💀", "☠️",
        "🤬", "🍑", "🍆", "🍺", "🍻", "🍷", "🍸", "🍹", "🥂", "🍾", "🥃",
        "🐷", "🐖", "🐽", "🐗", "🎰", "🃏", "👙", "🩲", "🩳",
    )

    fun sanitizeTag(raw: String): String {
        var cleaned = raw
            .replace(TAG_DELIMITER, " ")
            .replace('\n', ' ')
            .replace('\r', ' ')
        for (bad in disallowedEmojis) {
            if (cleaned.contains(bad)) {
                cleaned = cleaned.replace(bad, "")
            }
        }
        return cleaned.trim().replace(Regex("\\s+"), " ").take(40)
    }

    fun encodeTags(tags: Iterable<String>): String {
        val unique = LinkedHashMap<String, String>()
        for (raw in tags) {
            val clean = sanitizeTag(raw)
            if (clean.isEmpty()) continue
            val key = clean.lowercase()
            if (key !in unique) {
                unique[key] = clean
            }
        }
        return unique.values.joinToString(TAG_DELIMITER)
    }

    fun decodeTags(encoded: String?): List<String> {
        if (encoded.isNullOrBlank()) return emptyList()
        val unique = LinkedHashMap<String, String>()
        for (part in encoded.split(TAG_DELIMITER)) {
            val clean = sanitizeTag(part)
            if (clean.isEmpty()) continue
            val key = clean.lowercase()
            if (key !in unique) {
                unique[key] = clean
            }
        }
        return unique.values.toList()
    }

    fun toggleTag(current: List<String>, tag: String): List<String> {
        val clean = sanitizeTag(tag)
        if (clean.isEmpty()) return current
        val existingIdx = current.indexOfFirst { it.equals(clean, ignoreCase = true) }
        return if (existingIdx >= 0) {
            current.toMutableList().apply { removeAt(existingIdx) }
        } else {
            current + clean
        }
    }

    fun containsTag(current: List<String>, tag: String): Boolean {
        val clean = sanitizeTag(tag)
        if (clean.isEmpty()) return false
        return current.any { it.equals(clean, ignoreCase = true) }
    }

    private fun isIndonesian(langCode: String): Boolean =
        langCode.startsWith("id", ignoreCase = true) || langCode.startsWith("in", ignoreCase = true)
}
