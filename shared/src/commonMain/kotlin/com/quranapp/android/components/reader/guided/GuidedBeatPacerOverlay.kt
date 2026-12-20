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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.shapes
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quranapp.android.generated.resources.Res
import com.quranapp.android.generated.resources.dr_icon_chevron_left
import com.quranapp.android.generated.resources.dr_icon_chevron_right
import com.quranapp.android.generated.resources.dr_icon_close
import com.quranapp.android.generated.resources.guided_pacer_beat_ghunnah
import com.quranapp.android.generated.resources.guided_pacer_beat_madd
import com.quranapp.android.generated.resources.guided_pacer_beat_qalqalah
import com.quranapp.android.generated.resources.guided_pacer_beat_saktah
import com.quranapp.android.generated.resources.guided_pacer_beat_stop
import com.quranapp.android.generated.resources.guided_pacer_bpm
import com.quranapp.android.generated.resources.guided_pacer_close
import com.quranapp.android.generated.resources.guided_pacer_faster
import com.quranapp.android.generated.resources.guided_pacer_looping
import com.quranapp.android.generated.resources.guided_pacer_next_chunk
import com.quranapp.android.generated.resources.guided_pacer_pause
import com.quranapp.android.generated.resources.guided_pacer_play
import com.quranapp.android.generated.resources.guided_pacer_prev_chunk
import com.quranapp.android.generated.resources.guided_pacer_slower
import com.quranapp.android.generated.resources.guided_pacer_tempo_slow
import com.quranapp.android.generated.resources.guided_pacer_tempo_steady
import com.quranapp.android.generated.resources.guided_pacer_tempo_tartil
import com.quranapp.android.generated.resources.guided_pacer_title
import com.quranapp.android.generated.resources.ic_pause
import com.quranapp.android.generated.resources.ic_play
import com.quranapp.android.reader.guided.PacerBeatKind
import com.quranapp.android.reader.guided.PacerStep
import com.quranapp.android.reader.guided.PacerTempoPreset
import com.quranapp.android.reader.guided.PacerTimeline
import com.quranapp.android.theme.alpha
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
)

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

    fun resolvePoint(
        wordKey: String,
        displayCharIndex: Int,
        clearanceAboveTextPx: Float = 0f,
    ): Offset? {
        val anchor = anchors[wordKey] ?: return null
        val textLen = anchor.textLayoutResult.layoutInput.text.length
        if (textLen <= 0) return null
        val mapped = if (anchor.ghostInsertPos in 0..displayCharIndex) {
            displayCharIndex + 1
        } else {
            displayCharIndex
        }
        val clamped = mapped.coerceIn(0, textLen - 1)
        val box = runCatching { anchor.textLayoutResult.getBoundingBox(clamped) }.getOrNull()
            ?: return null
        val centerX = (box.left + box.right) * 0.5f
        // Always anchor strictly above both the Text box top (0f) and tall LPMQ ascenders/diacritics
        // (baseline - 1.32 * fontSize) so the bouncing dot never collides with Arabic glyphs or Madd waves.
        val safeTopY = minOf(0f, anchor.textLayoutResult.firstBaseline - anchor.fontSizePx * 1.32f)
        val railY = safeTopY - clearanceAboveTextPx
        return Offset(
            x = anchor.rootTopLeft.x + anchor.textOffset.x + centerX,
            y = anchor.rootTopLeft.y + anchor.textOffset.y + railY,
        )
    }
}

internal val LocalPacerAnchorRegistry = staticCompositionLocalOf<PacerAnchorRegistry?> { null }

internal fun pacerBeatColor(
    kind: PacerBeatKind,
    isDark: Boolean,
    primaryColor: Color,
): Color = when (kind) {
    PacerBeatKind.SYLLABLE -> primaryColor
    PacerBeatKind.GHUNNAH -> if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
    PacerBeatKind.QALQALAH -> if (isDark) Color(0xFF34D399) else Color(0xFF0D9488)
    PacerBeatKind.MADD_6 -> if (isDark) Color(0xFFA78BFA) else Color(0xFF7C3AED)
    PacerBeatKind.MADD_4 -> if (isDark) Color(0xFFFB923C) else Color(0xFFEA580C)
    PacerBeatKind.MADD_2 -> if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
    PacerBeatKind.STOP_PAUSE -> if (isDark) Color(0xFFF87171) else Color(0xFFDC2626)
    PacerBeatKind.SAKTAH_PAUSE -> if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706)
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
 * Full-screen root overlay canvas that draws the 60fps bouncing dot, beat ripple rings,
 * and numeric beat counter (1..6) for Madd & Ghunnah holds without recomposing the LazyColumn.
 */
@Composable
internal fun GuidedBeatPacerOverlayCanvas(
    timeline: PacerTimeline,
    currentBeatProvider: () -> Float,
    isPlaying: Boolean,
    registry: PacerAnchorRegistry,
    containerRootOffsetProvider: () -> Offset,
    isDark: Boolean,
    primaryColor: Color,
    useLatinDigits: Boolean,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val counterStyle = remember(useLatinDigits) {
        TextStyle(
            color = Color.White,
            fontSize = if (useLatinDigits) 10.sp else 11.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 12.sp,
        )
    }
    val counterLayouts = remember(textMeasurer, counterStyle, useLatinDigits) {
        (1..6).associateWith { num ->
            textMeasurer.measure(
                text = formatPacerDigits(num, useLatinDigits),
                style = counterStyle,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (timeline.isEmpty) return@Canvas
        val beat = currentBeatProvider()
        val stepIdx = timeline.stepIndexAtBeat(beat)
        if (stepIdx < 0) return@Canvas
        val step = timeline.steps[stepIdx]

        val clearancePx = 7.dp.toPx()
        val startRoot = registry.resolvePoint(step.wordKey, step.startCharIndex, clearancePx) ?: return@Canvas
        val endRoot = registry.resolvePoint(step.wordKey, step.anchorCharIndex, clearancePx) ?: startRoot
        val containerOffset = containerRootOffsetProvider()

        val startLocal = startRoot - containerOffset
        val endLocal = endRoot - containerOffset

        val stepProgress = ((beat - step.startBeat) / step.beats.coerceAtLeast(0.01f)).coerceIn(0f, 1f)
        val dotColor = pacerBeatColor(step.kind, isDark, primaryColor)

        val lineBreakThresholdPx = 28.dp.toPx()

        when (step.kind) {
            PacerBeatKind.STOP_PAUSE, PacerBeatKind.SAKTAH_PAUSE -> {
                // Soft breathing ring at the end of a phrase / stop
                val pulse = sin(PI * stepProgress).toFloat()
                val ringRadius = (7.dp + (6.dp * pulse)).toPx()
                val coreRadius = 5.dp.toPx()
                val fadeAlpha = if (isPlaying) (1f - stepProgress * 0.45f) else 0.9f

                drawCircle(
                    color = dotColor.copy(alpha = 0.24f * fadeAlpha),
                    radius = ringRadius * 1.35f,
                    center = endLocal,
                )
                drawCircle(
                    color = dotColor.copy(alpha = 0.85f * fadeAlpha),
                    radius = ringRadius,
                    center = endLocal,
                    style = Stroke(width = 2.dp.toPx()),
                )
                drawCircle(
                    color = dotColor.copy(alpha = 0.72f * fadeAlpha),
                    radius = coreRadius,
                    center = endLocal,
                )
            }

            PacerBeatKind.MADD_2, PacerBeatKind.MADD_4, PacerBeatKind.MADD_6, PacerBeatKind.GHUNNAH -> {
                val bounces = step.bounceCount.coerceAtLeast(2)
                val cycle = stepProgress * bounces
                val currentBeatNum = (floor(cycle).toInt().coerceIn(0, bounces - 1)) + 1
                val subT = (cycle - floor(cycle)).coerceIn(0f, 1f)
                val arc = sin(PI * subT).toFloat()

                val bounceHeightPx = when (step.kind) {
                    PacerBeatKind.MADD_6 -> 11.dp.toPx()
                    PacerBeatKind.MADD_4 -> 9.5.dp.toPx()
                    else -> 8.dp.toPx()
                }
                val basePos = Offset(
                    x = startLocal.x + (endLocal.x - startLocal.x) * stepProgress,
                    y = startLocal.y + (endLocal.y - startLocal.y) * stepProgress,
                )
                val dotCenter = Offset(basePos.x, basePos.y - arc * bounceHeightPx)
                val dotRadius = 8.5.dp.toPx()

                // Expanding beat ripple on each harakat count
                if (isPlaying) {
                    val rippleRadius = dotRadius * (1.0f + subT * 1.45f)
                    drawCircle(
                        color = dotColor.copy(alpha = (1f - subT) * 0.42f),
                        radius = rippleRadius,
                        center = basePos,
                        style = Stroke(width = 1.8.dp.toPx()),
                    )
                }

                // Soft outer halo
                drawCircle(
                    color = dotColor.copy(alpha = 0.24f),
                    radius = dotRadius * 1.48f,
                    center = dotCenter,
                )
                // Main crisp colored dot
                drawCircle(
                    color = dotColor,
                    radius = dotRadius,
                    center = dotCenter,
                )
                // White ring for high contrast on both light paper and dark theme
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = dotRadius,
                    center = dotCenter,
                    style = Stroke(width = 1.3.dp.toPx()),
                )

                // Live beat counter (1..6) inside the dot!
                counterLayouts[currentBeatNum]?.let { layout ->
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(
                            x = dotCenter.x - layout.size.width * 0.5f,
                            y = dotCenter.y - layout.size.height * 0.5f,
                        ),
                    )
                }
            }

            PacerBeatKind.QALQALAH -> {
                val arc = sin(PI * stepProgress).toFloat()
                val bouncePx = 8.5.dp.toPx()
                val dotCenter = Offset(startLocal.x, startLocal.y - arc * bouncePx)
                val dotRadius = 6.5.dp.toPx()

                if (isPlaying) {
                    drawCircle(
                        color = dotColor.copy(alpha = (1f - stepProgress) * 0.48f),
                        radius = dotRadius * (1.1f + stepProgress * 1.5f),
                        center = startLocal,
                        style = Stroke(width = 1.8.dp.toPx()),
                    )
                }
                drawCircle(
                    color = dotColor.copy(alpha = 0.26f),
                    radius = dotRadius * 1.55f,
                    center = dotCenter,
                )
                drawCircle(
                    color = dotColor,
                    radius = dotRadius,
                    center = dotCenter,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = dotRadius,
                    center = dotCenter,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }

            PacerBeatKind.SYLLABLE -> {
                val nextStep = timeline.steps.getOrNull(stepIdx + 1)
                val nextRoot = if (nextStep != null &&
                    nextStep.kind != PacerBeatKind.STOP_PAUSE &&
                    nextStep.kind != PacerBeatKind.SAKTAH_PAUSE
                ) {
                    registry.resolvePoint(nextStep.wordKey, nextStep.startCharIndex, clearancePx)
                } else null
                val nextLocal = nextRoot?.minus(containerOffset)

                val sameLine = nextLocal != null && abs(nextLocal.y - startLocal.y) < lineBreakThresholdPx
                val dotCenter = if (nextLocal != null && sameLine && isPlaying) {
                    // Smooth horizontal glide with a gentle 5.5dp karaoke hop
                    val hopPx = 5.5.dp.toPx() * sin(PI * stepProgress).toFloat()
                    Offset(
                        x = startLocal.x + (nextLocal.x - startLocal.x) * stepProgress,
                        y = startLocal.y + (nextLocal.y - startLocal.y) * stepProgress - hopPx,
                    )
                } else if (nextLocal != null && !sameLine && isPlaying && stepProgress > 0.72f) {
                    // Graceful line-wrap glide to the right side of the next RTL line
                    val wrapT = ((stepProgress - 0.72f) / 0.28f).coerceIn(0f, 1f)
                    val arcPx = 8.dp.toPx() * sin(PI * wrapT).toFloat()
                    Offset(
                        x = startLocal.x + (nextLocal.x - startLocal.x) * wrapT,
                        y = startLocal.y + (nextLocal.y - startLocal.y) * wrapT - arcPx,
                    )
                } else {
                    val hopPx = if (isPlaying) 5.5.dp.toPx() * sin(PI * stepProgress).toFloat() else 0f
                    Offset(startLocal.x, startLocal.y - hopPx)
                }

                val dotRadius = 5.5.dp.toPx()
                drawCircle(
                    color = dotColor.copy(alpha = 0.24f),
                    radius = dotRadius * 1.6f,
                    center = dotCenter,
                )
                drawCircle(
                    color = dotColor,
                    radius = dotRadius,
                    center = dotCenter,
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f),
                    radius = dotRadius,
                    center = dotCenter,
                    style = Stroke(width = 1.2.dp.toPx()),
                )
            }
        }
    }
}

/**
 * Floating Full-Surah Beat Pacer control dock at the bottom of the Guided Reader.
 */
@Composable
internal fun GuidedSurahPacerBar(
    isPlaying: Boolean,
    beatMs: Int,
    currentStep: PacerStep?,
    isDark: Boolean,
    useLatinDigits: Boolean,
    onTogglePlay: () -> Unit,
    onPrevChunk: () -> Unit,
    onNextChunk: () -> Unit,
    onSetBeatMs: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activePreset = PacerTempoPreset.nearest(beatMs)
    val bpm = (60_000f / beatMs.coerceAtLeast(100)).roundToInt()
    val statusColor = currentStep?.let {
        pacerBeatColor(it.kind, isDark, colorScheme.primary)
    } ?: colorScheme.primary

    Surface(
        shape = shapes.large,
        color = colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, colorScheme.primary.alpha(0.32f)),
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Top row: Live status pill + Transport controls + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // Live Tajweed beat badge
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
                            text = pacerStepLabel(currentStep, useLatinDigits),
                            style = typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor,
                            maxLines = 1,
                        )
                    }
                }

                // Prev phrase (RTL: right chevron goes earlier/rightward in Arabic, or standard prev)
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

            // Bottom row: Tempo presets (Slow / Steady / Tartil) + fine - / + BPM adjuster
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                PacerTempoPreset.entries.forEach { preset ->
                    val selected = activePreset == preset && abs(beatMs - preset.beatMs) <= 35
                    val label = when (preset) {
                        PacerTempoPreset.SLOW -> stringResource(Res.string.guided_pacer_tempo_slow)
                        PacerTempoPreset.STEADY -> stringResource(Res.string.guided_pacer_tempo_steady)
                        PacerTempoPreset.TARTIL -> stringResource(Res.string.guided_pacer_tempo_tartil)
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) {
                            colorScheme.primaryContainer
                        } else {
                            colorScheme.surfaceContainerHighest.alpha(0.65f)
                        },
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSetBeatMs(preset.beatMs) },
                    ) {
                        Text(
                            text = label,
                            style = typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                PacerTempoMiniStepper(
                    beatMs = beatMs,
                    bpm = bpm,
                    onSetBeatMs = onSetBeatMs,
                )
            }
        }
    }
}

/**
 * Compact inline practice-pacer strip shown inside the Focus Info Box when looping a single chunk.
 */
@Composable
internal fun ChunkPracticePacerStrip(
    beatMs: Int,
    currentStep: PacerStep?,
    isDark: Boolean,
    useLatinDigits: Boolean,
    onSetBeatMs: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val bpm = (60_000f / beatMs.coerceAtLeast(100)).roundToInt()
    val statusColor = currentStep?.let {
        pacerBeatColor(it.kind, isDark, colorScheme.primary)
    } ?: colorScheme.primary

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
            text = if (currentStep != null && currentStep.kind != PacerBeatKind.SYLLABLE) {
                pacerStepLabel(currentStep, useLatinDigits)
            } else {
                stringResource(Res.string.guided_pacer_looping)
            },
            style = typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = statusColor,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        PacerTempoMiniStepper(
            beatMs = beatMs,
            bpm = bpm,
            onSetBeatMs = onSetBeatMs,
        )
    }
}

@Composable
private fun PacerTempoMiniStepper(
    beatMs: Int,
    bpm: Int,
    onSetBeatMs: (Int) -> Unit,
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
                    onClick = { onSetBeatMs(beatMs + PacerTempoPreset.STEP_MS) },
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
            text = stringResource(Res.string.guided_pacer_bpm, bpm),
            style = typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = colorScheme.onSurfaceVariant,
            modifier = Modifier.width(54.dp),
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
                    onClick = { onSetBeatMs(beatMs - PacerTempoPreset.STEP_MS) },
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
