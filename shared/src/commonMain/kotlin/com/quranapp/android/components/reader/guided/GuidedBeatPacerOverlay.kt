package com.quranapp.android.components.reader.guided

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_chevron_left
import com.quranapp.android.generated.resources.dr_icon_chevron_right
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.guided_echo_phase_listen
import com.quranapp.android.generated.resources.guided_echo_phase_your_turn
import com.quranapp.android.generated.resources.guided_pacer_beat_ghunnah
import com.quranapp.android.generated.resources.guided_pacer_beat_madd
import com.quranapp.android.generated.resources.guided_pacer_beat_qalqalah
import com.quranapp.android.generated.resources.guided_pacer_beat_saktah
import com.quranapp.android.generated.resources.guided_pacer_beat_stop
import com.quranapp.android.generated.resources.guided_pacer_close
import com.quranapp.android.generated.resources.guided_pacer_faster
import com.quranapp.android.generated.resources.guided_pacer_haptic_off
import com.quranapp.android.generated.resources.guided_pacer_haptic_on
import com.quranapp.android.generated.resources.guided_pacer_looping
import com.quranapp.android.generated.resources.guided_pacer_next_chunk
import com.quranapp.android.generated.resources.guided_pacer_pause
import com.quranapp.android.generated.resources.guided_pacer_play
import com.quranapp.android.generated.resources.guided_pacer_prev_chunk
import com.quranapp.android.generated.resources.guided_pacer_show_translation
import com.quranapp.android.generated.resources.guided_pacer_show_translit
import com.quranapp.android.generated.resources.guided_pacer_slower
import com.quranapp.android.generated.resources.guided_pacer_speed_label
import com.quranapp.android.generated.resources.guided_pacer_sync_qari
import com.quranapp.android.generated.resources.guided_pacer_sync_qari_active
import com.quranapp.android.generated.resources.guided_pacer_sync_qari_desc
import com.quranapp.android.generated.resources.guided_pacer_tempo_fast
import com.quranapp.android.generated.resources.guided_pacer_tempo_fast_term
import com.quranapp.android.generated.resources.guided_pacer_tempo_normal
import com.quranapp.android.generated.resources.guided_pacer_tempo_normal_term
import com.quranapp.android.generated.resources.guided_pacer_tempo_slow
import com.quranapp.android.generated.resources.guided_pacer_tempo_slow_term
import com.quranapp.android.generated.resources.guided_pacer_tick_sound_off
import com.quranapp.android.generated.resources.guided_pacer_tick_sound_on
import com.quranapp.android.generated.resources.guided_pacer_title
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.reader.guided.EchoPracticePhase
import com.quranapp.android.reader.guided.GuidedColorVisionMode
import com.quranapp.android.reader.guided.PacerBeatKind
import com.quranapp.android.reader.guided.PacerStep
import com.quranapp.android.reader.guided.PacerTempoPreset
import com.quranapp.android.reader.guided.PacerTimeline
import com.quranapp.android.theme.alpha
import com.quranapp.android.utils.reader.TranslUtils
import com.quranapp.android.utils.reader.buildTranslationAnnotatedString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

internal data class PacerWordAnchor(
    val wordKey: String,
    val rootTopLeft: Offset,
    val textOffset: Offset,
    val textLayoutResult: TextLayoutResult,
    val ghostInsertPos: Int,
    val fontSizePx: Float,
    val scale: Float = 1f,
)

/**
 * Estimates the visual top (in ems above the baseline) of the Arabic letter cluster at
 * [baseCharIndex] in LPMQ Isep Misbah, calibrated against all 99,127 shaped clusters across
 * the Kemenag MSI Quran so the bouncing Beat Pacer dot rests cleanly above dots, fathah,
 * dammah, shaddah, Iqlab small mim, and Naskh stacked prefixes (`تَجْ`, `يَخْ`, `نِحْ`, `وَمِمَّا`)
 * without clipping through them or floating unnecessarily high above short letters.
 */
internal fun estimateClusterTopEm(text: CharSequence, baseCharIndex: Int): Float {
    if (text.isEmpty()) return 0.65f
    var idx = baseCharIndex.coerceIn(0, text.length - 1)
    // Walk back to base character if pointing at a combining mark
    while (idx > 0 && isArabicCombiningMark(text[idx])) {
        idx--
    }
    val base = text[idx]

    val isAlif = base == '\u0627' || base == '\u0623' || base == '\u0625' || base == '\u0622' || base == '\u0671'
    val isLam = base == '\u0644'
    val isKaf = base == '\u0643' || base == '\u06A9'
    val isTaZa = base == '\u0637' || base == '\u0638'

    // Letters whose upper dots sit noticeably above the baseline body in LPMQ
    val isHighDotted = base == '\u062A' || // ت
        base == '\u062B' || // ث
        base == '\u0630' || // ذ
        base == '\u063A' || // غ
        base == '\u0641' || // ف
        base == '\u0642' || // ق
        base == '\u0646' || // ن
        base == '\u0629'    // ة

    val isLowDotted = base == '\u062E' || // خ
        base == '\u0632' || // ز
        base == '\u0634' || // ش
        base == '\u0636' || // ض
        base == '\u0624'    // ؤ

    val isMediumPlain = base == '\u062F' || // د
        base == '\u062D' || // ح
        base == '\u062C' || // ج
        base == '\u0639' || // ع
        base == '\u0635' || // ص
        base == '\u0647' || // ه
        base == '\u0626'    // ئ

    // Scan combining marks attached to this base character
    var hasShaddah = false
    var hasDaggerAlif = false
    var hasMaddah = false
    var hasDammah = false
    var hasFathah = false
    var hasSukun = false
    var hasIqlabMim = false
    var hasOtherUpper = false
    var scan = idx + 1
    while (scan < text.length && isArabicCombiningMark(text[scan])) {
        when (text[scan]) {
            '\u0651' -> hasShaddah = true
            '\u0670' -> hasDaggerAlif = true
            '\u0653', '\u06E4' -> hasMaddah = true
            '\u064F', '\u064C', '\u0657' -> hasDammah = true
            '\u064E', '\u064B' -> hasFathah = true
            '\u0652', '\u06E1' -> hasSukun = true
            '\u06E2' -> hasIqlabMim = true
            '\u0654', '\u06DF', '\u06E0' -> hasOtherUpper = true
        }
        scan++
    }
    val nextBase = if (scan < text.length) text[scan] else null
    val hasAnyUpperVowel = hasFathah || hasDammah || hasSukun || hasOtherUpper

    // Allah ligature (`اللّٰه`): both the first `ل` and the shaddah+dagger `لّٰ` share the tall crown
    if (isLam && hasShaddah && hasDaggerAlif) return 1.48f
    if (isLam && nextBase == '\u0644') {
        var nextScan = scan + 1
        while (nextScan < text.length && isArabicCombiningMark(text[nextScan])) {
            if (text[nextScan] == '\u0670') return 1.24f
            nextScan++
        }
    }

    var est = when {
        isKaf -> when {
            hasShaddah && (hasAnyUpperVowel || hasDaggerAlif) -> 1.42f
            hasDammah -> 1.32f
            hasDaggerAlif || hasMaddah -> 1.30f
            hasFathah || hasSukun || hasOtherUpper -> 1.22f
            hasShaddah -> 1.18f
            else -> 1.06f
        }
        isLam -> when {
            hasShaddah && (hasAnyUpperVowel || hasDaggerAlif) -> 1.40f
            hasDammah -> 1.32f
            hasDaggerAlif -> 1.30f
            hasFathah || hasSukun || hasOtherUpper -> 1.22f
            hasMaddah || hasShaddah -> 1.18f
            else -> 0.94f
        }
        isAlif -> when {
            hasDaggerAlif -> 1.30f
            hasDammah -> 1.28f
            hasMaddah || base == '\u0622' -> 1.18f
            hasFathah || hasSukun || hasOtherUpper || base == '\u0623' -> 1.18f
            hasShaddah -> 1.16f
            else -> 0.86f
        }
        isTaZa -> when {
            hasShaddah && (hasAnyUpperVowel || hasDaggerAlif) -> 1.32f
            hasDammah || hasDaggerAlif || hasMaddah -> 1.08f
            hasFathah || hasSukun || hasOtherUpper || hasShaddah -> 1.02f
            else -> 0.96f
        }
        isHighDotted -> when {
            hasShaddah && hasDaggerAlif -> 1.26f
            hasShaddah && hasAnyUpperVowel -> 1.18f
            hasMaddah -> 1.16f
            hasDammah -> 1.12f
            hasDaggerAlif -> 1.05f
            hasShaddah -> 0.98f
            hasFathah || hasOtherUpper -> 0.96f
            hasSukun -> 0.92f
            else -> 0.73f
        }
        isLowDotted -> when {
            hasShaddah && hasDaggerAlif -> 1.22f
            hasShaddah && hasAnyUpperVowel -> 1.14f
            hasMaddah -> 1.12f
            hasDammah -> 1.04f
            hasDaggerAlif -> 1.00f
            hasShaddah -> 0.92f
            hasFathah || hasOtherUpper -> 0.90f
            hasSukun -> 0.86f
            else -> 0.60f
        }
        isMediumPlain -> when {
            hasShaddah && hasDaggerAlif -> 1.16f
            hasShaddah && hasAnyUpperVowel -> 1.08f
            hasMaddah -> 1.06f
            hasDammah -> 0.98f
            hasDaggerAlif -> 0.96f
            hasShaddah -> 0.84f
            hasFathah || hasOtherUpper -> 0.84f
            hasSukun -> 0.78f
            else -> 0.52f
        }
        else -> when {
            hasShaddah && hasDaggerAlif -> 1.14f
            hasShaddah && hasAnyUpperVowel -> 1.04f
            hasMaddah -> 1.04f
            hasDaggerAlif -> 0.92f
            hasDammah -> 0.88f
            hasShaddah -> 0.78f
            hasFathah || hasOtherUpper -> 0.76f
            hasSukun -> 0.72f
            else -> 0.38f
        }
    }

    // Naskh vertical stacking lift when a connecting non-tall letter sits above ج / ح / خ
    // (e.g. تَجْعَلُوْا, يَخْدَعُوْنَ, تِجَارَةً, نِحْلَةً, مَحِلَّهٗ), stacked م + م (وَمِمَّا),
    // or tall hooked tooth prefixes before س / ش (بِسْمِ)
    val isTall = isAlif || isLam || isKaf || isTaZa
    if (!isTall && nextBase != null) {
        val isJeemGroup = nextBase == '\u062C' || nextBase == '\u062D' || nextBase == '\u062E'
        val isToothPrefix = base == '\u0628' || base == '\u062A' || base == '\u062B' || base == '\u0646' || base == '\u064A'
        val isConnectingNonTall = isToothPrefix || isHighDotted || isLowDotted || isMediumPlain ||
            base == '\u0645' || base == '\u0633'
        val isRightJoinOnly = base == '\u062F' || base == '\u0630' || base == '\u0631' || base == '\u0632' ||
            base == '\u0648' || base == '\u0624' || base == '\u0629' || base == '\u0649' || base == '\u0621'
        if (isJeemGroup && isConnectingNonTall && !isRightJoinOnly) {
            est += 0.24f
            if (base == '\u064A') {
                est = maxOf(est, if (hasDammah) 1.12f else if (hasFathah) 1.00f else est)
            }
        } else if (base == '\u0645' && nextBase == '\u0645') {
            est = maxOf(est + 0.24f, 0.86f)
        } else if ((nextBase == '\u0633' || nextBase == '\u0634') && isToothPrefix) {
            est += 0.16f
        } else if (nextBase == '\u064A' && isToothPrefix && !hasAnyUpperVowel && !hasShaddah) {
            est += 0.12f
        }
    }

    // Iqlab small high mim (`ۢ` U+06E2) sits high above the letter's dots/harakah (e.g. تُنْۢبِتُ)
    if (hasIqlabMim) {
        est = maxOf(est, 1.30f)
    }

    return est
}

private fun isArabicCombiningMark(ch: Char): Boolean {
    val code = ch.code
    return (code in 0x064B..0x065F) ||
        code == 0x0670 ||
        (code in 0x06D6..0x06ED)
}

/**
 * Lightweight, non-snapshot coordinate registry populated by visible [GuidedWordCell]s
 * ONLY while the Beat Pacer is active. Read directly inside the root overlay [Canvas]
 * so 60fps animation causes zero LazyColumn recompositions.
 */
internal class PacerAnchorRegistry {
    private val anchors = HashMap<String, PacerWordAnchor>()

    fun register(anchor: PacerWordAnchor) {
        anchors[anchor.wordKey] = anchor
    }

    fun unregister(wordKey: String) {
        anchors.remove(wordKey)
    }

    fun clear() {
        anchors.clear()
    }

    fun resolveBaselineY(wordKey: String): Float? {
        val anchor = anchors[wordKey] ?: return null
        return anchor.rootTopLeft.y + (anchor.textOffset.y + anchor.textLayoutResult.firstBaseline) * anchor.scale
    }

    fun resolvePoint(
        wordKey: String,
        displayCharIndex: Int,
        dotRadiusPx: Float = 0f,
        clearanceAboveGlyphPx: Float = 0f,
    ): Offset? {
        val anchor = anchors[wordKey] ?: return null
        val text = anchor.textLayoutResult.layoutInput.text
        val textLen = text.length
        if (textLen <= 0) return null
        val mapped = if (anchor.ghostInsertPos in 0..displayCharIndex) {
            displayCharIndex + 1
        } else {
            displayCharIndex
        }
        val clamped = mapped.coerceIn(0, textLen - 1)
        val box = runCatching { anchor.textLayoutResult.getBoundingBox(clamped) }.getOrNull()
            ?: return null
        val scale = anchor.scale
        val centerX = (box.left + box.right) * 0.5f
        val clusterTopEm = estimateClusterTopEm(text, clamped)
        val glyphTopY = (anchor.textLayoutResult.firstBaseline - anchor.fontSizePx * clusterTopEm) * scale
        // Position the dot center so its bottom edge rests right at (glyphTopY - clearanceAboveGlyphPx)
        val restCenterY = glyphTopY - clearanceAboveGlyphPx - dotRadiusPx
        return Offset(
            x = anchor.rootTopLeft.x + (anchor.textOffset.x + centerX) * scale,
            y = anchor.rootTopLeft.y + anchor.textOffset.y * scale + restCenterY,
        )
    }
}

internal val LocalPacerAnchorRegistry = staticCompositionLocalOf<PacerAnchorRegistry?> { null }

internal fun pacerBeatColor(
    kind: PacerBeatKind,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode = GuidedColorVisionMode.DEFAULT,
): Color {
    val palette = colorVisionMode.palette(isDark)
    return when (kind) {
        PacerBeatKind.SYLLABLE -> if (isDark) Color(0xFFD6D3D1) else Color(0xFF44403C)
        PacerBeatKind.GHUNNAH -> Color(palette.ghunnahArgb)
        PacerBeatKind.QALQALAH -> Color(palette.qalqalahArgb)
        PacerBeatKind.MADD_6,
        PacerBeatKind.MADD_4,
        PacerBeatKind.MADD_2 -> Color(palette.madd6Argb)
        PacerBeatKind.STOP_PAUSE,
        PacerBeatKind.SAKTAH_PAUSE -> Color(palette.pauseArgb)
    }
}

internal fun formatPacerDigits(value: Int, useLatinDigits: Boolean): String {
    val raw = value.toString()
    if (useLatinDigits) return raw
    return buildString(raw.length) {
        for (ch in raw) {
            if (ch in '0'..'9') {
                append('\u0660' + (ch - '0'))
            } else {
                append(ch)
            }
        }
    }
}

@Composable
internal fun pacerStepLabel(step: PacerStep?, useLatinDigits: Boolean): String {
    if (step == null) return stringResource(Res.string.guided_pacer_title)
    return when (step.kind) {
        PacerBeatKind.GHUNNAH -> stringResource(
            Res.string.guided_pacer_beat_ghunnah,
            formatPacerDigits(2, useLatinDigits),
        )
        PacerBeatKind.MADD_2 -> stringResource(
            Res.string.guided_pacer_beat_madd,
            formatPacerDigits(2, useLatinDigits),
        )
        PacerBeatKind.MADD_4 -> stringResource(
            Res.string.guided_pacer_beat_madd,
            formatPacerDigits(4, useLatinDigits),
        )
        PacerBeatKind.MADD_6 -> stringResource(
            Res.string.guided_pacer_beat_madd,
            formatPacerDigits(6, useLatinDigits),
        )
        PacerBeatKind.QALQALAH -> stringResource(Res.string.guided_pacer_beat_qalqalah)
        PacerBeatKind.STOP_PAUSE -> stringResource(Res.string.guided_pacer_beat_stop)
        PacerBeatKind.SAKTAH_PAUSE -> stringResource(Res.string.guided_pacer_beat_saktah)
        PacerBeatKind.SYLLABLE -> "${formatPacerDigits(step.surahNo, useLatinDigits)}:${formatPacerDigits(step.ayahNo, useLatinDigits)}"
    }
}

/**
 * Custom crisp vector icon representing the bouncing-dot beat pacer (dot arcing over rhythm wave).
 */
@Composable
fun BeatPacerIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = 1.6.dp.toPx()

        // Subtle baseline wave representing flowing recitation
        val wave = Path().apply {
            moveTo(w * 0.10f, h * 0.76f)
            cubicTo(w * 0.30f, h * 0.50f, w * 0.44f, h * 0.92f, w * 0.62f, h * 0.64f)
            cubicTo(w * 0.72f, h * 0.48f, w * 0.82f, h * 0.68f, w * 0.92f, h * 0.76f)
        }
        drawPath(
            path = wave,
            color = tint.copy(alpha = 0.72f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round),
        )

        // Two smaller trailing trail dots + main bouncing dot at peak
        drawCircle(
            color = tint.copy(alpha = 0.32f),
            radius = w * 0.075f,
            center = Offset(w * 0.80f, h * 0.38f),
        )
        drawCircle(
            color = tint.copy(alpha = 0.56f),
            radius = w * 0.095f,
            center = Offset(w * 0.60f, h * 0.27f),
        )
        drawCircle(
            color = tint,
            radius = w * 0.145f,
            center = Offset(w * 0.36f, h * 0.25f),
        )
    }
}

/**
 * True parabolic gravity arc: constant downward acceleration (`y = 4t(1 - t)`).
 * Launches crisply off each beat, lingers briefly at the apex, and accelerates into
 * a sharp, rhythmically predictable landing on the next beat.
 */
internal fun gravityBounceArc(t: Float): Float {
    val clamped = t.coerceIn(0f, 1f)
    return 4f * clamped * (1f - clamped)
}

/**
 * Smooth cubic Hermite ease-in-out (`3t² - 2t³`) for graceful line-wrap and loop-return glides.
 */
internal fun smoothStep01(t: Float): Float {
    val c = t.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

/**
 * Continuous parabolic gravity hop from [from] to [to] over normalized [t] in `0..1`.
 * Guaranteed C⁰ continuous (`from` at `t = 0`, `to` at `t = 1`) with zero abrupt drops or teleports,
 * both across same-line words and across RTL line wraps / single-chunk loop returns.
 */
internal fun computeParabolicHopOffset(
    from: Offset,
    to: Offset,
    t: Float,
    sameLine: Boolean,
    baseHopPx: Float,
    extraHorizontalHopCapPx: Float,
    wrapArcPx: Float,
): Offset {
    val clamped = t.coerceIn(0f, 1f)
    val arc = gravityBounceArc(clamped)
    return if (sameLine) {
        val dx = abs(to.x - from.x)
        val hopHeight = baseHopPx + (dx * 0.06f).coerceIn(0f, extraHorizontalHopCapPx)
        Offset(
            x = from.x + (to.x - from.x) * clamped,
            y = from.y + (to.y - from.y) * clamped - hopHeight * arc,
        )
    } else {
        val ease = smoothStep01(clamped)
        Offset(
            x = from.x + (to.x - from.x) * ease,
            y = from.y + (to.y - from.y) * ease - wrapArcPx * arc,
        )
    }
}

/**
 * Computes the anchor point for beat index [beatIdx] (0..[bounces]-1) inside a multi-beat Madd or
 * Ghunnah step. Beat 0 starts at [start] and the final beat launches from [end].
 */
internal fun computeHoldBeatAnchor(
    start: Offset,
    end: Offset,
    beatIdx: Int,
    bounces: Int,
): Offset {
    val denom = (bounces - 1).coerceAtLeast(1).toFloat()
    val frac = (beatIdx.coerceIn(0, bounces - 1)).toFloat() / denom
    return Offset(
        x = start.x + (end.x - start.x) * frac,
        y = start.y + (end.y - start.y) * frac,
    )
}

/**
 * Subtle impact squash right after beat contact (t in 0..0.14) so the bouncing dot
 * feels physical and tactile without distracting from the Arabic text.
 */
internal fun impactSquashScale(t: Float): Pair<Float, Float> {
    val clamped = t.coerceIn(0f, 1f)
    val squashWindow = 0.14f
    if (clamped >= squashWindow) return 1f to 1f
    val decay = 1f - (clamped / squashWindow)
    val intensity = decay * decay * 0.13f
    return (1f + intensity) to (1f - intensity)
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawBouncingDot(
    center: Offset,
    radius: Float,
    scaleX: Float,
    scaleY: Float,
    color: Color,
    isDark: Boolean,
    strokeWidthPx: Float,
) {
    val rx = radius * scaleX
    val ry = radius * scaleY
    val haloRx = rx * 1.55f
    val haloRy = ry * 1.55f
    // Anchor bottom slightly on squash so it looks compressed against the beat rail
    val squashShiftY = radius - ry
    val c = Offset(center.x, center.y + squashShiftY)

    drawOval(
        color = color.copy(alpha = if (isDark) 0.34f else 0.24f),
        topLeft = Offset(c.x - haloRx, c.y - haloRy),
        size = Size(haloRx * 2f, haloRy * 2f),
    )
    drawOval(
        color = color,
        topLeft = Offset(c.x - rx, c.y - ry),
        size = Size(rx * 2f, ry * 2f),
    )
    drawOval(
        color = if (isDark) Color(0xFF121212).copy(alpha = 0.78f) else Color.White.copy(alpha = 0.90f),
        topLeft = Offset(c.x - rx, c.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = strokeWidthPx),
    )
}

/**
 * Full-screen root overlay canvas that draws the 60fps bouncing dot, beat ripple rings,
 * and numeric beat counter (1..6) for Madd & Ghunnah holds without recomposing the LazyColumn.
 */
@Composable
internal fun GuidedBeatPacerOverlayCanvas(
    timeline: PacerTimeline,
    currentBeatProvider: () -> Float,
    isPlaying: Boolean,
    isLooping: Boolean = false,
    registry: PacerAnchorRegistry,
    containerRootOffsetProvider: () -> Offset,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode,
    useLatinDigits: Boolean,
    arabicFontSp: Float = 28f,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    // Gently scale the bouncing dot & beat counter up to ~1.38x at 300% Arabic so it remains
    // effortless to track for weaker eyesight without feeling oversized at normal sizes.
    val pacerScale = 1f + ((arabicFontSp - 28f) / 56f).coerceIn(0f, 1f) * 0.38f
    val counterSp = (if (useLatinDigits) 10f else 11f) * pacerScale
    val lightCounterStyle = remember(useLatinDigits, counterSp) {
        TextStyle(
            color = Color.White,
            fontSize = counterSp.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = (counterSp * 1.15f).sp,
        )
    }
    val darkCounterStyle = remember(useLatinDigits, counterSp) {
        TextStyle(
            color = Color(0xFF111827),
            fontSize = counterSp.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = (counterSp * 1.15f).sp,
        )
    }
    val lightCounterLayouts = remember(textMeasurer, lightCounterStyle, useLatinDigits) {
        (1..6).associateWith { num ->
            textMeasurer.measure(
                text = formatPacerDigits(num, useLatinDigits),
                style = lightCounterStyle,
            )
        }
    }
    val darkCounterLayouts = remember(textMeasurer, darkCounterStyle, useLatinDigits) {
        (1..6).associateWith { num ->
            textMeasurer.measure(
                text = formatPacerDigits(num, useLatinDigits),
                style = darkCounterStyle,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (timeline.isEmpty) return@Canvas
        val beat = currentBeatProvider()
        val stepIdx = timeline.stepIndexAtBeat(beat)
        if (stepIdx < 0) return@Canvas
        val step = timeline.steps[stepIdx]

        fun dotRadiusFor(kind: PacerBeatKind): Float = when (kind) {
            PacerBeatKind.MADD_2, PacerBeatKind.MADD_4, PacerBeatKind.MADD_6, PacerBeatKind.GHUNNAH -> (8.5f * pacerScale).dp.toPx()
            PacerBeatKind.QALQALAH -> (6.5f * pacerScale).dp.toPx()
            PacerBeatKind.STOP_PAUSE, PacerBeatKind.SAKTAH_PAUSE -> (5f * pacerScale).dp.toPx()
            PacerBeatKind.SYLLABLE -> (5.5f * pacerScale).dp.toPx()
        }

        val dotRadiusPx = dotRadiusFor(step.kind)
        val clearancePx = (3f * pacerScale).dp.toPx()
        val startRoot = registry.resolvePoint(step.wordKey, step.startCharIndex, dotRadiusPx, clearancePx) ?: return@Canvas
        val endRoot = registry.resolvePoint(step.wordKey, step.anchorCharIndex, dotRadiusPx, clearancePx) ?: startRoot
        val containerOffset = containerRootOffsetProvider()

        val startLocal = startRoot - containerOffset
        val endLocal = endRoot - containerOffset

        val stepProgress = ((beat - step.startBeat) / step.beats.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val dotColor = pacerBeatColor(step.kind, isDark, colorVisionMode)
        val lineBreakThresholdPx = 28.dp.toPx()

        // Resolve the exact arrival anchor of the next step (including single-chunk loop wraparound)
        // so EVERY step kind (Syllable, Madd, Ghunnah, Qalqalah, Stop Pause) transitions smoothly
        // with 0px discontinuity instead of teleporting across words, chunks, or line breaks.
        val nextStep = timeline.steps.getOrNull(stepIdx + 1)
            ?: if (isLooping && timeline.steps.size > 1) timeline.steps.first() else null
        val nextRoot = nextStep?.let { next ->
            val nextCharIndex = if (next.kind == PacerBeatKind.STOP_PAUSE || next.kind == PacerBeatKind.SAKTAH_PAUSE) {
                next.anchorCharIndex
            } else {
                next.startCharIndex
            }
            registry.resolvePoint(next.wordKey, nextCharIndex, dotRadiusFor(next.kind), clearancePx)
        }
        val nextLocal = nextRoot?.minus(containerOffset)
        val startBaseY = registry.resolveBaselineY(step.wordKey)
        val nextBaseY = nextStep?.let { registry.resolveBaselineY(it.wordKey) }
        val sameLine = nextLocal != null && if (startBaseY != null && nextBaseY != null) {
            abs(nextBaseY - startBaseY) < lineBreakThresholdPx
        } else {
            abs(nextLocal.y - endLocal.y) < lineBreakThresholdPx * 2f
        }

        when (step.kind) {
            PacerBeatKind.STOP_PAUSE, PacerBeatKind.SAKTAH_PAUSE -> {
                // Soft breathing ring at the end of a phrase / stop, followed by a graceful glide
                // to the start of the next chunk (or back to chunk start when looping) so the dot
                // never teleports across chunk gaps or line breaks.
                val glideStart = 0.68f
                val isGliding = isPlaying && nextLocal != null && stepProgress > glideStart
                val glideT = if (isGliding) {
                    ((stepProgress - glideStart) / (1f - glideStart)).coerceIn(0f, 1f)
                } else {
                    0f
                }
                val dotCenter = if (isGliding && nextLocal != null) {
                    computeParabolicHopOffset(
                        from = endLocal,
                        to = nextLocal,
                        t = glideT,
                        sameLine = sameLine,
                        baseHopPx = 8.dp.toPx(),
                        extraHorizontalHopCapPx = 5.dp.toPx(),
                        wrapArcPx = 12.dp.toPx(),
                    )
                } else {
                    endLocal
                }
                val pulsePhase = (stepProgress / glideStart).coerceIn(0f, 1f)
                val pulse = sin(PI * pulsePhase).toFloat()
                val ringRadius = ((7f + 6f * pulse) * pacerScale).dp.toPx()
                val coreRadius = (5f * pacerScale).dp.toPx()
                val ringFade = if (isPlaying) (1f - pulsePhase * 0.35f) * (1f - glideT) else 0.9f
                val coreFade = if (isPlaying) (0.76f + 0.18f * glideT) else 0.9f

                if (ringFade > 0.02f) {
                    drawCircle(
                        color = dotColor.copy(alpha = 0.24f * ringFade),
                        radius = ringRadius * 1.35f,
                        center = endLocal,
                    )
                    drawCircle(
                        color = dotColor.copy(alpha = 0.85f * ringFade),
                        radius = ringRadius,
                        center = endLocal,
                        style = Stroke(width = 2.dp.toPx()),
                    )
                }
                drawCircle(
                    color = dotColor.copy(alpha = coreFade),
                    radius = coreRadius,
                    center = dotCenter,
                )
            }

            PacerBeatKind.MADD_2, PacerBeatKind.MADD_4, PacerBeatKind.MADD_6, PacerBeatKind.GHUNNAH -> {
                val bounces = step.bounceCount.coerceAtLeast(2)
                val cycle = (stepProgress * bounces).coerceIn(0f, bounces.toFloat())
                val isAtEnd = cycle >= bounces.toFloat()
                val beatIdx = if (isAtEnd) bounces - 1 else floor(cycle).toInt().coerceIn(0, bounces - 1)
                val currentBeatNum = beatIdx + 1
                val subT = if (isAtEnd) 1f else (cycle - beatIdx.toFloat()).coerceIn(0f, 1f)
                val arc = gravityBounceArc(subT)
                val (sx, sy) = if (isPlaying) impactSquashScale(subT) else (1f to 1f)

                val bounceHeightPx = when (step.kind) {
                    PacerBeatKind.MADD_6 -> (12f * pacerScale).dp.toPx()
                    PacerBeatKind.MADD_4 -> (10.5f * pacerScale).dp.toPx()
                    else -> (9f * pacerScale).dp.toPx()
                }
                val launchPos = computeHoldBeatAnchor(startLocal, endLocal, beatIdx, bounces)
                val isFinalBounce = beatIdx == bounces - 1
                val dotCenter = if (!isPlaying) {
                    launchPos
                } else if (isFinalBounce && nextLocal != null) {
                    // Launch off the final hold beat and arc smoothly into the next step's start point
                    computeParabolicHopOffset(
                        from = launchPos,
                        to = nextLocal,
                        t = subT,
                        sameLine = sameLine,
                        baseHopPx = bounceHeightPx,
                        extraHorizontalHopCapPx = 5.dp.toPx(),
                        wrapArcPx = maxOf(bounceHeightPx, 12.dp.toPx()),
                    )
                } else {
                    val landPos = if (isFinalBounce) endLocal else computeHoldBeatAnchor(startLocal, endLocal, beatIdx + 1, bounces)
                    Offset(
                        x = launchPos.x + (landPos.x - launchPos.x) * subT,
                        y = launchPos.y + (landPos.y - launchPos.y) * subT - arc * bounceHeightPx,
                    )
                }
                val dotRadius = (8.5f * pacerScale).dp.toPx()

                // Expanding beat ripple on each harakat count
                if (isPlaying) {
                    val rippleRadius = dotRadius * (1.0f + subT * 1.45f)
                    drawCircle(
                        color = dotColor.copy(alpha = (1f - subT) * 0.42f),
                        radius = rippleRadius,
                        center = launchPos,
                        style = Stroke(width = 1.8.dp.toPx()),
                    )
                }

                drawBouncingDot(
                    center = dotCenter,
                    radius = dotRadius,
                    scaleX = sx,
                    scaleY = sy,
                    color = dotColor,
                    isDark = isDark,
                    strokeWidthPx = 1.3.dp.toPx(),
                )

                // Live beat counter (1..6) inside the dot with automatic high-contrast ink!
                val squashShiftY = dotRadius * (1f - sy)
                val counterMap = if (dotColor.luminance() > 0.45f) darkCounterLayouts else lightCounterLayouts
                counterMap[currentBeatNum]?.let { layout ->
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(
                            x = dotCenter.x - layout.size.width * 0.5f,
                            y = dotCenter.y + squashShiftY - layout.size.height * 0.5f,
                        ),
                    )
                }
            }

            PacerBeatKind.QALQALAH -> {
                val (sx, sy) = if (isPlaying) impactSquashScale(stepProgress) else (1f to 1f)
                val bouncePx = (10f * pacerScale).dp.toPx()
                val dotCenter = if (isPlaying && nextLocal != null) {
                    computeParabolicHopOffset(
                        from = startLocal,
                        to = nextLocal,
                        t = stepProgress,
                        sameLine = sameLine,
                        baseHopPx = bouncePx,
                        extraHorizontalHopCapPx = 4.5.dp.toPx(),
                        wrapArcPx = (12f * pacerScale).dp.toPx(),
                    )
                } else {
                    val arc = if (isPlaying) gravityBounceArc(stepProgress) else 0f
                    Offset(startLocal.x, startLocal.y - arc * bouncePx)
                }
                val dotRadius = (6.5f * pacerScale).dp.toPx()

                if (isPlaying) {
                    drawCircle(
                        color = dotColor.copy(alpha = (1f - stepProgress) * 0.48f),
                        radius = dotRadius * (1.1f + stepProgress * 1.5f),
                        center = startLocal,
                        style = Stroke(width = 1.8.dp.toPx()),
                    )
                }
                drawBouncingDot(
                    center = dotCenter,
                    radius = dotRadius,
                    scaleX = sx,
                    scaleY = sy,
                    color = dotColor,
                    isDark = isDark,
                    strokeWidthPx = 1.2.dp.toPx(),
                )
            }

            PacerBeatKind.SYLLABLE -> {
                val (sx, sy) = if (isPlaying) impactSquashScale(stepProgress) else (1f to 1f)
                val dotCenter = if (nextLocal != null && isPlaying) {
                    computeParabolicHopOffset(
                        from = startLocal,
                        to = nextLocal,
                        t = stepProgress,
                        sameLine = sameLine,
                        baseHopPx = 6.dp.toPx(),
                        extraHorizontalHopCapPx = 4.5.dp.toPx(),
                        wrapArcPx = 11.dp.toPx(),
                    )
                } else {
                    val hopPx = if (isPlaying) 6.5.dp.toPx() * gravityBounceArc(stepProgress) else 0f
                    Offset(startLocal.x, startLocal.y - hopPx)
                }

                val dotRadius = (5.5f * pacerScale).dp.toPx()
                drawBouncingDot(
                    center = dotCenter,
                    radius = dotRadius,
                    scaleX = sx,
                    scaleY = sy,
                    color = dotColor,
                    isDark = isDark,
                    strokeWidthPx = 1.2.dp.toPx(),
                )
            }
        }
    }
}

internal fun formatSpeedMultiplier(speed: Float): String {
    val hundredths = (speed * 100f).roundToInt()
    val whole = hundredths / 100
    val frac = hundredths % 100
    return if (frac % 10 == 0) {
        "$whole.${frac / 10}×"
    } else {
        "$whole.${frac.toString().padStart(2, '0')}×"
    }
}

@Composable
internal fun TickSoundIcon(
    enabled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Speaker cone
        val speaker = Path().apply {
            moveTo(w * 0.14f, h * 0.38f)
            lineTo(w * 0.32f, h * 0.38f)
            lineTo(w * 0.54f, h * 0.20f)
            lineTo(w * 0.54f, h * 0.80f)
            lineTo(w * 0.32f, h * 0.62f)
            lineTo(w * 0.14f, h * 0.62f)
            close()
        }
        drawPath(speaker, color = tint, style = stroke)

        if (enabled) {
            // Sound wave arcs
            val wave1 = Path().apply {
                moveTo(w * 0.67f, h * 0.35f)
                quadraticTo(w * 0.77f, h * 0.50f, w * 0.67f, h * 0.65f)
            }
            val wave2 = Path().apply {
                moveTo(w * 0.78f, h * 0.24f)
                quadraticTo(w * 0.92f, h * 0.50f, w * 0.78f, h * 0.76f)
            }
            drawPath(wave1, color = tint, style = stroke)
            drawPath(wave2, color = tint.copy(alpha = 0.75f), style = stroke)
        } else {
            // Muted slash
            drawLine(
                color = tint.copy(alpha = 0.8f),
                start = Offset(w * 0.66f, h * 0.34f),
                end = Offset(w * 0.90f, h * 0.66f),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tint.copy(alpha = 0.8f),
                start = Offset(w * 0.90f, h * 0.34f),
                end = Offset(w * 0.66f, h * 0.66f),
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
internal fun HapticPulseIcon(
    enabled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 16.dp,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val phoneLeft = w * 0.31f
        val phoneTop = h * 0.16f
        val phoneW = w * 0.38f
        val phoneH = h * 0.68f

        drawRoundRect(
            color = tint,
            topLeft = Offset(phoneLeft, phoneTop),
            size = Size(phoneW, phoneH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.2.dp.toPx(), 2.2.dp.toPx()),
            style = stroke,
        )

        if (enabled) {
            val leftWave = Path().apply {
                moveTo(w * 0.18f, h * 0.30f)
                quadraticTo(w * 0.08f, h * 0.50f, w * 0.18f, h * 0.70f)
            }
            val rightWave = Path().apply {
                moveTo(w * 0.82f, h * 0.30f)
                quadraticTo(w * 0.92f, h * 0.50f, w * 0.82f, h * 0.70f)
            }
            drawPath(leftWave, color = tint, style = stroke)
            drawPath(rightWave, color = tint, style = stroke)
        } else {
            drawLine(
                color = tint.copy(alpha = 0.75f),
                start = Offset(w * 0.16f, h * 0.84f),
                end = Offset(w * 0.84f, h * 0.16f),
                strokeWidth = 1.4.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/**
 * Floating Full-Surah Beat Pacer control dock at the bottom of the Guided Reader.
 */
@Composable
internal fun GuidedSurahPacerBar(
    isPlaying: Boolean,
    speed: Float,
    tickSoundEnabled: Boolean,
    hapticEnabled: Boolean = false,
    supportsHaptics: Boolean = false,
    syncWithAudio: Boolean = false,
    showTranslit: Boolean,
    showTranslation: Boolean,
    activeTranslitRaw: String?,
    activeTranslationText: String?,
    currentStep: PacerStep?,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode,
    useLatinDigits: Boolean,
    onTogglePlay: () -> Unit,
    onPrevChunk: () -> Unit,
    onNextChunk: () -> Unit,
    onPreviewSpeed: (Float) -> Unit,
    onCommitSpeed: (Float) -> Unit,
    onToggleTickSound: () -> Unit,
    onToggleHaptic: () -> Unit = {},
    onToggleSyncWithAudio: () -> Unit = {},
    onToggleShowTranslit: () -> Unit,
    onToggleShowTranslation: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColor = currentStep?.let {
        pacerBeatColor(it.kind, isDark, colorVisionMode)
    } ?: if (isDark) Color(0xFFD6D3D1) else Color(0xFF44403C)
    var sliderValue by remember(speed) { mutableFloatStateOf(speed) }

    val hasLiveTranslit = showTranslit && !activeTranslitRaw.isNullOrBlank()
    val hasLiveTranslation = showTranslation && !activeTranslationText.isNullOrBlank()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isDark) colorScheme.surfaceContainerHigh else Color.White,
        border = BorderStroke(1.dp, colorScheme.outlineVariant.alpha(if (isDark) 0.55f else 0.75f)),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Optional live phrase Transliteration & Meaning strip synced to the active paced chunk
            if (hasLiveTranslit || hasLiveTranslation) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colorScheme.surfaceContainerHighest.alpha(0.55f))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    if (hasLiveTranslit && activeTranslitRaw != null) {
                        val colors = colorScheme
                        val qalqalahTint = Color(colorVisionMode.palette(isDark).qalqalahArgb)
                        val formattedTranslit = remember(activeTranslitRaw, qalqalahTint, colors) {
                            buildTranslationAnnotatedString(
                                text = activeTranslitRaw,
                                slug = TranslUtils.TRANSL_SLUG_ID_TRANSLITERATION,
                                colorScheme = colors,
                                actions = null,
                                qalqalahColor = qalqalahTint,
                            )
                        }
                        Text(
                            text = formattedTranslit,
                            style = typography.bodyMedium,
                            color = colorScheme.onSurface,
                        )
                    }
                    if (hasLiveTranslation && activeTranslationText != null) {
                        Text(
                            text = "\"$activeTranslationText\"",
                            style = typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.secondary,
                        )
                    }
                }
            }

            // Row 1: Live beat badge + Transport controls + Tick sound toggle + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = statusColor.alpha(if (isDark) 0.20f else 0.12f),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(statusColor),
                        )
                        Text(
                            text = if (syncWithAudio && (currentStep == null || currentStep.kind == PacerBeatKind.SYLLABLE)) {
                                stringResource(Res.string.guided_pacer_sync_qari_active)
                            } else {
                                pacerStepLabel(currentStep, useLatinDigits)
                            },
                            style = typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor,
                            maxLines = 1,
                        )
                    }
                }

                if (!syncWithAudio) {
                    val tickDesc = stringResource(
                        if (tickSoundEnabled) Res.string.guided_pacer_tick_sound_on
                        else Res.string.guided_pacer_tick_sound_off
                    )
                    IconButton(
                        onClick = onToggleTickSound,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (tickSoundEnabled) colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .semantics { contentDescription = tickDesc },
                    ) {
                        TickSoundIcon(
                            enabled = tickSoundEnabled,
                            tint = if (tickSoundEnabled) colorScheme.primary else colorScheme.onSurfaceVariant,
                            size = 17.dp,
                        )
                    }
                }

                if (supportsHaptics) {
                    val hapticDesc = stringResource(
                        if (hapticEnabled) Res.string.guided_pacer_haptic_on
                        else Res.string.guided_pacer_haptic_off
                    )
                    IconButton(
                        onClick = onToggleHaptic,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                if (hapticEnabled) colorScheme.primaryContainer
                                else Color.Transparent
                            )
                            .semantics { contentDescription = hapticDesc },
                    ) {
                        HapticPulseIcon(
                            enabled = hapticEnabled,
                            tint = if (hapticEnabled) colorScheme.primary else colorScheme.onSurfaceVariant,
                            size = 17.dp,
                        )
                    }
                }

                // Prev phrase (RTL: right chevron goes earlier/rightward in Arabic)
                IconButton(
                    onClick = onPrevChunk,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_chevron_right),
                        contentDescription = stringResource(Res.string.guided_pacer_prev_chunk),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }

                // Play / Pause main button
                Surface(
                    shape = CircleShape,
                    color = colorScheme.primary,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onTogglePlay),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(
                                if (isPlaying) Res.drawable.ic_pause else Res.drawable.ic_play
                            ),
                            contentDescription = stringResource(
                                if (isPlaying) Res.string.guided_pacer_pause else Res.string.guided_pacer_play
                            ),
                            tint = colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // Next phrase (RTL: left chevron goes forward/leftward in Arabic)
                IconButton(
                    onClick = onNextChunk,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_chevron_left),
                        contentDescription = stringResource(Res.string.guided_pacer_next_chunk),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.dr_icon_close),
                        contentDescription = stringResource(Res.string.guided_pacer_close),
                        tint = colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            // Row 2: Fine Speed Slider with clear Speed label & multiplier (0.5× – 1.6×)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(Res.string.guided_pacer_speed_label),
                    style = typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                )
                Slider(
                    value = sliderValue,
                    onValueChange = { raw ->
                        val snapped = (kotlin.math.round(raw / PacerTempoPreset.SPEED_STEP) * PacerTempoPreset.SPEED_STEP)
                            .coerceIn(PacerTempoPreset.MIN_SPEED, PacerTempoPreset.MAX_SPEED)
                        sliderValue = snapped
                        onPreviewSpeed(snapped)
                    },
                    onValueChangeFinished = {
                        onCommitSpeed(sliderValue)
                    },
                    valueRange = PacerTempoPreset.MIN_SPEED..PacerTempoPreset.MAX_SPEED,
                    steps = 21,
                    modifier = Modifier
                        .weight(1f)
                        .height(26.dp),
                )
                Text(
                    text = formatSpeedMultiplier(sliderValue),
                    style = typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.primary,
                    modifier = Modifier.width(42.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
            }

            HorizontalDivider(color = colorScheme.outlineVariant.alpha(0.35f), thickness = 0.5.dp)

            // Row 3: Classical speed presets (Slow·Tahqiq / Normal·Tadwir / Fast·Hadr) + Translit / Meaning toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                PacerTempoPreset.entries.forEach { preset ->
                    val selected = abs(sliderValue - preset.speed) < 0.03f
                    val primaryLabel = when (preset) {
                        PacerTempoPreset.TAHQIQ -> stringResource(Res.string.guided_pacer_tempo_slow)
                        PacerTempoPreset.TADWIR -> stringResource(Res.string.guided_pacer_tempo_normal)
                        PacerTempoPreset.HADR -> stringResource(Res.string.guided_pacer_tempo_fast)
                    }
                    val termLabel = when (preset) {
                        PacerTempoPreset.TAHQIQ -> stringResource(Res.string.guided_pacer_tempo_slow_term)
                        PacerTempoPreset.TADWIR -> stringResource(Res.string.guided_pacer_tempo_normal_term)
                        PacerTempoPreset.HADR -> stringResource(Res.string.guided_pacer_tempo_fast_term)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) {
                            colorScheme.primaryContainer
                        } else {
                            colorScheme.surfaceContainerHighest.alpha(0.60f)
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                sliderValue = preset.speed
                                onPreviewSpeed(preset.speed)
                                onCommitSpeed(preset.speed)
                            },
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = primaryLabel,
                                style = typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                                maxLines = 1,
                            )
                            Text(
                                text = termLabel,
                                fontSize = 9.sp,
                                lineHeight = 10.sp,
                                color = if (selected) {
                                    colorScheme.onPrimaryContainer.alpha(0.80f)
                                } else {
                                    colorScheme.onSurfaceVariant.alpha(0.75f)
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // Toggle Audio-Synced Pacer ("Follow the Qari")
                val syncDesc = stringResource(Res.string.guided_pacer_sync_qari_desc)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (syncWithAudio) colorScheme.primary else colorScheme.surfaceContainerHighest.alpha(0.55f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleSyncWithAudio)
                        .semantics { contentDescription = syncDesc },
                ) {
                    Text(
                        text = stringResource(Res.string.guided_pacer_sync_qari),
                        style = typography.labelSmall,
                        fontWeight = if (syncWithAudio) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (syncWithAudio) colorScheme.onPrimary else colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        maxLines = 1,
                    )
                }

                // Toggle live transliteration in Pacer box
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (showTranslit) colorScheme.secondaryContainer else colorScheme.surfaceContainerHighest.alpha(0.55f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleShowTranslit),
                ) {
                    Text(
                        text = stringResource(Res.string.guided_pacer_show_translit),
                        style = typography.labelSmall,
                        fontWeight = if (showTranslit) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (showTranslit) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        maxLines = 1,
                    )
                }

                // Toggle live translation/meaning in Pacer box
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (showTranslation) colorScheme.secondaryContainer else colorScheme.surfaceContainerHighest.alpha(0.55f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onToggleShowTranslation),
                ) {
                    Text(
                        text = stringResource(Res.string.guided_pacer_show_translation),
                        style = typography.labelSmall,
                        fontWeight = if (showTranslation) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (showTranslation) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Compact inline practice-pacer strip shown inside the Focus Info Box when looping a single chunk.
 */
@Composable
internal fun ChunkPracticePacerStrip(
    speed: Float,
    tickSoundEnabled: Boolean,
    hapticEnabled: Boolean = false,
    supportsHaptics: Boolean = false,
    currentStep: PacerStep?,
    echoPhase: EchoPracticePhase? = null,
    isDark: Boolean,
    colorVisionMode: GuidedColorVisionMode,
    useLatinDigits: Boolean,
    onSetSpeed: (Float) -> Unit,
    onToggleTickSound: () -> Unit,
    onToggleHaptic: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val statusColor = when {
        echoPhase == EchoPracticePhase.LISTEN -> colorScheme.primary
        currentStep != null -> pacerBeatColor(currentStep.kind, isDark, colorVisionMode)
        else -> if (isDark) Color(0xFFD6D3D1) else Color(0xFF44403C)
    }
    val tickDesc = stringResource(
        if (tickSoundEnabled) Res.string.guided_pacer_tick_sound_on
        else Res.string.guided_pacer_tick_sound_off
    )
    val stripLabel = when (echoPhase) {
        EchoPracticePhase.LISTEN -> stringResource(Res.string.guided_echo_phase_listen)
        EchoPracticePhase.YOUR_TURN -> {
            if (currentStep != null && currentStep.kind != PacerBeatKind.SYLLABLE) {
                "${stringResource(Res.string.guided_echo_phase_your_turn)} · ${pacerStepLabel(currentStep, useLatinDigits)}"
            } else {
                stringResource(Res.string.guided_echo_phase_your_turn)
            }
        }
        null -> if (currentStep != null && currentStep.kind != PacerBeatKind.SYLLABLE) {
            pacerStepLabel(currentStep, useLatinDigits)
        } else {
            stringResource(Res.string.guided_pacer_looping)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(statusColor.alpha(if (isDark) 0.16f else 0.10f))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(statusColor),
        )
        Text(
            text = stripLabel,
            style = typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = statusColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (tickSoundEnabled) colorScheme.primaryContainer else Color.Transparent)
                .clickable(onClick = onToggleTickSound)
                .semantics { contentDescription = tickDesc },
        ) {
            TickSoundIcon(
                enabled = tickSoundEnabled,
                tint = if (tickSoundEnabled) colorScheme.primary else colorScheme.onSurfaceVariant,
                size = 14.dp,
            )
        }
        if (supportsHaptics) {
            val hapticDesc = stringResource(
                if (hapticEnabled) Res.string.guided_pacer_haptic_on
                else Res.string.guided_pacer_haptic_off
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (hapticEnabled) colorScheme.primaryContainer else Color.Transparent)
                    .clickable(onClick = onToggleHaptic)
                    .semantics { contentDescription = hapticDesc },
            ) {
                HapticPulseIcon(
                    enabled = hapticEnabled,
                    tint = if (hapticEnabled) colorScheme.primary else colorScheme.onSurfaceVariant,
                    size = 14.dp,
                )
            }
        }
        PacerSpeedMiniStepper(
            speed = speed,
            onSetSpeed = onSetSpeed,
        )
    }
}

@Composable
private fun PacerSpeedMiniStepper(
    speed: Float,
    onSetSpeed: (Float) -> Unit,
) {
    val slowerDesc = stringResource(Res.string.guided_pacer_slower)
    val fasterDesc = stringResource(Res.string.guided_pacer_faster)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable(
                    onClickLabel = slowerDesc,
                    onClick = {
                        onSetSpeed((speed - PacerTempoPreset.SPEED_STEP).coerceIn(PacerTempoPreset.MIN_SPEED, PacerTempoPreset.MAX_SPEED))
                    },
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "−",
                    style = typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                )
            }
        }

        Text(
            text = formatSpeedMultiplier(speed),
            style = typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.width(38.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 1,
        )

        Surface(
            shape = CircleShape,
            color = colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable(
                    onClickLabel = fasterDesc,
                    onClick = {
                        onSetSpeed((speed + PacerTempoPreset.SPEED_STEP).coerceIn(PacerTempoPreset.MIN_SPEED, PacerTempoPreset.MAX_SPEED))
                    },
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "+",
                    style = typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface,
                )
            }
        }
    }
}
