package com.taleweaver.app.splash.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.taleweaver.app.R
import com.taleweaver.app.core.components.BookPageMark
import com.taleweaver.app.core.util.Strings
import com.taleweaver.app.ui.theme.TaleWeaverTheme

@Composable
internal fun TaleWeaverSplash() {
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing)
        )
    }

    val paper = colorResource(R.color.launch_paper)
    val gold = colorResource(R.color.launch_gold)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colorResource(R.color.launch_background))
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate }
    ) {
        val viewportHeight = maxHeight
        val compact = viewportHeight < 400.dp
        val markSize = if (compact) 92.dp else 132.dp

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    // Keep the mark aligned with the system splash icon when the wordmark fits.
                    val roomBelow = (viewportHeight.toPx() - size.height).coerceAtLeast(0f) / 2f
                    translationY = ((size.height - markSize.toPx()) / 2f)
                        .coerceIn(0f, roomBelow)
                }
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp)
        ) {
            BookPageMark(
                paper = paper,
                accent = gold,
                progress = { reveal.value },
                modifier = Modifier.size(markSize)
            )
            Text(
                text = Strings.Titles.TALE_WEAVER,
                modifier = Modifier.graphicsLayer {
                    alpha = 0.8f + reveal.value * 0.2f
                    translationY = 6.dp.toPx() * (1f - reveal.value)
                },
                color = paper,
                style = MaterialTheme.typography.displaySmall.copy(fontFamily = FontFamily.Serif),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(name = "Launch", widthDp = 390, heightDp = 780)
@Preview(name = "Compact launch", widthDp = 640, heightDp = 320, fontScale = 1.5f)
@Composable
private fun TaleWeaverSplashPreview() {
    TaleWeaverTheme {
        TaleWeaverSplash()
    }
}
