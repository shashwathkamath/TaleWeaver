package com.taleweaver.app.home.feed.presentation.components

import android.content.res.Configuration
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.taleweaver.app.core.util.Strings
import com.taleweaver.app.ui.theme.TaleWeaverTheme

@Composable
internal fun FeedLoadingGrid(
    columns: GridCells,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "listingPlaceholders")
    val opacity by transition.animateFloat(
        initialValue = 0.66f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "placeholderOpacity"
    )

    LazyVerticalGrid(
        columns = columns,
        modifier = modifier.clearAndSetSemantics {
            contentDescription = Strings.Loading.BOOKS
            progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
        },
        contentPadding = contentPadding,
        userScrollEnabled = false,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(6) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(modifier = Modifier.graphicsLayer { alpha = opacity }) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.8f)
                            .background(colors.surfaceContainerHigh)
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlaceholderLine(0.90f, Modifier.height(15.dp))
                        PlaceholderLine(0.58f, Modifier.height(15.dp))
                        PlaceholderLine(0.76f, Modifier.height(11.dp))
                        PlaceholderLine(0.49f, Modifier.height(9.dp))
                        PlaceholderLine(0.38f, Modifier.padding(top = 4.dp).height(20.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderLine(fraction: Float, modifier: Modifier) {
    Box(
        modifier
            .fillMaxWidth(fraction)
            .clip(MaterialTheme.shapes.extraSmall)
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
    )
}

@Preview(name = "Loading listings", widthDp = 390, heightDp = 660)
@Preview(
    name = "Loading listings dark",
    widthDp = 390,
    heightDp = 660,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun FeedLoadingGridPreview() {
    TaleWeaverTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            FeedLoadingGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(18.dp),
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
