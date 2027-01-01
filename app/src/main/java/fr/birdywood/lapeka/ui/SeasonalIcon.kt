package fr.birdywood.lapeka.ui

/*
    Adapted from Metrolist (shared/ui/components/HomeTitle.kt) (v14.2.1) — seasonal logo decoration.
    https://github.com/MetrolistGroup/Metrolist
*/

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant
import kotlinx.coroutines.delay
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

enum class HolidaySeason {
    CHRISTMAS,
    NEW_YEAR,
    HALLOWEEN,
    VALENTINE,
}

private fun holidaySeason(date: LocalDate): HolidaySeason? {
    val month = date.month.number
    val day = date.day
    return when {
        // New Year: Dec 31 - Jan 1
        (month == 12 && day == 31) || (month == 1 && day == 1) -> HolidaySeason.NEW_YEAR
        // Christmas: all of December
        month == 12 -> HolidaySeason.CHRISTMAS
        // Valentine's Day: Feb 1 - Feb 14
        month == 2 && day <= 14 -> HolidaySeason.VALENTINE
        // Halloween: Oct 15 - Nov 1
        (month == 10 && day >= 15) || (month == 11 && day == 1) -> HolidaySeason.HALLOWEEN
        else -> null
    }
}

private fun currentDate(now: Instant, timeZone: TimeZone): LocalDate =
    now.toLocalDateTime(timeZone).date

private fun durationUntilNextMidnight(date: LocalDate, now: Instant, timeZone: TimeZone): Duration {
    val nextMidnight = date.plus(1, DateTimeUnit.DAY).atStartOfDayIn(timeZone)
    val remaining = nextMidnight - now
    return if (remaining.isPositive()) remaining else Duration.ZERO
}

@Composable
fun rememberHolidaySeason(timeZone: TimeZone = TimeZone.currentSystemDefault()): HolidaySeason? {
    var date by remember(timeZone) {
        mutableStateOf(currentDate(Clock.System.now(), timeZone))
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(lifecycle, timeZone) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val now = Clock.System.now()
                val today = currentDate(now, timeZone)
                date = today
                delay(durationUntilNextMidnight(today, now, timeZone))
            }
        }
    }

    return holidaySeason(date)
}

@Composable
fun SeasonalLogo(
    logo: Painter,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    season: HolidaySeason? = rememberHolidaySeason(),
    reducedMotion: Boolean = false,
) {
    val colorScheme = MaterialTheme.colorScheme
    val tint = when (season) {
        HolidaySeason.CHRISTMAS -> DarkIce
        HolidaySeason.NEW_YEAR -> colorScheme.primary
        HolidaySeason.HALLOWEEN -> LeafGolden
        HolidaySeason.VALENTINE -> HeartBlush
        null -> colorScheme.onSurface
    }
    val onDark = LocalContentColor.current.luminance() > 0.5f
    val snow = if (onDark) LightIce else DarkIce
    val sparks = listOf(colorScheme.primary, colorScheme.tertiary, if (onDark) LightGold else DarkGold)

    val progress = remember(season) { Animatable(0f) }
    LaunchedEffect(season, reducedMotion) {
        if (season == null || reducedMotion) {
            progress.snapTo(1f)
        } else {
            progress.animateTo(1f, tween(EFFECT_MILLIS, easing = LinearEasing))
        }
    }

    //val hat = remember { hatPath() }
    val fallingLeaves = remember(season) { generateFallingLeaves(50) }
    val floatingHearts = remember(season) { generateFloatingHearts(20) }

    Canvas(modifier = modifier.size(size)) {
        with(logo) { draw(this@Canvas.size, colorFilter = ColorFilter.tint(tint)) }

        when (season) {
            HolidaySeason.CHRISTMAS -> drawSnow(progress.value, snow)
            HolidaySeason.NEW_YEAR -> drawFireworks(progress.value, sparks)
            HolidaySeason.HALLOWEEN -> drawFallingLeaves(progress.value, fallingLeaves)
            HolidaySeason.VALENTINE -> drawFloatingHearts(progress.value, floatingHearts)
            null -> Unit
        }
        //if (season == HolidaySeason.CHRISTMAS) drawHat(hat)
    }
}

private const val EFFECT_MILLIS = 6_000
private const val LOGO_UNITS = 1000f
private const val RESTING_BURST = 0.55f

private val LightIce = Color(0xFFCFE8FF)
private val DarkIce = Color(0xFF4A8FC7)
private val LightGold = Color(0xFFFFD166)
private val DarkGold = Color(0xFFB27A00)
private val HatRed = Color(0xFFD32F2F)
private val HatTrim = Color(0xFFFAF7F2)
private val HatOutline = Color(0xFF7F1D1D)

// Realistic autumn leaf colors
private val LeafCrimson = Color(0xFFB22222)   // deep red maple
private val LeafBurntOrange = Color(0xFFCC5500) // burnt orange
private val LeafGolden = Color(0xFFDAA520)     // golden yellow
private val LeafChestnut = Color(0xFF6B4226)   // chestnut brown
private val LeafAmber = Color(0xFFFF8C00)      // amber
private val LeafRust = Color(0xFF8B3A0F)       // deep rust
private val LeafStem = Color(0xFF4A2E12)       // dark brown stem

// Valentine's Day heart colors
private val HeartCrimson = Color(0xFFDC143C)
private val HeartPink = Color(0xFFFF69B4)
private val HeartRose = Color(0xFFFF1493)
private val HeartBlush = Color(0xFFFFB6C1)

/*
private fun hatPath(): Path =
    Path().apply {
        moveTo(420f, 170f)
        cubicTo(430f, 0f, 520f, -130f, 650f, -120f)
        cubicTo(740f, -110f, 800f, -40f, 815f, 50f)
        cubicTo(770f, 0f, 730f, -5f, 690f, 10f)
        cubicTo(715f, 60f, 725f, 110f, 725f, 170f)
        close()
    }

private fun DrawScope.drawHat(hat: Path) {
    withTransform({
        scale(size.width / LOGO_UNITS, size.height / LOGO_UNITS, Offset.Zero)
        rotate(-8f, Offset(560f, 170f))
    }) {
        val outline = Stroke(width = 28f)
        val brimTopLeft = Offset(385f, 125f)
        val brimSize = Size(375f, 100f)
        val brimCorner = CornerRadius(50f)
        val pompom = Offset(815f, 65f)
        drawPath(hat, HatRed)
        drawPath(hat, HatOutline, style = outline)
        drawRoundRect(HatOutline, brimTopLeft, brimSize, brimCorner, style = outline)
        drawRoundRect(HatTrim, brimTopLeft, brimSize, brimCorner)
        drawCircle(HatOutline, 55f, pompom, style = outline)
        drawCircle(HatTrim, 55f, pompom)
    }
}
*/

private class Snowflake(
    val x: Float,
    val y: Float,
    val radius: Float,
    val falls: Int,
)

private val Snowflakes =
    listOf(
        Snowflake(0.06f, 0.16f, 2.6f, 2),
        Snowflake(-0.06f, 0.78f, 1.8f, 2),
        Snowflake(1.02f, 0.10f, 1.8f, 3),
        Snowflake(0.90f, 0.50f, 2.6f, 1),
        Snowflake(0.80f, 0.86f, 2.1f, 2),
    )

private fun DrawScope.drawSnow(
    progress: Float,
    color: Color,
) {
    val top = -0.35f
    val height = 1.6f
    Snowflakes.forEach { flake ->
        val y = top + (flake.y - top + progress * flake.falls * height).mod(height)
        val edge = minOf(y - top, top + height - y) / 0.2f
        val sway = 0.05f * sin(progress * flake.falls * 2f * PI.toFloat())
        val center = Offset((flake.x + sway) * size.width, y * size.height)
        repeat(3) { arm ->
            val angle = PI.toFloat() * (arm / 3f + 0.5f)
            val reach = Offset(cos(angle), sin(angle)) * flake.radius.dp.toPx()
            drawLine(
                color = color,
                start = center - reach,
                end = center + reach,
                strokeWidth = 0.9.dp.toPx(),
                cap = StrokeCap.Round,
                alpha = edge.coerceIn(0f, 1f),
            )
        }
    }
}

private class Firework(
    val center: Offset,
    val radius: Float,
    val rays: Int,
    val color: Int,
    val start: Float,
    val end: Float,
    val rests: Boolean = false,
)

private val Fireworks =
    listOf(
        Firework(Offset(1.02f, 0.14f), 0.34f, 9, 2, 0f, 0.28f),
        Firework(Offset(0.02f, 0.24f), 0.30f, 8, 1, 0.14f, 0.42f),
        Firework(Offset(1.08f, 0.72f), 0.28f, 8, 0, 0.30f, 0.58f),
        Firework(Offset(0.20f, 0.12f), 0.32f, 9, 2, 0.46f, 0.74f),
        Firework(Offset(0.98f, 0.10f), 0.34f, 9, 2, 0.62f, 0.90f, rests = true),
        Firework(Offset(0.02f, 0.28f), 0.26f, 8, 1, 0.70f, 0.96f, rests = true),
        Firework(Offset(1.0f, 0.70f), 0.22f, 7, 0, 0.76f, 1f, rests = true),
    )

private fun DrawScope.drawFireworks(
    progress: Float,
    colors: List<Color>,
) {
    Fireworks.forEach { firework ->
        val elapsed = ((progress - firework.start) / (firework.end - firework.start)).coerceIn(0f, 1f)
        val burst = if (firework.rests) elapsed * RESTING_BURST else elapsed
        if (burst <= 0f || burst >= 1f) return@forEach
        val radius = firework.radius * size.width
        val center = Offset(firework.center.x * size.width, firework.center.y * size.height)
        val head = 1f - (1f - burst) * (1f - burst)
        val tail = burst * burst
        val alpha = ((1f - burst) / 0.4f).coerceAtMost(1f)
        repeat(firework.rays) { ray ->
            val angle = 2f * PI.toFloat() * ray / firework.rays - PI.toFloat() / 2f
            val direction = Offset(cos(angle), sin(angle)) * radius
            drawLine(
                color = colors[firework.color],
                start = center + direction * tail.coerceAtLeast(0.25f * head),
                end = center + direction * head,
                strokeWidth = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                alpha = alpha,
            )
        }
    }
}

// --- Halloween: falling autumn leaves that accumulate on the floor ---

private data class FallingLeaf(
    val startX: Float,       // normalized x at top (0-1)
    val size: Float,         // leaf size in px
    val fallStart: Float,    // progress (0-1) at which this leaf begins falling
    val fallDuration: Float, // portion of progress it takes to reach the floor
    val restX: Float,        // normalized x where it lands on the floor
    val restYOffset: Float,  // small y variation at the floor
    val colorIndex: Int,
    val rotationSpeed: Float,
    val swayAmount: Float,
)

/**
 * Generates [count] random falling leaves. Every leaf is guaranteed to land
 * on the floor before the animation ends (fallStart + fallDuration <= 1.0).
 */
private fun generateFallingLeaves(count: Int, random: Random = Random.Default): List<FallingLeaf> {
    return List(count) {
        val fallStart = random.nextFloat() * 0.85f
        val maxDuration = 1.0f - fallStart
        val fallDuration = (0.1f + random.nextFloat() * 0.3f).coerceAtMost(maxDuration)
        FallingLeaf(
            startX = random.nextFloat(),
            size = 6f + random.nextFloat() * 14f,
            fallStart = fallStart,
            fallDuration = fallDuration,
            restX = random.nextFloat(),
            restYOffset = (random.nextFloat() - 0.5f) * 0.06f,
            colorIndex = random.nextInt(6),
            rotationSpeed = (random.nextFloat() - 0.5f) * 3f,
            swayAmount = 0.04f + random.nextFloat() * 0.05f,
        )
    }
}

private fun DrawScope.drawFallingLeaves(progress: Float, leaves: List<FallingLeaf>) {
    val leafColors = listOf(LeafCrimson, LeafBurntOrange, LeafGolden, LeafChestnut, LeafAmber, LeafRust)
    val floorY = 0.92f // normalized y of the floor (near bottom)
    val topY = -0.15f  // leaves start slightly above the canvas

    leaves.forEach { leaf ->
        val color = leafColors[leaf.colorIndex % leafColors.size]
        val restY = floorY + leaf.restYOffset

        if (progress < leaf.fallStart) {
            // Not yet falling — wait above the canvas
            return@forEach
        }

        val fallProgress = ((progress - leaf.fallStart) / leaf.fallDuration).coerceIn(0f, 1f)

        if (fallProgress >= 1f) {
            // Leaf has landed — rest on the floor
            val center = Offset(leaf.restX * size.width, restY * size.height)
            drawLeaf(center, leaf.size, 0f, color, 1f)
        } else {
            // Leaf is falling
            val eased = fallProgress * fallProgress // accelerate as it falls
            val y = topY + (restY - topY) * eased
            val sway = leaf.swayAmount * sin(fallProgress * 6f * PI.toFloat()) * (1f - fallProgress)
            val x = leaf.startX + (leaf.restX - leaf.startX) * fallProgress + sway
            val center = Offset(x * size.width, y * size.height)
            val rotation = leaf.rotationSpeed * fallProgress * 360f
            val alpha = minOf(fallProgress * 4f, 1f) // fade in quickly
            drawLeaf(center, leaf.size, rotation, color, alpha)
        }
    }
}

private fun DrawScope.drawLeaf(
    center: Offset,
    leafSize: Float,
    rotation: Float,
    color: Color,
    alpha: Float,
) {
    withTransform({
        rotate(rotation, center)
    }) {
        drawOval(
            color = color,
            topLeft = Offset(center.x - leafSize / 2, center.y - leafSize / 4),
            size = Size(leafSize, leafSize / 2),
            alpha = alpha,
        )
        // Leaf stem
        drawLine(
            color = LeafStem,
            start = Offset(center.x, center.y - leafSize / 4),
            end = Offset(center.x, center.y - leafSize / 2),
            strokeWidth = 1.5.dp.toPx(),
            alpha = alpha,
        )
    }
}

// --- Valentine's Day: hearts rising then settling scattered around the logo ---

private data class FloatingHeart(
    val startX: Float,       // normalized x at the bottom
    val size: Float,         // heart size in px
    val riseStart: Float,    // progress at which this heart starts rising
    val riseDuration: Float, // portion of progress to reach its rest position
    val restX: Float,        // normalized x where it comes to rest (around the logo)
    val restY: Float,        // normalized y where it comes to rest (around the logo)
    val colorIndex: Int,
    val driftAmount: Float,  // horizontal sway while rising
    val phaseOffset: Float,  // phase for sway/pulse
)

/**
 * Generates [count] random hearts. Each heart rises from below the canvas and
 * comes to rest scattered in a ring around the logo (avoiding the center where
 * the icon is). riseStart + riseDuration <= 1.0 so all hearts settle in time.
 */
private fun generateFloatingHearts(count: Int, random: Random = Random.Default): List<FloatingHeart> {
    return List(count) {
        val riseStart = random.nextFloat() * 0.6f
        val maxDuration = 1.0f - riseStart
        val riseDuration = (0.2f + random.nextFloat() * 0.3f).coerceAtMost(maxDuration)
        // Rest position: scattered in a ring around the center (the logo),
        // at radius 0.38-0.58 from center so hearts stay off the icon itself.
        val angle = random.nextFloat() * 2f * PI.toFloat()
        val radius = 0.38f + random.nextFloat() * 0.20f
        val restX = (0.5f + radius * cos(angle)).coerceIn(0.05f, 0.95f)
        val restY = (0.5f + radius * sin(angle)).coerceIn(0.05f, 0.95f)
        FloatingHeart(
            startX = random.nextFloat(),
            size = 6f + random.nextFloat() * 8f,
            riseStart = riseStart,
            riseDuration = riseDuration,
            restX = restX,
            restY = restY,
            colorIndex = random.nextInt(4),
            driftAmount = 0.03f + random.nextFloat() * 0.05f,
            phaseOffset = random.nextFloat() * 2f * PI.toFloat(),
        )
    }
}

private fun DrawScope.drawFloatingHearts(progress: Float, hearts: List<FloatingHeart>) {
    val heartColors = listOf(HeartCrimson, HeartPink, HeartRose, HeartBlush)
    val bottomY = 1.15f  // hearts start below the canvas

    hearts.forEach { heart ->
        val color = heartColors[heart.colorIndex % heartColors.size]

        if (progress < heart.riseStart) return@forEach

        val riseProgress = ((progress - heart.riseStart) / heart.riseDuration).coerceIn(0f, 1f)

        if (riseProgress >= 1f) {
            // Heart has settled around the logo — rest with a gentle pulse
            val pulse = 1f + 0.08f * sin(progress * 4f * PI.toFloat() + heart.phaseOffset)
            val center = Offset(heart.restX * size.width, heart.restY * size.height)
            drawHeart(center, heart.size * pulse, color, 1f)
        } else {
            // Heart is rising, decelerating as it approaches its rest position
            val eased = 1f - (1f - riseProgress) * (1f - riseProgress)
            val y = bottomY + (heart.restY - bottomY) * eased
            val sway = heart.driftAmount * sin(riseProgress * 4f * PI.toFloat() + heart.phaseOffset) * (1f - riseProgress)
            val x = heart.startX + (heart.restX - heart.startX) * riseProgress + sway
            val center = Offset(x * size.width, y * size.height)
            val alpha = minOf(riseProgress * 4f, 1f) // fade in quickly
            val pulse = 1f + 0.1f * sin(riseProgress * 6f * PI.toFloat() + heart.phaseOffset)
            drawHeart(center, heart.size * pulse, color, alpha)
        }
    }
}

private fun DrawScope.drawHeart(center: Offset, heartSize: Float, color: Color, alpha: Float) {
    val s = heartSize
    val path = Path().apply {
        // Bottom tip
        moveTo(center.x, center.y + s * 0.4f)
        // Left lobe
        cubicTo(
            center.x - s * 0.6f, center.y - s * 0.1f,
            center.x - s * 0.6f, center.y - s * 0.6f,
            center.x - s * 0.3f, center.y - s * 0.6f,
        )
        cubicTo(
            center.x - s * 0.12f, center.y - s * 0.6f,
            center.x, center.y - s * 0.4f,
            center.x, center.y - s * 0.25f,
        )
        // Right lobe
        cubicTo(
            center.x, center.y - s * 0.4f,
            center.x + s * 0.12f, center.y - s * 0.6f,
            center.x + s * 0.3f, center.y - s * 0.6f,
        )
        cubicTo(
            center.x + s * 0.6f, center.y - s * 0.6f,
            center.x + s * 0.6f, center.y - s * 0.1f,
            center.x, center.y + s * 0.4f,
        )
        close()
    }
    drawPath(path, color = color, alpha = alpha)
}