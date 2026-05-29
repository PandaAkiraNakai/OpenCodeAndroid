package io.github.pandaakira.opencodeandroid.ui.themes

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import io.github.pandaakira.opencodeandroid.ui.theme.LocalOpenCodeColors
import io.github.pandaakira.opencodeandroid.ui.theme.OpenCodeThemeData
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ThemedBackground(
    theme: OpenCodeThemeData,
    modifier: Modifier = Modifier,
) {
    val colors = LocalOpenCodeColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        when (theme.backgroundEffect) {
            "matrixRain" -> MatrixRainEffect(colors.green.copy(alpha = 0.15f), colors.onSurface.copy(alpha = 0.08f))
        }
    }
}

@Composable
private fun MatrixRainEffect(
    headColor: Color,
    trailColor: Color,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "matrix")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "time",
    )

    val columns = remember { List(40) { Random.nextFloat() * 2f + 0.5f } }
    val speeds = remember { List(40) { Random.nextFloat() * 0.5f + 0.3f } }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val charHeight = 20f
        val charWidth = size.width / columns.size

        columns.forEachIndexed { colIndex, offset ->
            val speed = speeds[colIndex]
            val y = ((time * speed + offset * 100f) % (size.height + charHeight * 10)) - charHeight * 5

            drawCircle(
                color = headColor,
                radius = 3f,
                center = Offset(colIndex * charWidth + charWidth / 2, y),
            )

            for (i in 1..8) {
                val trailY = y - i * charHeight
                if (trailY > 0 && trailY < size.height) {
                    drawCircle(
                        color = trailColor.copy(alpha = trailColor.alpha * (1f - i / 8f)),
                        radius = 2f,
                        center = Offset(colIndex * charWidth + charWidth / 2, trailY),
                    )
                }
            }
        }
    }
}
