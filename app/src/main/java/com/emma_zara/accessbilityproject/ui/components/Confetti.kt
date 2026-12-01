package com.emma_zara.accessbilityproject.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/** One bit of confetti. Changed in place every frame (there are a lot of them). */
private class Piece(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var angle: Float,
    val spin: Float,
    var flip: Float,
    val flipSpeed: Float,
    val sway: Float,
    val color: Color,
    val w: Float,
    val h: Float,
    val round: Boolean,
    val delay: Float,
)

/**
 * Two party poppers going off in the bottom corners: confetti shoots up toward the middle of the
 * screen, slows down, then flutters and spins as it falls and fades away. Plays once.
 * Just decoration: it doesn't take taps and screen readers skip it.
 */
@Composable
fun ConfettiBurst(modifier: Modifier = Modifier, colors: List<Color> = Spectrum.dropLast(1)) {
    val density = LocalDensity.current
    var size by remember { mutableStateOf(IntSize.Zero) }
    val pieces = remember { mutableListOf<Piece>() }
    var frame by remember { mutableLongStateOf(0L) }   // read while drawing, so each frame redraws
    var alpha by remember { mutableStateOf(1f) }

    LaunchedEffect(size) {
        if (size == IntSize.Zero) return@LaunchedEffect
        val dp = density.density
        val rnd = Random(System.nanoTime())
        pieces.clear()
        // Left popper fires up and to the right, right popper up and to the left. A second smaller
        // pop follows a moment later.
        for (side in listOf(-1f, 1f)) {
            repeat(90) { i ->
                val second = i >= 60
                val angle = (rnd.nextFloat() * 28f + 58f) * (PI / 180).toFloat()   // 58..86 degrees up
                val speed = (rnd.nextFloat() * 700f + 950f) * dp * (if (second) 0.8f else 1f)
                val startX = if (side < 0) -8f * dp else size.width + 8f * dp
                pieces += Piece(
                    x = startX,
                    y = size.height * 0.82f,
                    vx = -side * cos(angle) * speed,
                    vy = -sin(angle) * speed,
                    angle = rnd.nextFloat() * 360f,
                    spin = (rnd.nextFloat() - 0.5f) * 720f,
                    flip = rnd.nextFloat() * 6.28f,
                    flipSpeed = rnd.nextFloat() * 8f + 4f,
                    sway = rnd.nextFloat() * 6.28f,
                    color = colors[rnd.nextInt(colors.size)],
                    w = (rnd.nextFloat() * 5f + 6f) * dp,
                    h = (rnd.nextFloat() * 6f + 9f) * dp,
                    round = rnd.nextFloat() < 0.25f,
                    delay = if (second) 0.35f + rnd.nextFloat() * 0.1f else rnd.nextFloat() * 0.08f,
                )
            }
        }
        val gravity = 1500f * dp
        val fallSpeed = 170f * dp   // confetti flutters down slowly, like paper
        var start = -1L
        var last = 0L
        while (true) {
            val now = withFrameNanos { it }
            if (start < 0) { start = now; last = now }
            val dt = ((now - last) / 1e9f).coerceAtMost(0.05f)
            val time = (now - start) / 1e9f
            last = now
            for (p in pieces) {
                if (time < p.delay) continue
                p.vy += gravity * dt
                // Air slows it down; once falling, it only drifts down slowly and sways side to side
                p.vx *= exp(-1.6f * dt)
                if (p.vy > fallSpeed) p.vy = fallSpeed
                p.x += (p.vx + sin(time * 3f + p.sway) * 40f * dp) * dt
                p.y += p.vy * dt
                p.angle += p.spin * dt
                p.flip += p.flipSpeed * dt
            }
            alpha = (1f - (time - 3.2f) / 1.2f).coerceIn(0f, 1f)
            frame++
            if (alpha <= 0f) break
        }
        pieces.clear()
    }

    Canvas(
        modifier
            .onSizeChanged { if (size == IntSize.Zero) size = it }
            .clearAndSetSemantics {},
    ) {
        frame   // redraw on every frame
        if (alpha <= 0f) return@Canvas
        for (p in pieces) {
            if (p.y < -50f && p.vy > 0f) continue
            // Squashing it sideways as it turns over makes it look like a flat piece of paper flipping
            val turn = abs(cos(p.flip)).coerceAtLeast(0.15f)
            val color = p.color.copy(alpha = alpha)
            withTransform({
                rotate(p.angle, Offset(p.x, p.y))
                scale(turn, 1f, Offset(p.x, p.y))
            }) {
                if (p.round) {
                    drawCircle(color, radius = p.w / 2f, center = Offset(p.x, p.y))
                } else {
                    drawRect(color, topLeft = Offset(p.x - p.w / 2f, p.y - p.h / 2f), size = Size(p.w, p.h))
                }
            }
        }
    }
}

/**
 * The picture at the top of the welcome box: a striped party popper with rainbow streamers curling
 * out of it and little dots of confetti. The streamers draw themselves out and the dots pop in
 * (everything is just shown, already finished, when motion is off).
 */
@Composable
fun WelcomeArt(motion: Boolean, modifier: Modifier = Modifier) {
    val pop = remember { Animatable(if (motion) 0f else 1f) }
    val streamers = remember { Animatable(if (motion) 0f else 1f) }
    val dots = remember { Animatable(if (motion) 0f else 1f) }
    LaunchedEffect(motion) {
        if (!motion) return@LaunchedEffect
        launch { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)) }
        delay(120)
        launch { streamers.animateTo(1f, tween(800, easing = FastOutSlowInEasing)) }
        delay(350)
        dots.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessLow))
    }
    val colors = Spectrum.dropLast(1)

    Canvas(
        modifier
            .fillMaxWidth()
            .height(112.dp)
            .clearAndSetSemantics {},
    ) {
        val w = size.width
        val h = size.height
        val u = h / 112f   // one "unit" so the drawing keeps its shape at any size
        // The popper's mouth, aiming up and to the right
        val mouth = Offset(w / 2f - 34f * u, h - 46f * u)

        // Streamers: wavy curves fanning out of the mouth, drawn from the popper outward
        val curves = listOf(
            Triple(Offset(-46f, -40f), Offset(-20f, -70f), Offset(-62f, -62f)),
            Triple(Offset(-6f, -58f), Offset(16f, -40f), Offset(4f, -92f)),
            Triple(Offset(30f, -64f), Offset(40f, -20f), Offset(70f, -80f)),
            Triple(Offset(60f, -30f), Offset(80f, -60f), Offset(112f, -46f)),
            Triple(Offset(70f, 6f), Offset(100f, -24f), Offset(128f, -4f)),
        )
        val measure = PathMeasure()
        curves.forEachIndexed { i, (c1, c2, end) ->
            val path = Path().apply {
                moveTo(mouth.x, mouth.y)
                cubicTo(
                    mouth.x + c1.x * u, mouth.y + c1.y * u,
                    mouth.x + c2.x * u, mouth.y + c2.y * u,
                    mouth.x + end.x * u, mouth.y + end.y * u,
                )
            }
            measure.setPath(path, false)
            val part = Path()
            measure.getSegment(0f, measure.length * streamers.value, part, true)
            drawPath(part, colors[(i * 2) % colors.size], style = Stroke(width = 5f * u, cap = StrokeCap.Round))
        }

        // Dots and little squares of confetti popping in around the streamers
        val bits = listOf(
            Offset(-70f, -20f), Offset(-30f, -88f), Offset(28f, -96f), Offset(92f, -86f),
            Offset(140f, -40f), Offset(120f, 20f), Offset(-56f, -78f), Offset(56f, -50f),
        )
        bits.forEachIndexed { i, b ->
            val s = (dots.value * 1.6f - i * 0.08f).coerceIn(0f, 1f)
            if (s <= 0f) return@forEachIndexed
            val c = Offset(mouth.x + b.x * u, mouth.y + b.y * u)
            val color = colors[(i * 3 + 1) % colors.size]
            if (i % 2 == 0) {
                drawCircle(color, radius = 4.5f * u * s, center = c)
            } else {
                rotate(30f * i, c) {
                    drawRect(color, topLeft = Offset(c.x - 4f * u * s, c.y - 4f * u * s), size = Size(8f * u * s, 8f * u * s))
                }
            }
        }

        // The popper: a cone pointing down-left, with stripes, that bounces in
        val scale = 0.6f + 0.4f * pop.value
        withTransform({
            rotate(45f, mouth)
            scale(scale, scale, mouth)
        }) {
            val len = 62f * u
            val half = 20f * u
            val cone = Path().apply {
                moveTo(mouth.x - half, mouth.y)
                lineTo(mouth.x + half, mouth.y)
                lineTo(mouth.x, mouth.y + len)
                close()
            }
            drawPath(cone, colors[4])
            // Diagonal stripes, kept inside the cone
            for (k in 1..3) {
                val t = k / 4f
                val y = mouth.y + len * t
                val halfHere = half * (1f - t)
                drawLine(
                    colors[2],
                    Offset(mouth.x - halfHere, y),
                    Offset(mouth.x + halfHere, y - 8f * u * (1f - t)),
                    strokeWidth = 5f * u * (1f - t * 0.5f),
                    cap = StrokeCap.Round,
                )
            }
            // The rim of the opening
            drawOval(colors[0], topLeft = Offset(mouth.x - half, mouth.y - 5f * u), size = Size(half * 2, 10f * u))
        }
    }
}
