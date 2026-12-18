package com.quranapp.android.utils.miscellenous

import com.quranapp.android.locale.AppLocale
import com.quranapp.android.locale.platformLocale
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date

internal actual fun platformFormatLocalizedTime(epochMillis: Long, locale: AppLocale): String {
    return DateFormat.getTimeInstance(DateFormat.SHORT, locale.platformLocale)
        .format(Date(epochMillis))
}

internal actual fun platformFormatLocalizedDate(
    epochMillis: Long,
    includeYear: Boolean,
    locale: AppLocale,
): String {
    val javaLocale = locale.platformLocale
    val pattern = if (includeYear) "d MMM yyyy" else "d MMM"
    return SimpleDateFormat(pattern, javaLocale).format(Date(epochMillis))
}
