package fr.birdywood.lapeka.ui

/*
    Adapted from Metrolist (shared/ui/components/HomeTitle.kt) — seasonal logo decoration.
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
}

private fun holidaySeason(date: LocalDate): HolidaySeason? {
    val month = date.month.number
    return when {
        (month == 12 && date.day == 31) || (month == 1 && date.day == 1) -> HolidaySeason.NEW_YEAR
        month == 12 -> HolidaySeason.CHRISTMAS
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
    val tint = colorScheme.primary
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

    val hat = remember { hatPath() }

    Canvas(modifier = modifier.size(size)) {
        when (season) {
            HolidaySeason.CHRISTMAS -> drawSnow(progress.value, snow)
            HolidaySeason.NEW_YEAR -> drawFireworks(progress.value, sparks)
            null -> Unit
        }
        with(logo) { draw(this@Canvas.size, colorFilter = ColorFilter.tint(tint)) }
        if (season == HolidaySeason.CHRISTMAS) drawHat(hat)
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
        Snowflake(1.16f, 0.50f, 2.6f, 2),
        Snowflake(0.88f, 0.86f, 2.1f, 2),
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
        Firework(Offset(1.10f, 0.70f), 0.22f, 7, 0, 0.76f, 1f, rests = true),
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