package edu.virginia.cs4720.finalproject

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

private val rainbowColors = listOf(
    Color(0xFFFF3158),
    Color(0xFFFFA629),
    Color(0xFFFFFF45),
    Color(0xFF45F08A),
    Color(0xFF39D9FF),
    Color(0xFF8B55FF),
    Color(0xFFFF4ED8),
    Color(0xFFFF3158)
)

fun Modifier.rainbowHoverOutline(): Modifier = composed {
    var hovered by remember { mutableStateOf(false) }
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(hovered) {
        if (hovered) {
            while (isActive) {
                rotation.animateTo(
                    targetValue = rotation.value + 360f,
                    animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
                )
            }
        } else {
            rotation.snapTo(0f)
        }
    }

    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                when (awaitPointerEvent().type) {
                    PointerEventType.Enter -> hovered = true
                    PointerEventType.Exit -> hovered = false
                }
            }
        }
    }.drawWithContent {
        drawContent()
        if (hovered) {
            val outerStroke = 9.dp.toPx()
            val middleStroke = 5.dp.toPx()
            val innerStroke = 2.dp.toPx()
            val inset = outerStroke / 2f
            val borderSize = androidx.compose.ui.geometry.Size(
                width = (size.width - outerStroke).coerceAtLeast(0f),
                height = (size.height - outerStroke).coerceAtLeast(0f)
            )
            val center = Offset(size.width / 2f, size.height / 2f)
            val brush = Brush.sweepGradient(rainbowColors, center)
            rotate(rotation.value % 360f, pivot = center) {
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(inset, inset),
                    size = borderSize,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    alpha = 0.16f,
                    style = Stroke(width = outerStroke)
                )
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(inset, inset),
                    size = borderSize,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    alpha = 0.42f,
                    style = Stroke(width = middleStroke)
                )
                drawRoundRect(
                    brush = brush,
                    topLeft = Offset(inset, inset),
                    size = borderSize,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(width = innerStroke)
                )
            }
        }
    }
}
