@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.lunaris.dolby.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.launch
import org.lunaris.dolby.R
import org.lunaris.dolby.utils.HapticFeedbackHelper
import org.lunaris.dolby.utils.rememberHapticFeedback

private class HeroPalette(
    val body: Color,
    val face: Color,
    val band: Color,
    val glow: Color,
    val blush: Color,
)

private class HeroOrb(val x: Float, val y: Float, val radius: Float, val phase: Float, val sway: Float)

private class HeroNote(val x: Float, val speed: Float, val offset: Float, val size: Float)

private val heroOrbs = listOf(
    HeroOrb(0.14f, 0.30f, 0.34f, 0.00f, 0.05f),
    HeroOrb(0.86f, 0.24f, 0.30f, 0.35f, 0.06f),
    HeroOrb(0.70f, 0.78f, 0.38f, 0.62f, 0.05f),
    HeroOrb(0.22f, 0.86f, 0.26f, 0.81f, 0.04f),
)

private val heroNotes = listOf(
    HeroNote(0.12f, 2f, 0.00f, 1.0f),
    HeroNote(0.26f, 3f, 0.40f, 0.8f),
    HeroNote(0.78f, 2f, 0.55f, 1.1f),
    HeroNote(0.90f, 3f, 0.15f, 0.9f),
    HeroNote(0.36f, 2f, 0.75f, 0.7f),
    HeroNote(0.66f, 4f, 0.30f, 0.8f),
)

@Composable
fun DolbyHeroBanner(
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = rememberHapticFeedback()
    val scope = rememberCoroutineScope()
    val scheme = MaterialTheme.colorScheme

    val intensity by animateFloatAsState(
        targetValue = if (enabled) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessLow),
        label = "hero_intensity",
    )
    val sky by animateColorAsState(
        targetValue = if (enabled) scheme.primaryContainer else scheme.surfaceContainerHigh,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "hero_sky",
    )

    val transition = rememberInfiniteTransition(label = "hero_motion")
    val drift = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 9000, easing = LinearEasing)),
        label = "hero_drift",
    )
    val beat = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 560, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "hero_beat",
    )

    val palette = HeroPalette(
        body = scheme.primary,
        face = scheme.onPrimary,
        band = scheme.inverseSurface,
        glow = scheme.primary,
        blush = scheme.error,
    )
    val card = scheme.surfaceContainerLow

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = card,
    ) {
        Column(
            modifier = Modifier.toggleable(
                value = enabled,
                role = Role.Switch,
                onValueChange = {
                    scope.launch { haptic.performHaptic(HapticFeedbackHelper.HapticIntensity.CLICK) }
                    onEnabledChange(it)
                },
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .background(Brush.verticalGradient(listOf(sky, card))),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawHeroScene(
                        t = drift.value,
                        beat = beat.value,
                        intensity = intensity,
                        palette = palette,
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp)
                        .size(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = card.copy(alpha = 0.72f),
                ) {
                    DolbyLogo(
                        modifier = Modifier.padding(10.dp),
                        leftColor = scheme.onSurface,
                        rightColor = scheme.primary,
                    )
                }

                AnimatedWaveformBanner(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(40.dp)
                        .graphicsLayer { alpha = 0.55f },
                    barColor = scheme.primary,
                    accentColor = scheme.primary,
                    barCount = 40,
                    animated = enabled,
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = stringResource(R.string.dolby_enable),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                    )
                    Text(
                        text = stringResource(if (enabled) R.string.dolby_on else R.string.dolby_off),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = if (enabled) scheme.primary else scheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = enabled,
                    onCheckedChange = null,
                    colors = oneUiSwitchColors(),
                )
            }
        }
    }
}

private fun DrawScope.drawHeroScene(
    t: Float,
    beat: Float,
    intensity: Float,
    palette: HeroPalette,
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val tau = (2.0 * PI).toFloat()
    val cx = w / 2f
    val cy = h * 0.5f
    val r = h * 0.2f
    val squash = beat * intensity

    heroOrbs.forEach { orb ->
        val a = (t + orb.phase) * tau
        val ox = (orb.x + sin(a) * orb.sway) * w
        val oy = (orb.y + sin(a * 2f + 1f) * orb.sway) * h
        val orbR = orb.radius * w * (1f + 0.06f * squash)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.glow.copy(alpha = 0.10f + 0.22f * intensity),
                    Color.Transparent,
                ),
                center = Offset(ox, oy),
                radius = orbR,
            ),
            radius = orbR,
            center = Offset(ox, oy),
        )
    }

    for (i in 0 until 3) {
        val p = (t * 6f + i / 3f) % 1f
        val ringR = r * 1.35f + p * w * 0.34f
        drawCircle(
            color = palette.glow.copy(alpha = (1f - p) * 0.34f * intensity),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx()),
        )
    }

    heroNotes.forEachIndexed { index, note ->
        val prog = (t * note.speed + note.offset) % 1f
        val nx = note.x * w + sin((prog * 2f + index) * PI.toFloat()) * 10.dp.toPx()
        val ny = h * (1.02f - prog * 0.9f)
        val alpha = (sin(prog * PI.toFloat()) * 0.75f * intensity).coerceIn(0f, 1f)
        val nr = 4.dp.toPx() * note.size
        val c = palette.glow.copy(alpha = alpha)
        drawCircle(color = c, radius = nr, center = Offset(nx, ny))
        drawLine(
            color = c,
            start = Offset(nx + nr * 0.9f, ny),
            end = Offset(nx + nr * 0.9f, ny - nr * 3.4f),
            strokeWidth = 1.6.dp.toPx() * note.size,
            cap = StrokeCap.Round,
        )
    }

    val shadowWidth = r * 1.6f * (1f - 0.1f * squash)
    drawOval(
        color = Color.Black.copy(alpha = 0.10f),
        topLeft = Offset(cx - shadowWidth / 2f, cy + r * 1.18f),
        size = Size(shadowWidth, r * 0.22f),
    )

    val blinking = (t * 3f) % 1f > 0.94f
    val eyeOpen = if (blinking || intensity < 0.4f) 0.14f else 1f

    translate(top = -7.dp.toPx() * squash) {
        scale(
            scaleX = 1f + 0.045f * squash,
            scaleY = 1f - 0.06f * squash,
            pivot = Offset(cx, cy + r),
        ) {
            drawCircle(color = palette.body, radius = r, center = Offset(cx, cy))
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = r * 0.28f,
                center = Offset(cx - r * 0.38f, cy - r * 0.46f),
            )

            drawArc(
                color = palette.band,
                startAngle = 198f,
                sweepAngle = 144f,
                useCenter = false,
                topLeft = Offset(cx - r * 1.1f, cy - r * 1.1f),
                size = Size(r * 2.2f, r * 2.2f),
                style = Stroke(width = r * 0.13f, cap = StrokeCap.Round),
            )
            val cupTop = cy - r * 0.34f - r * 0.31f
            drawRoundRect(
                color = palette.band,
                topLeft = Offset(cx - r * 1.045f - r * 0.16f, cupTop),
                size = Size(r * 0.32f, r * 0.62f),
                cornerRadius = CornerRadius(r * 0.16f, r * 0.16f),
            )
            drawRoundRect(
                color = palette.band,
                topLeft = Offset(cx + r * 1.045f - r * 0.16f, cupTop),
                size = Size(r * 0.32f, r * 0.62f),
                cornerRadius = CornerRadius(r * 0.16f, r * 0.16f),
            )

            val eyeY = cy + r * 0.02f
            val dx = r * 0.34f
            val eyeR = r * 0.095f
            for (side in listOf(-1f, 1f)) {
                drawOval(
                    color = palette.face,
                    topLeft = Offset(cx + side * dx - eyeR, eyeY - eyeR * eyeOpen),
                    size = Size(eyeR * 2f, eyeR * 2f * eyeOpen),
                )
                drawCircle(
                    color = palette.blush.copy(alpha = 0.28f * intensity),
                    radius = r * 0.12f,
                    center = Offset(cx + side * r * 0.6f, eyeY + r * 0.26f),
                )
            }

            val sweep = 10f + 128f * intensity
            drawArc(
                color = palette.face,
                startAngle = 90f - sweep / 2f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(cx - r * 0.2f, eyeY + r * 0.12f),
                size = Size(r * 0.4f, r * 0.34f),
                style = Stroke(width = r * 0.07f, cap = StrokeCap.Round),
            )
        }
    }
}
