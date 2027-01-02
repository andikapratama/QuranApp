package com.quranapp.android.components.reader

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.quranapp.android.reader.ReaderMode
import com.quranapp.android.theme.alpha
import com.quranapp.android.utils.reader.atlas.QuranAtlasBundle
import com.quranapp.android.utils.reader.atlas.drawAtlasGlyphBatch
import kotlinx.coroutines.CancellationException
import kotlin.math.roundToInt

const val AYAH_END_FLIGHT_WORD_INDEX = Int.MAX_VALUE

@Immutable
data class WordFlightKey(
    val surahNo: Int,
    val ayahNo: Int,
    val wordIndex: Int,
)

@Immutable
data class WordFlightEntry(
    val key: WordFlightKey,
    val text: String,
    val annotatedText: AnnotatedString? = null,
    val crispOverlayText: AnnotatedString? = null,
    val crispAlignLeft: Boolean = false,
    val anchorX: Float,          // Horizontal center of Arabic word in root coordinates
    val baselineY: Float,        // Exact Arabic firstBaseline Y in root coordinates
    val widthPx: Float,
    val heightPx: Float,
    val baselineOffsetPx: Float, // Distance from text top to firstBaseline
    val fontSizePx: Float,
    val textStyle: TextStyle,
    val isFocused: Boolean = false,
    val overlayText: String? = null,
    val overlayTextStyle: TextStyle? = null,
    val overlayFontSizePx: Float = 0f,
    val cachedLayout: TextLayoutResult? = null,
    val cachedCrispLayout: TextLayoutResult? = null,
    val atlasBundle: QuranAtlasBundle? = null,
    val atlasLayout: QuranAtlasLayout? = null,
    val atlasColor: Color = Color.Unspecified,
)

enum class WordFlightPhase {
    IDLE,
    PREPARING,
    FLYING,
}

@Immutable
data class MatchedWordFlight(
    val source: WordFlightEntry,
    val target: WordFlightEntry,
    val staggerDelayFraction: Float,
)

val LocalReaderWordFlight = compositionLocalOf<ReaderWordFlightController?> { null }

/**
 * Coordinates smooth FLIP word-flight transitions between Guided Mode and Study Mode.
 *
 * During normal scrolling this controller adds zero recomposition overhead: visible words
 * simply update a plain map with their latest baseline coordinates. Only during the ~420ms
 * mode-switch transition does the overlay activate, gliding each visible Arabic word from its
 * source baseline position to its destination baseline position while cross-fading mode chrome.
 */
@Stable
class ReaderWordFlightController {
    private val liveWordsByMode = hashMapOf<ReaderMode, HashMap<WordFlightKey, WordFlightEntry>>(
        ReaderMode.Guided to HashMap(),
        ReaderMode.VerseByVerse to HashMap(),
    )

    var containerRootTopLeft: Offset = Offset.Zero
    var containerSize: IntSize = IntSize.Zero

    var phase by mutableStateOf(WordFlightPhase.IDLE)
        private set

    var transitionId by mutableStateOf(0)
        private set

    var fromMode by mutableStateOf<ReaderMode?>(null)
        private set

    var toMode by mutableStateOf<ReaderMode?>(null)
        private set

    var navigationDispatched by mutableStateOf(false)
        private set

    var sourceSnapshot by mutableStateOf<List<WordFlightEntry>>(emptyList())
        private set

    var matchedFlights by mutableStateOf<List<MatchedWordFlight>>(emptyList())
        private set

    var fadingOutWords by mutableStateOf<List<WordFlightEntry>>(emptyList())
        private set

    var hiddenTargetKeys by mutableStateOf<Set<WordFlightKey>>(emptySet())
        private set

    var landedFocusKeys by mutableStateOf<Set<WordFlightKey>>(emptySet())
        private set

    val flightProgress = Animatable(0f)
    val landedHighlightAlpha = Animatable(0f)

    // Monotonic counter incremented when live target words update during PREPARING,
    // used to wake the readiness waiter without touching composition during IDLE.
    var preparingRevision by mutableStateOf(0)
        private set

    fun isEligibleModePair(from: ReaderMode?, to: ReaderMode?): Boolean {
        return (from == ReaderMode.Guided && to == ReaderMode.VerseByVerse) ||
            (from == ReaderMode.VerseByVerse && to == ReaderMode.Guided)
    }

    fun registerWord(mode: ReaderMode, entry: WordFlightEntry) {
        val map = liveWordsByMode[mode] ?: return
        map[entry.key] = entry
        if (phase == WordFlightPhase.PREPARING && toMode == mode) {
            preparingRevision++
        }
    }

    fun unregisterWord(mode: ReaderMode, key: WordFlightKey) {
        liveWordsByMode[mode]?.remove(key)
    }

    fun isTargetWordHidden(mode: ReaderMode, key: WordFlightKey): Boolean {
        return phase == WordFlightPhase.FLYING && toMode == mode && key in hiddenTargetKeys
    }

    fun isWordLandedHighlight(key: WordFlightKey): Boolean {
        return key in landedFocusKeys && landedHighlightAlpha.value > 0.01f
    }

    fun beginCapture(from: ReaderMode, to: ReaderMode): Boolean {
        if (!isEligibleModePair(from, to)) {
            cancel()
            return false
        }
        val sourceMap = liveWordsByMode[from]
        if (sourceMap.isNullOrEmpty() || containerSize.height <= 0) {
            cancel()
            return false
        }

        val viewportTop = containerRootTopLeft.y - 24f
        val viewportBottom = containerRootTopLeft.y + containerSize.height + 24f
        val viewportLeft = containerRootTopLeft.x - 40f
        val viewportRight = containerRootTopLeft.x + containerSize.width + 40f

        val visibleSources = sourceMap.values.filter { entry ->
            val top = entry.baselineY - entry.baselineOffsetPx
            val bottom = top + entry.heightPx
            val left = entry.anchorX - entry.widthPx * 0.5f
            val right = entry.anchorX + entry.widthPx * 0.5f
            bottom >= viewportTop && top <= viewportBottom && right >= viewportLeft && left <= viewportRight
        }

        if (visibleSources.isEmpty()) {
            cancel()
            return false
        }

        fromMode = from
        toMode = to
        sourceSnapshot = visibleSources
        matchedFlights = emptyList()
        fadingOutWords = emptyList()
        hiddenTargetKeys = emptySet()
        landedFocusKeys = emptySet()
        navigationDispatched = false
        transitionId++
        phase = WordFlightPhase.PREPARING
        return true
    }

    fun markNavigationDispatched() {
        if (phase == WordFlightPhase.PREPARING) {
            navigationDispatched = true
        }
    }

    fun hasReadyTargetMatches(): Boolean {
        val targetMode = toMode ?: return false
        val targetMap = liveWordsByMode[targetMode] ?: return false
        if (targetMap.isEmpty() || sourceSnapshot.isEmpty()) return false

        val sourceAyahs = sourceSnapshot.mapTo(HashSet()) { it.key.surahNo to it.key.ayahNo }
        val viewportTop = containerRootTopLeft.y - 40f
        val viewportBottom = containerRootTopLeft.y + containerSize.height + 40f

        return targetMap.values.any { entry ->
            (entry.key.surahNo to entry.key.ayahNo) in sourceAyahs &&
                entry.baselineY >= viewportTop &&
                entry.baselineY - entry.baselineOffsetPx <= viewportBottom
        }
    }

    /**
     * Pairs visible source words with their freshly laid-out target counterparts and
     * switches the controller into [WordFlightPhase.FLYING].
     *
     * Returns true if at least one word matched and should fly; false if we should
     * immediately finish cleanly.
     */
    fun lockTargetsAndStartFlight(): Boolean {
        val targetMode = toMode ?: return false
        val targetMap = liveWordsByMode[targetMode] ?: return false
        if (sourceSnapshot.isEmpty() || targetMap.isEmpty()) return false

        val viewportTop = containerRootTopLeft.y - 80f
        val viewportBottom = containerRootTopLeft.y + containerSize.height + 80f

        val visibleTargetsByAyah = HashMap<Pair<Int, Int>, MutableList<WordFlightEntry>>()
        for (entry in targetMap.values) {
            val top = entry.baselineY - entry.baselineOffsetPx
            val bottom = top + entry.heightPx
            if (bottom < viewportTop || top > viewportBottom) continue
            visibleTargetsByAyah
                .getOrPut(entry.key.surahNo to entry.key.ayahNo) { ArrayList() }
                .add(entry)
        }

        val sourcesByAyah = sourceSnapshot.groupBy { it.key.surahNo to it.key.ayahNo }
        val flights = ArrayList<MatchedWordFlight>(sourceSnapshot.size)
        val fading = ArrayList<WordFlightEntry>()
        val hiddenTargets = HashSet<WordFlightKey>()

        for ((ayahKey, ayahSources) in sourcesByAyah) {
            val ayahTargets = visibleTargetsByAyah[ayahKey]
            if (ayahTargets.isNullOrEmpty()) {
                fading.addAll(ayahSources)
                continue
            }

            val targetsByIdx = ayahTargets.associateBy { it.key.wordIndex }
            val matchedTargetKeysInAyah = HashSet<WordFlightKey>()

            for (src in ayahSources.sortedBy { it.key.wordIndex }) {
                val exactTarget = targetsByIdx[src.key.wordIndex]
                val chosenTarget = when {
                    src.key.wordIndex == AYAH_END_FLIGHT_WORD_INDEX -> exactTarget
                    exactTarget != null && wordsRoughlyMatch(src.text, exactTarget.text) -> exactTarget
                    else -> {
                        // Fallback for the ~1% of verses where Study Mode packs or shifts
                        // MSI words to align with Uthmani word-by-word audio timings.
                        val normSrc = normalizeForWordMatch(src.text)
                        ayahTargets.firstOrNull { cand ->
                            cand.key.wordIndex != AYAH_END_FLIGHT_WORD_INDEX &&
                                cand.key !in matchedTargetKeysInAyah &&
                                wordsRoughlyMatchNormalized(normSrc, normalizeForWordMatch(cand.text))
                        } ?: ayahTargets.firstOrNull { cand ->
                            cand.key.wordIndex != AYAH_END_FLIGHT_WORD_INDEX &&
                                run {
                                    val normCand = normalizeForWordMatch(cand.text)
                                    normSrc.isNotEmpty() && normCand.isNotEmpty() &&
                                        (normCand.contains(normSrc) || normSrc.contains(normCand))
                                }
                        } ?: exactTarget
                    }
                }

                if (chosenTarget != null) {
                    matchedTargetKeysInAyah.add(chosenTarget.key)
                    hiddenTargets.add(chosenTarget.key)
                    flights.add(
                        MatchedWordFlight(
                            source = src,
                            target = chosenTarget,
                            staggerDelayFraction = 0f,
                        )
                    )
                } else {
                    fading.add(src)
                }
            }
        }

        if (flights.isEmpty()) {
            return false
        }

        // Order flights so focused chunk words lead cleanly and paint on top, while other words
        // follow with a tiny reading-order stagger (max 0.12 of total duration) for natural flow.
        val sortedFlights = flights.sortedWith(
            compareBy<MatchedWordFlight> { if (it.source.isFocused) 1 else 0 }
                .thenBy { it.source.key.surahNo }
                .thenBy { it.source.key.ayahNo }
                .thenBy { it.source.key.wordIndex }
        )
        val nonFocusedCount = sortedFlights.count { !it.source.isFocused }.coerceAtLeast(1)
        var nonFocusedOrdinal = 0
        val staggered = sortedFlights.map { flight ->
            val delayFrac = if (flight.source.isFocused) {
                0f
            } else {
                val frac = (nonFocusedOrdinal.toFloat() / nonFocusedCount.toFloat()) * 0.12f
                nonFocusedOrdinal++
                frac
            }
            flight.copy(staggerDelayFraction = delayFrac)
        }

        matchedFlights = staggered
        fadingOutWords = fading
        hiddenTargetKeys = hiddenTargets
        phase = WordFlightPhase.FLYING
        return true
    }

    suspend fun runFlightAndPostLandHighlight() {
        val focusedTargets = matchedFlights
            .filter { it.source.isFocused }
            .mapTo(HashSet()) { it.target.key }

        try {
            flightProgress.snapTo(0f)
            flightProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = FLIGHT_DURATION_MS,
                    easing = FlightEasing,
                ),
            )
        } catch (ce: CancellationException) {
            throw ce
        } finally {
            matchedFlights = emptyList()
            fadingOutWords = emptyList()
            sourceSnapshot = emptyList()
            hiddenTargetKeys = emptySet()
            navigationDispatched = false
            phase = WordFlightPhase.IDLE
        }

        if (focusedTargets.isNotEmpty()) {
            landedFocusKeys = focusedTargets
            try {
                landedHighlightAlpha.snapTo(1f)
                kotlinx.coroutines.delay(LANDED_HOLD_MS)
                landedHighlightAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = LANDED_FADE_MS),
                )
            } finally {
                landedFocusKeys = emptySet()
                landedHighlightAlpha.snapTo(0f)
            }
        }
    }

    fun finishWithoutFlight() {
        matchedFlights = emptyList()
        fadingOutWords = emptyList()
        sourceSnapshot = emptyList()
        hiddenTargetKeys = emptySet()
        navigationDispatched = false
        phase = WordFlightPhase.IDLE
    }

    fun cancel() {
        matchedFlights = emptyList()
        fadingOutWords = emptyList()
        sourceSnapshot = emptyList()
        hiddenTargetKeys = emptySet()
        landedFocusKeys = emptySet()
        navigationDispatched = false
        fromMode = null
        toMode = null
        phase = WordFlightPhase.IDLE
    }

    companion object {
        private const val FLIGHT_DURATION_MS = 440
        private const val LANDED_HOLD_MS = 380L
        private const val LANDED_FADE_MS = 850
        private val FlightEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
    }
}

private fun normalizeForWordMatch(text: String): String {
    if (text.isEmpty()) return ""
    val sb = StringBuilder(text.length)
    for (ch in text) {
        val code = ch.code
        // Keep Arabic base letters only (strip harakat, waqaf marks, small letters, whitespace)
        if (code in 0x0621..0x063A || code in 0x0641..0x064A || code == 0x0671) {
            sb.append(if (code == 0x0671) '\u0627' else ch)
        }
    }
    return sb.toString()
}

private fun wordsRoughlyMatch(a: String, b: String): Boolean {
    if (a.isNotEmpty() && b.isNotEmpty() && (a == b || b.startsWith(a) || a.startsWith(b))) {
        return true
    }
    return wordsRoughlyMatchNormalized(normalizeForWordMatch(a), normalizeForWordMatch(b))
}

private fun wordsRoughlyMatchNormalized(a: String, b: String): Boolean {
    if (a.isEmpty() || b.isEmpty()) return false
    if (a == b) return true
    return (a.length >= 2 && b.contains(a)) || (b.length >= 2 && a.contains(b))
}

private data class PreparedWordFlight(
    val sourceLayout: TextLayoutResult?,
    val sourceCrispLayout: TextLayoutResult?,
    val sourceCrispAlignLeft: Boolean,
    val sourceAtlasBundle: QuranAtlasBundle?,
    val sourceAtlasLayout: QuranAtlasLayout?,
    val sourceAtlasColor: Color,
    val sourceWidthPx: Float,
    val sourceBaselinePx: Float,
    val targetLayout: TextLayoutResult?,
    val targetCrispLayout: TextLayoutResult?,
    val targetCrispAlignLeft: Boolean,
    val targetAtlasBundle: QuranAtlasBundle?,
    val targetAtlasLayout: QuranAtlasLayout?,
    val targetAtlasColor: Color,
    val targetWidthPx: Float,
    val targetBaselinePx: Float,
    val sourceOverlayLayout: TextLayoutResult?,
    val targetOverlayLayout: TextLayoutResult?,
    val sourceOverlayFontSizePx: Float,
    val targetOverlayFontSizePx: Float,
    val fromAnchor: Offset,
    val toAnchor: Offset,
    val fromFontSizePx: Float,
    val toFontSizePx: Float,
    val isFocused: Boolean,
    val staggerDelayFraction: Float,
)

private data class PreparedStaticWord(
    val layout: TextLayoutResult?,
    val crispLayout: TextLayoutResult?,
    val crispAlignLeft: Boolean,
    val atlasBundle: QuranAtlasBundle?,
    val atlasLayout: QuranAtlasLayout?,
    val atlasColor: Color,
    val widthPx: Float,
    val baselinePx: Float,
    val overlayLayout: TextLayoutResult?,
    val overlayFontSizePx: Float,
    val anchor: Offset,
    val fontSizePx: Float,
    val isFocused: Boolean,
)

@Composable
fun ReaderWordFlightOverlay(
    controller: ReaderWordFlightController,
    isDark: Boolean,
    primaryColor: Color,
    modifier: Modifier = Modifier,
) {
    val phase = controller.phase
    if (phase == WordFlightPhase.IDLE) return

    val textMeasurer = rememberTextMeasurer()
    val containerOrigin = controller.containerRootTopLeft

    val focusFillColor = if (isDark) Color(0xFF33302C).alpha(0.85f) else Color(0xFFEAE4D7)
    val focusBorderColor = if (isDark) Color(0xFFA8A29E).alpha(0.65f) else Color(0xFF78716C).alpha(0.55f)

    // Pre-measure frozen source words for PREPARING phase (zero per-frame measurement)
    val preparedFrozen = remember(phase, controller.sourceSnapshot, containerOrigin) {
        if (phase != WordFlightPhase.PREPARING) {
            emptyList()
        } else {
            controller.sourceSnapshot.map { entry ->
                val layout = measureFlightWord(textMeasurer, entry)
                PreparedStaticWord(
                    layout = layout,
                    crispLayout = measureFlightCrispOverlay(textMeasurer, entry),
                    crispAlignLeft = entry.crispAlignLeft,
                    atlasBundle = entry.atlasBundle,
                    atlasLayout = entry.atlasLayout,
                    atlasColor = entry.atlasColor,
                    widthPx = layout?.size?.width?.toFloat() ?: entry.atlasLayout?.boxWidthPx ?: entry.widthPx,
                    baselinePx = layout?.firstBaseline ?: entry.atlasLayout?.firstBaselinePx?.toFloat() ?: entry.baselineOffsetPx,
                    overlayLayout = measureFlightOverlay(textMeasurer, entry),
                    overlayFontSizePx = entry.overlayFontSizePx,
                    anchor = Offset(
                        x = entry.anchorX - containerOrigin.x,
                        y = entry.baselineY - containerOrigin.y,
                    ),
                    fontSizePx = entry.fontSizePx.coerceAtLeast(1f),
                    isFocused = entry.isFocused,
                )
            }
        }
    }

    // Pre-measure matched flights & fading-out words ONCE at FLYING start (120fps Canvas draw)
    val preparedFlights = remember(phase, controller.matchedFlights, containerOrigin) {
        if (phase != WordFlightPhase.FLYING) {
            emptyList()
        } else {
            controller.matchedFlights.map { flight ->
                val srcLayout = measureFlightWord(textMeasurer, flight.source)
                val dstLayout = measureFlightWord(textMeasurer, flight.target)
                PreparedWordFlight(
                    sourceLayout = srcLayout,
                    sourceCrispLayout = measureFlightCrispOverlay(textMeasurer, flight.source),
                    sourceCrispAlignLeft = flight.source.crispAlignLeft,
                    sourceAtlasBundle = flight.source.atlasBundle,
                    sourceAtlasLayout = flight.source.atlasLayout,
                    sourceAtlasColor = flight.source.atlasColor,
                    sourceWidthPx = srcLayout?.size?.width?.toFloat()
                        ?: flight.source.atlasLayout?.boxWidthPx
                        ?: flight.source.widthPx,
                    sourceBaselinePx = srcLayout?.firstBaseline
                        ?: flight.source.atlasLayout?.firstBaselinePx?.toFloat()
                        ?: flight.source.baselineOffsetPx,
                    targetLayout = dstLayout,
                    targetCrispLayout = measureFlightCrispOverlay(textMeasurer, flight.target),
                    targetCrispAlignLeft = flight.target.crispAlignLeft,
                    targetAtlasBundle = flight.target.atlasBundle,
                    targetAtlasLayout = flight.target.atlasLayout,
                    targetAtlasColor = flight.target.atlasColor,
                    targetWidthPx = dstLayout?.size?.width?.toFloat()
                        ?: flight.target.atlasLayout?.boxWidthPx
                        ?: flight.target.widthPx,
                    targetBaselinePx = dstLayout?.firstBaseline
                        ?: flight.target.atlasLayout?.firstBaselinePx?.toFloat()
                        ?: flight.target.baselineOffsetPx,
                    sourceOverlayLayout = measureFlightOverlay(textMeasurer, flight.source),
                    targetOverlayLayout = measureFlightOverlay(textMeasurer, flight.target),
                    sourceOverlayFontSizePx = flight.source.overlayFontSizePx,
                    targetOverlayFontSizePx = flight.target.overlayFontSizePx,
                    fromAnchor = Offset(
                        x = flight.source.anchorX - containerOrigin.x,
                        y = flight.source.baselineY - containerOrigin.y,
                    ),
                    toAnchor = Offset(
                        x = flight.target.anchorX - containerOrigin.x,
                        y = flight.target.baselineY - containerOrigin.y,
                    ),
                    fromFontSizePx = flight.source.fontSizePx.coerceAtLeast(1f),
                    toFontSizePx = flight.target.fontSizePx.coerceAtLeast(1f),
                    isFocused = flight.source.isFocused,
                    staggerDelayFraction = flight.staggerDelayFraction,
                )
            }
        }
    }

    val preparedFadingOut = remember(phase, controller.fadingOutWords, containerOrigin) {
        if (phase != WordFlightPhase.FLYING) {
            emptyList()
        } else {
            controller.fadingOutWords.map { entry ->
                val layout = measureFlightWord(textMeasurer, entry)
                PreparedStaticWord(
                    layout = layout,
                    crispLayout = measureFlightCrispOverlay(textMeasurer, entry),
                    crispAlignLeft = entry.crispAlignLeft,
                    atlasBundle = entry.atlasBundle,
                    atlasLayout = entry.atlasLayout,
                    atlasColor = entry.atlasColor,
                    widthPx = layout?.size?.width?.toFloat() ?: entry.atlasLayout?.boxWidthPx ?: entry.widthPx,
                    baselinePx = layout?.firstBaseline ?: entry.atlasLayout?.firstBaselinePx?.toFloat() ?: entry.baselineOffsetPx,
                    overlayLayout = measureFlightOverlay(textMeasurer, entry),
                    overlayFontSizePx = entry.overlayFontSizePx,
                    anchor = Offset(
                        x = entry.anchorX - containerOrigin.x,
                        y = entry.baselineY - containerOrigin.y,
                    ),
                    fontSizePx = entry.fontSizePx.coerceAtLeast(1f),
                    isFocused = entry.isFocused,
                )
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds(),
    ) {
        val pillPadX = 6.dp.toPx()
        val pillPadY = 3.dp.toPx()
        val pillRadius = 8.dp.toPx()
        val pillStroke = 1.dp.toPx()

        if (phase == WordFlightPhase.PREPARING) {
            for (word in preparedFrozen) {
                val topLeft = Offset(
                    x = word.anchor.x - word.widthPx * 0.5f,
                    y = word.anchor.y - word.baselinePx,
                )
                if (word.isFocused) {
                    val w = word.widthPx
                    val fontH = word.fontSizePx
                    val pillLeft = word.anchor.x - w * 0.5f - pillPadX
                    val pillTop = word.anchor.y - fontH * 0.92f - pillPadY
                    val pillW = w + pillPadX * 2f
                    val pillH = fontH * 1.28f + pillPadY * 2f
                    drawRoundRect(
                        color = focusFillColor,
                        topLeft = Offset(pillLeft, pillTop),
                        size = Size(pillW, pillH),
                        cornerRadius = CornerRadius(pillRadius, pillRadius),
                    )
                    drawRoundRect(
                        color = focusBorderColor,
                        topLeft = Offset(pillLeft, pillTop),
                        size = Size(pillW, pillH),
                        cornerRadius = CornerRadius(pillRadius, pillRadius),
                        style = Stroke(width = pillStroke),
                    )
                }
                drawFlightWord(
                    layout = word.layout,
                    crispLayout = word.crispLayout,
                    crispAlignLeft = word.crispAlignLeft,
                    atlasBundle = word.atlasBundle,
                    atlasLayout = word.atlasLayout,
                    atlasColor = word.atlasColor,
                    overlayLayout = word.overlayLayout,
                    fontSizePx = word.fontSizePx,
                    overlayFontSizePx = word.overlayFontSizePx,
                    topLeft = topLeft,
                    alpha = 1f,
                )
            }
            return@Canvas
        }

        val rawProgress = controller.flightProgress.value.coerceIn(0f, 1f)

        // 1. Gently fade out words from verses that aren't visible in the new viewport
        val fadeOutAlpha = (1f - rawProgress * 2.4f).coerceIn(0f, 1f)
        if (fadeOutAlpha > 0.01f) {
            for (word in preparedFadingOut) {
                val topLeft = Offset(
                    x = word.anchor.x - word.widthPx * 0.5f,
                    y = word.anchor.y - word.baselinePx,
                )
                drawFlightWord(
                    layout = word.layout,
                    crispLayout = word.crispLayout,
                    crispAlignLeft = word.crispAlignLeft,
                    atlasBundle = word.atlasBundle,
                    atlasLayout = word.atlasLayout,
                    atlasColor = word.atlasColor,
                    overlayLayout = word.overlayLayout,
                    fontSizePx = word.fontSizePx,
                    overlayFontSizePx = word.overlayFontSizePx,
                    topLeft = topLeft,
                    alpha = fadeOutAlpha,
                )
            }
        }

        // 2. Glide matched words from source baseline -> target baseline
        for (flight in preparedFlights) {
            val denom = (1f - flight.staggerDelayFraction).coerceAtLeast(0.05f)
            val t = ((rawProgress - flight.staggerDelayFraction) / denom).coerceIn(0f, 1f)

            val cx = lerp(flight.fromAnchor.x, flight.toAnchor.x, t)
            val by = lerp(flight.fromAnchor.y, flight.toAnchor.y, t)
            val pivot = Offset(cx, by)

            val ratioToOverFrom = (flight.toFontSizePx / flight.fromFontSizePx).coerceIn(0.55f, 1.85f)
            val ratioFromOverTo = (flight.fromFontSizePx / flight.toFontSizePx).coerceIn(0.55f, 1.85f)

            val sourceScale = lerp(1f, ratioToOverFrom, t)
            val targetScale = lerp(ratioFromOverTo, 1f, t)

            if (flight.isFocused) {
                val w = lerp(flight.sourceWidthPx, flight.targetWidthPx, t)
                val fontH = lerp(flight.fromFontSizePx, flight.toFontSizePx, t)
                val pillLeft = cx - w * 0.5f - pillPadX
                val pillTop = by - fontH * 0.92f - pillPadY
                val pillW = w + pillPadX * 2f
                val pillH = fontH * 1.28f + pillPadY * 2f
                drawRoundRect(
                    color = focusFillColor,
                    topLeft = Offset(pillLeft, pillTop),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(pillRadius, pillRadius),
                )
                drawRoundRect(
                    color = focusBorderColor,
                    topLeft = Offset(pillLeft, pillTop),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(pillRadius, pillRadius),
                    style = Stroke(width = pillStroke),
                )
            }

            // Smooth cross-fade between source styling (e.g. Guided Tajweed) and target styling
            val srcAlpha = (1f - t).coerceIn(0f, 1f)
            val dstAlpha = t.coerceIn(0f, 1f)

            if (srcAlpha > 0.01f) {
                val srcTopLeft = Offset(
                    x = cx - flight.sourceWidthPx * 0.5f,
                    y = by - flight.sourceBaselinePx,
                )
                if (kotlin.math.abs(sourceScale - 1f) < 0.004f) {
                    drawFlightWord(
                        layout = flight.sourceLayout,
                        crispLayout = flight.sourceCrispLayout,
                        crispAlignLeft = flight.sourceCrispAlignLeft,
                        atlasBundle = flight.sourceAtlasBundle,
                        atlasLayout = flight.sourceAtlasLayout,
                        atlasColor = flight.sourceAtlasColor,
                        overlayLayout = flight.sourceOverlayLayout,
                        fontSizePx = flight.fromFontSizePx,
                        overlayFontSizePx = flight.sourceOverlayFontSizePx,
                        topLeft = srcTopLeft,
                        alpha = srcAlpha,
                    )
                } else {
                    withTransform({
                        scale(scaleX = sourceScale, scaleY = sourceScale, pivot = pivot)
                    }) {
                        drawFlightWord(
                            layout = flight.sourceLayout,
                            crispLayout = flight.sourceCrispLayout,
                            crispAlignLeft = flight.sourceCrispAlignLeft,
                            atlasBundle = flight.sourceAtlasBundle,
                            atlasLayout = flight.sourceAtlasLayout,
                            atlasColor = flight.sourceAtlasColor,
                            overlayLayout = flight.sourceOverlayLayout,
                            fontSizePx = flight.fromFontSizePx,
                            overlayFontSizePx = flight.sourceOverlayFontSizePx,
                            topLeft = srcTopLeft,
                            alpha = srcAlpha,
                        )
                    }
                }
            }

            if (dstAlpha > 0.01f) {
                val dstTopLeft = Offset(
                    x = cx - flight.targetWidthPx * 0.5f,
                    y = by - flight.targetBaselinePx,
                )
                if (kotlin.math.abs(targetScale - 1f) < 0.004f) {
                    drawFlightWord(
                        layout = flight.targetLayout,
                        crispLayout = flight.targetCrispLayout,
                        crispAlignLeft = flight.targetCrispAlignLeft,
                        atlasBundle = flight.targetAtlasBundle,
                        atlasLayout = flight.targetAtlasLayout,
                        atlasColor = flight.targetAtlasColor,
                        overlayLayout = flight.targetOverlayLayout,
                        fontSizePx = flight.toFontSizePx,
                        overlayFontSizePx = flight.targetOverlayFontSizePx,
                        topLeft = dstTopLeft,
                        alpha = dstAlpha,
                    )
                } else {
                    withTransform({
                        scale(scaleX = targetScale, scaleY = targetScale, pivot = pivot)
                    }) {
                        drawFlightWord(
                            layout = flight.targetLayout,
                            crispLayout = flight.targetCrispLayout,
                            crispAlignLeft = flight.targetCrispAlignLeft,
                            atlasBundle = flight.targetAtlasBundle,
                            atlasLayout = flight.targetAtlasLayout,
                            atlasColor = flight.targetAtlasColor,
                            overlayLayout = flight.targetOverlayLayout,
                            fontSizePx = flight.toFontSizePx,
                            overlayFontSizePx = flight.targetOverlayFontSizePx,
                            topLeft = dstTopLeft,
                            alpha = dstAlpha,
                        )
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFlightWord(
    layout: TextLayoutResult?,
    crispLayout: TextLayoutResult?,
    crispAlignLeft: Boolean = false,
    atlasBundle: QuranAtlasBundle?,
    atlasLayout: QuranAtlasLayout?,
    atlasColor: Color,
    overlayLayout: TextLayoutResult?,
    fontSizePx: Float,
    overlayFontSizePx: Float,
    topLeft: Offset,
    alpha: Float,
) {
    if (atlasBundle != null && atlasLayout != null && atlasLayout.prepared.isNotEmpty()) {
        val baseCol = if (atlasColor == Color.Unspecified) Color.Black else atlasColor
        val fadedArgb = baseCol.copy(alpha = (baseCol.alpha * alpha).coerceIn(0f, 1f)).toArgb()
        drawAtlasGlyphBatch(
            bundle = atlasBundle,
            glyphs = atlasLayout.prepared,
            shiftX = (topLeft.x + atlasLayout.shiftX).roundToInt(),
            shiftY = (topLeft.y + atlasLayout.shiftY).roundToInt(),
            argbColor = fadedArgb,
        )
        return
    }
    val textLayout = layout ?: return
    drawFlightTextWithOverlay(
        layout = textLayout,
        crispLayout = crispLayout,
        crispAlignLeft = crispAlignLeft,
        overlayLayout = overlayLayout,
        fontSizePx = fontSizePx,
        overlayFontSizePx = overlayFontSizePx,
        topLeft = topLeft,
        alpha = alpha,
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawFlightTextWithOverlay(
    layout: TextLayoutResult,
    crispLayout: TextLayoutResult?,
    crispAlignLeft: Boolean = false,
    overlayLayout: TextLayoutResult?,
    fontSizePx: Float,
    overlayFontSizePx: Float,
    topLeft: Offset,
    alpha: Float,
) {
    drawText(
        textLayoutResult = layout,
        topLeft = topLeft,
        alpha = alpha,
    )
    if (crispLayout != null) {
        val crispTopLeft = Offset(
            x = if (crispAlignLeft) topLeft.x else topLeft.x + (layout.size.width - crispLayout.size.width),
            y = topLeft.y + (layout.firstBaseline - crispLayout.firstBaseline),
        )
        drawText(
            textLayoutResult = crispLayout,
            topLeft = crispTopLeft,
            alpha = alpha,
        )
    }
    if (overlayLayout != null) {
        val medallionCenterY = topLeft.y + layout.firstBaseline -
            KFGQPC_MEDALLION_CENTER_ABOVE_BASELINE_EM * fontSizePx
        val digitInkCenterInSelf = overlayLayout.firstBaseline - 0.36f * overlayFontSizePx
        val digitX = topLeft.x + layout.size.width * KFGQPC_MEDALLION_CENTER_X_FRACTION -
            overlayLayout.size.width * 0.5f
        val digitY = medallionCenterY - digitInkCenterInSelf
        drawText(
            textLayoutResult = overlayLayout,
            topLeft = Offset(digitX, digitY),
            alpha = alpha,
        )
    }
}

private fun measureFlightCrispOverlay(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    entry: WordFlightEntry,
): TextLayoutResult? {
    entry.cachedCrispLayout?.let { return it }
    val crisp = entry.crispOverlayText ?: return null
    return textMeasurer.measure(
        text = crisp,
        style = entry.textStyle,
        softWrap = false,
        maxLines = 1,
        layoutDirection = LayoutDirection.Rtl,
    )
}

private fun measureFlightOverlay(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    entry: WordFlightEntry,
): TextLayoutResult? {
    val text = entry.overlayText ?: return null
    val style = entry.overlayTextStyle ?: return null
    return textMeasurer.measure(
        text = text,
        style = style,
        softWrap = false,
        maxLines = 1,
        layoutDirection = LayoutDirection.Ltr,
    )
}

private fun measureFlightWord(
    textMeasurer: androidx.compose.ui.text.TextMeasurer,
    entry: WordFlightEntry,
): TextLayoutResult? {
    if (entry.atlasBundle != null && entry.atlasLayout != null) return null
    entry.cachedLayout?.let { return it }
    return if (entry.annotatedText != null) {
        textMeasurer.measure(
            text = entry.annotatedText,
            style = entry.textStyle,
            softWrap = false,
            maxLines = 1,
            layoutDirection = LayoutDirection.Rtl,
        )
    } else {
        textMeasurer.measure(
            text = entry.text,
            style = entry.textStyle,
            softWrap = false,
            maxLines = 1,
            layoutDirection = LayoutDirection.Rtl,
        )
    }
}
