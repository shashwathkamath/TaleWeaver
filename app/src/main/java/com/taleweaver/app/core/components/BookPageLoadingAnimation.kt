package com.taleweaver.app.core.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

private val leftPage = PathParser()
    .parsePathString("M12,29 C25,26 38,30 48,37 L48,77 C37,70 25,67 12,71 Z")
    .toPath()
private val rightPage = PathParser()
    .parsePathString("M52,37 C62,30 75,26 88,29 L88,71 C75,67 63,70 52,77 Z")
    .toPath()
private val bookmark = PathParser()
    .parsePathString("M72,28 L81,28 L81,47 L76.5,43 L72,47 Z")
    .toPath()

@Composable
internal fun BookPageMark(
    paper: Color,
    accent: Color,
    progress: () -> Float,
    modifier: Modifier = Modifier
) {
    val leaf = remember { Path() }
    Canvas(modifier) {
        val unit = size.minDimension / 100f
        scale(unit, pivot = Offset.Zero) {
            drawPath(leftPage, paper)
            drawPath(rightPage, paper, alpha = 0.88f)
            drawPath(bookmark, accent)

            val turn = progress()
            if (turn > 0f && turn < 1f) {
                val angle = turn * Math.PI
                val fold = (36 * cos(angle)).toFloat()
                val lift = (14 * sin(angle)).toFloat()
                leaf.apply {
                    rewind()
                    moveTo(50f, 38f)
                    quadraticTo(50f + fold * 0.55f, 25f - lift, 50f + fold, 29f - lift)
                    lineTo(50f + fold, 70f - lift)
                    quadraticTo(50f + fold * 0.55f, 65f - lift, 50f, 77f)
                    close()
                }
                drawPath(leaf, accent, alpha = (sin(angle) * 0.95).toFloat())
            }
        }
    }
}

@Composable
fun BookPageLoadingAnimation(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val transition = rememberInfiniteTransition(label = "bookPageTurn")
    val cycle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1_150, easing = LinearEasing)),
        label = "pageTurnProgress"
    )

    BookPageMark(
        paper = color,
        accent = color.copy(alpha = 0.68f),
        progress = { FastOutSlowInEasing.transform((cycle / 0.7f).coerceAtMost(1f)) },
        modifier = modifier.size(size).semantics {
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        }
    )
}

/**
 * Simpler dots animation alternative - three dots bouncing like turning pages
 */
@Composable
fun BookDotsLoadingAnimation(
    modifier: Modifier = Modifier,
    dotSize: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    spacing: Dp = 4.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "dotsAnimation")

    val dot1Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )

    val dot2Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing, delayMillis = 100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )

    val dot3Offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing, delayMillis = 200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Canvas(modifier = modifier.size(dotSize * 3 + spacing * 2, dotSize * 2)) {
        val maxBounce = dotSize.toPx()
        val dotRadius = dotSize.toPx() / 2
        val spacingPx = spacing.toPx()

        // Draw three dots
        listOf(dot1Offset, dot2Offset, dot3Offset).forEachIndexed { index, offset ->
            val x = dotRadius + (index * (dotSize.toPx() + spacingPx))
            val y = size.height / 2 - (offset * maxBounce)

            drawCircle(
                color = color,
                radius = dotRadius,
                center = Offset(x, y)
            )
        }
    }
}
