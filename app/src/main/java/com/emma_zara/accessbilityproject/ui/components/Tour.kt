package com.emma_zara.accessbilityproject.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.emma_zara.accessbilityproject.R
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.emma_zara.accessbilityproject.ui.theme.LocalGlass
import com.emma_zara.accessbilityproject.ui.theme.LocalHighContrast
import com.emma_zara.accessbilityproject.ui.theme.LocalMotion
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/**
 * One stop on the welcome tour.
 *
 * - [target]: the part of the screen to light up (marked with [tourTarget]). With none, the whole
 *   screen is dimmed and the text box sits in the middle.
 * - [missingText]: used instead of [text] when the target isn't on the screen (for example the
 *   closet's buttons only show once there are clothes in it).
 * - [page]: where the app should go for this step (the app decides what it means, like a tab).
 * - [celebrate]: a party popper picture in the box and confetti across the screen (for the welcome).
 * - [waitMillis]: how long to wait for the target to show up (longer when the app has work to do first).
 */
data class TourStep(
    val title: String,
    val text: String,
    val target: String? = null,
    val missingText: String? = null,
    val corner: Dp = 20.dp,
    val page: Any? = null,
    val celebrate: Boolean = false,
    val waitMillis: Long = 1500,
)

/** Where each marked part of the screen is right now, and what scrolls it, so the tour can light it up. */
class TourTargets {
    /** What can be seen of it (cut off at the edges of whatever scrolls it). */
    internal val visible = mutableStateMapOf<String, Rect>()
    /** Its whole size and place, even the parts scrolled out of sight. */
    internal val full = mutableStateMapOf<String, Rect>()
    internal val scrollers = mutableMapOf<String, ScrollableState>()
}

val LocalTourTargets = staticCompositionLocalOf { TourTargets() }

/**
 * Marks this part of the screen so a [TourStep] with the same [key] can light it up.
 * Pass the [scroll] state of the list it sits in, so the tour can scroll it fully into view.
 */
fun Modifier.tourTarget(key: String, scroll: ScrollableState? = null): Modifier = composed {
    val targets = LocalTourTargets.current
    DisposableEffect(targets, key, scroll) {
        if (scroll != null) targets.scrollers[key] = scroll
        onDispose {
            targets.visible.remove(key)
            targets.full.remove(key)
            targets.scrollers.remove(key)
        }
    }
    Modifier.onGloballyPositioned {
        targets.visible[key] = it.boundsInRoot()
        targets.full[key] = Rect(it.positionInRoot(), it.size.toSize())
    }
}

/**
 * Covers the screen with a dark layer that has one clear "window" cut out over the current step's
 * target, and a text box under it (or above it, if there's more room there) explaining that part.
 * Before showing a step it goes to the step's [TourStep.page] (through [onPage]) and scrolls the
 * target fully into view. Taps on the dark layer do nothing, so the user can't wander off mid-tour.
 */
@Composable
fun TourOverlay(
    steps: List<TourStep>,
    targets: TourTargets,
    onPage: (Any?) -> Unit,
    onFinish: () -> Unit,
    voice: Boolean = true,
    onVoiceChange: (Boolean) -> Unit = {},
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val step = steps[index.coerceIn(steps.indices)]
    val density = LocalDensity.current
    val motion = LocalMotion.current
    val highContrast = LocalHighContrast.current
    val ringColor = MaterialTheme.colorScheme.primary
    val insets = WindowInsets.safeDrawing
    val screenHeight = LocalWindowInfo.current.containerSize.height.toFloat()
    val currentOnPage by rememberUpdatedState(onPage)

    // The text box waits until the target is found and scrolled into place
    var ready by remember { mutableStateOf(false) }
    var missing by remember { mutableStateOf(false) }
    // True when the wait is long enough that a spinner should show (so quick steps don't flicker)
    var slow by remember { mutableStateOf(false) }

    LaunchedEffect(index) {
        ready = false
        missing = false
        slow = false
        val spinner = launch { delay(700); slow = true }
        currentOnPage(step.page)
        val key = step.target
        if (key != null) {
            // The page may still be sliding in, so give the target a moment to show up
            val found = withTimeoutOrNull(step.waitMillis) { snapshotFlow { targets.full[key] }.filterNotNull().first() }
            if (found == null) {
                missing = true
            } else {
                delay(if (motion) 380 else 60)   // let the page finish sliding in
                scrollIntoView(key, targets, density.run { 16.dp.toPx() }, insets.getTop(density).toFloat(),
                    screenHeight - insets.getBottom(density) - density.run { 100.dp.toPx() },
                    (screenHeight - insets.getBottom(density) - insets.getTop(density)) * MIN_SHARE, motion)
            }
        }
        spinner.cancel()
        slow = false
        ready = true
    }

    val gap = with(density) { 8.dp.toPx() }
    val target = if (missing) null else step.target?.let { targets.visible[it] }
    // Glides from one area to the next (jumps if motion is off).
    // With no target, the window shrinks to nothing in the middle of the screen.
    val hole by animateRectAsState(
        targetValue = target?.inflate(gap) ?: Rect.Zero,
        animationSpec = if (motion) spring(stiffness = Spring.StiffnessMediumLow) else snap(),
        label = "tourHole",
    )
    val showHole = target != null && !target.isEmpty
    // The user can fold the box down to one line to see the whole lit-up area. Opens again on each new step.
    var folded by remember(index) { mutableStateOf(false) }
    val text = if (missing || target == null) step.missingText ?: step.text else step.text

    // Reads each step out loud once its box shows. Not with TalkBack on: it already reads the box,
    // and two voices at once would be hard to follow.
    val context = LocalContext.current
    val speaker = rememberSpeaker()
    val talkBack = remember {
        (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager)?.isTouchExplorationEnabled == true
    }
    val speak = voice && !talkBack
    LaunchedEffect(ready, speak, index, text) {
        if (ready && speak) speaker.speak("${step.title}. $text") else speaker.stop()
    }
    val cardAlpha by animateFloatAsState(
        if (ready) 1f else 0f,
        animationSpec = if (motion) tween(200) else snap(),
        label = "tourCard",
    )

    Box(
        Modifier
            .fillMaxSize()
            // Swallow every tap on the dark layer
            .pointerInput(Unit) { detectTapGestures { } }
            .semantics { paneTitle = "Welcome tour" },
    ) {
        Canvas(
            Modifier
                .fillMaxSize()
                // Draw off-screen first so the "clear" cut-out punches through the dark layer only
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
        ) {
            drawRect(Color.Black.copy(alpha = if (highContrast) 0.85f else 0.7f))
            if (showHole) {
                val radius = CornerRadius(step.corner.toPx() + gap)
                drawRoundRect(
                    color = Color.Black,
                    topLeft = hole.topLeft,
                    size = hole.size,
                    cornerRadius = radius,
                    blendMode = BlendMode.Clear,
                )
                // A bright ring makes the lit-up area easy to spot
                drawRoundRect(
                    color = ringColor,
                    topLeft = hole.topLeft,
                    size = hole.size,
                    cornerRadius = radius,
                    style = Stroke(width = (if (highContrast) 4.dp else 2.5.dp).toPx()),
                )
            }
        }

        // Still waiting for the page (like a photo being checked): show that something is happening
        if (!ready && slow) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.Center),
            )
        }

        // Confetti goes off behind the text box (only with motion on), and again if you come back to it
        if (ready && step.celebrate && motion) {
            key(index) { ConfettiBurst(Modifier.fillMaxSize()) }
        }

        if (ready) {
            TipPlacement(hole = if (showHole) target!!.inflate(gap) else null, modifier = Modifier.graphicsLayer { alpha = cardAlpha }) {
                TipCard(
                    art = if (step.celebrate) ({ WelcomeArt(motion) }) else null,
                    title = step.title,
                    text = text,
                    folded = folded,
                    onFoldedChange = if (showHole) ({ folded = it }) else null,
                    voice = voice,
                    onVoiceChange = onVoiceChange,
                    number = index + 1,
                    total = steps.size,
                    onBack = { index-- },
                    onNext = { if (index == steps.lastIndex) onFinish() else index++ },
                    onSkip = onFinish,
                )
            }
        }
    }
}

/**
 * Scrolls [key]'s list so the whole target is on screen with room for the text box next to it.
 * If it already fits, nothing moves. Otherwise its top goes near the top of the screen.
 */
private suspend fun scrollIntoView(
    key: String,
    targets: TourTargets,
    margin: Float,
    safeTop: Float,
    usableBottom: Float,
    roomForText: Float,
    motion: Boolean,
) {
    val scroller = targets.scrollers[key] ?: return
    val r = targets.full[key] ?: return
    val top = safeTop + margin
    val fits = r.top >= top && r.bottom <= usableBottom &&
        maxOf(r.top - top, usableBottom - r.bottom) >= roomForText
    if (fits) return
    val by = r.top - top
    if (motion) scroller.animateScrollBy(by) else scroller.scrollBy(by)
}

/**
 * Puts the text box right under the lit-up area, or above it when there's more space above.
 * The box only gets the room next to the area (its text scrolls if that's not enough), so the area
 * stays in view. When there's very little room (like with very big text), the box still gets up to
 * [MIN_SHARE] of the screen and sits at the screen's edge, covering only the far end of the area.
 */
@Composable
private fun TipPlacement(hole: Rect?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val insets = WindowInsets.safeDrawing
    Layout(content = content, modifier = modifier.fillMaxSize()) { measurables, constraints ->
        val side = 16.dp.roundToPx()
        val gap = 12.dp.roundToPx()
        val top = insets.getTop(density) + side
        val bottom = constraints.maxHeight - insets.getBottom(density) - side
        val usable = (bottom - top).coerceAtLeast(0)
        val width = (constraints.maxWidth - side * 2).coerceAtMost(560.dp.roundToPx())

        val below = if (hole == null) 0 else bottom - (hole.bottom.toInt() + gap)
        val above = if (hole == null) 0 else (hole.top.toInt() - gap) - top
        val goBelow = below >= above
        val room = if (goBelow) below else above
        val maxHeight = if (hole == null) usable else maxOf(room, (usable * MIN_SHARE).toInt()).coerceAtMost(usable)

        val card = measurables.first().measure(
            constraints.copy(minWidth = width, maxWidth = width, minHeight = 0, maxHeight = maxHeight.coerceAtLeast(0)),
        )
        val x = (constraints.maxWidth - card.width) / 2
        val y = when {
            hole == null -> (constraints.maxHeight - card.height) / 2
            goBelow -> if (card.height <= below) hole.bottom.toInt() + gap else bottom - card.height
            else -> if (card.height <= above) hole.top.toInt() - gap - card.height else top
        }.coerceIn(top, (bottom - card.height).coerceAtLeast(top))
        layout(constraints.maxWidth, constraints.maxHeight) { card.place(x, y) }
    }
}

/** The most of the screen the text box may cover when there's little room next to the lit-up area. */
private const val MIN_SHARE = 0.45f

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TipCard(
    art: (@Composable () -> Unit)?,
    title: String,
    text: String,
    folded: Boolean,
    onFoldedChange: ((Boolean) -> Unit)?,
    voice: Boolean,
    onVoiceChange: (Boolean) -> Unit,
    number: Int,
    total: Int,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
) {
    val last = number == total
    Surface(
        shape = RoundedCornerShape(20.dp),
        // The glass theme's panels are see-through, which would be hard to read over the dark layer
        color = if (LocalGlass.current) Color.White.copy(alpha = 0.96f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = panelBorder(),
        shadowElevation = 8.dp,
    ) {
        // The step number and the buttons always stay in view. When the text is too long for the screen
        // (like with very big text), only the middle part gets shorter and can be scrolled.
        val scroll = rememberScrollState()
        LaunchedEffect(number) { scroll.scrollTo(0) }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AText(
                    "Step $number of $total",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                // Turns reading out loud on and off (on to start with)
                IconToggleButton(
                    checked = voice,
                    onCheckedChange = onVoiceChange,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        painterResource(if (voice) R.drawable.ic_volume else R.drawable.ic_volume_off),
                        contentDescription = "Read the tour out loud",
                        tint = if (voice) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                // Folds the box down to this one line (and opens it again), to see what's behind it
                if (onFoldedChange != null) {
                    IconButton(onClick = { onFoldedChange(!folded) }, modifier = Modifier.size(48.dp)) {
                        Icon(
                            painterResource(R.drawable.ic_expand),
                            contentDescription = if (folded) "Show the tour text" else "Hide the tour text to see the screen",
                            // Points down to fold away, up to open again
                            modifier = Modifier.rotate(if (folded) 180f else 0f),
                        )
                    }
                }
            }
            if (folded) return@Column
            Column(
                Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(scroll)
                    // Screen readers read each new step out loud
                    .semantics { liveRegion = LiveRegionMode.Polite },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                art?.invoke()
                AText(
                    title,
                    // The welcome gets a bigger title
                    style = if (art != null) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
                    modifier = Modifier.semantics { heading() },
                )
                AText(text, style = MaterialTheme.typography.bodyLarge)
            }
            // A line under the text while there's more to scroll to, so it's clear the text goes on
            if (scroll.canScrollForward) {
                HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outline)
            }
            // Wraps onto a second line when the text is very big
            FlowRow(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (!last) {
                    TextButton(onClick = onSkip, modifier = Modifier.heightIn(min = 48.dp)) { AText("Skip") }
                }
                if (number > 1) {
                    OutlinedButton(onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) { AText("Back") }
                }
                Button(onClick = onNext, modifier = Modifier.heightIn(min = 48.dp)) {
                    AText(if (last) "Done" else "Next")
                }
            }
        }
    }
}
