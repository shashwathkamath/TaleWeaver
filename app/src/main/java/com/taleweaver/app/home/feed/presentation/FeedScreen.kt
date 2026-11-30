package com.taleweaver.app.home.feed.presentation

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taleweaver.app.core.components.BookLoadingIndicator
import com.taleweaver.app.core.components.TaleWeaverScaffold
import com.taleweaver.app.core.components.TopBars.AppBarType
import com.taleweaver.app.core.util.Strings
import com.taleweaver.app.genres.domain.model.Genre
import com.taleweaver.app.genres.presentation.components.GenreFilterRow
import com.taleweaver.app.home.feed.domain.model.Listing
import com.taleweaver.app.home.feed.presentation.components.FeedLoadingGrid
import com.taleweaver.app.home.feed.presentation.components.ListingItem
import com.taleweaver.app.ui.theme.TaleWeaverTheme

@Composable
internal fun FeedScreen(
    viewmodel: FeedViewModel = hiltViewModel(),
    onListingClick: (String) -> Unit,
) {
    val uiState by viewmodel.uiState.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Load feed once on first composition — not on every tab switch
    LaunchedEffect(Unit) {
        viewmodel.loadInitialFeed()
    }

    uiState.error?.let { error ->
        LaunchedEffect(error) {
            snackbarHostState.showSnackbar(message = error)
        }
    }
    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisibleItemIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                val totalItemsCount = layoutInfo.totalItemsCount
                val threshold = 3

                if (totalItemsCount > 0 && lastVisibleItemIndex >= totalItemsCount - 1 - threshold) {
                    if (!uiState.isLoading && !uiState.isLoadingMore && !uiState.endReached) {
                        viewmodel.onEvent(FeedEvent.LoadMore)
                    }
                }
            }
    }

    FeedScreenContent(
        uiState = uiState,
        gridState = gridState,
        snackbarHostState = snackbarHostState,
        onListingClick = { listingId -> onListingClick(listingId) },
        onGenreToggle = { genreId -> viewmodel.onEvent(FeedEvent.OnGenreToggle(genreId)) }
    )
}

@Composable
internal fun FeedScreenContent(
    uiState: FeedScreenState,
    gridState: LazyGridState,
    snackbarHostState: SnackbarHostState,
    onListingClick: (String) -> Unit,
    onGenreToggle: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val navInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomClearance = 96.dp + navInset
    val minimumCardWidth = 156.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
    val columns = GridCells.Adaptive(minimumCardWidth)
    val gridModifier = Modifier.widthIn(max = 880.dp).fillMaxSize()
    val gridPadding = PaddingValues(
        start = 18.dp,
        end = 18.dp,
        top = 10.dp,
        bottom = bottomClearance
    )

    TaleWeaverScaffold(
        appBarType = AppBarType.Default(Strings.Titles.TALE_WEAVER),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = Strings.Titles.LATEST_LISTINGS,
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onBackground,
                modifier = Modifier
                    .widthIn(max = 880.dp)
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp)
                    .semantics { heading() }
            )

            if (uiState.availableGenres.isNotEmpty()) {
                GenreFilterRow(
                    genres = uiState.availableGenres,
                    selectedGenreId = uiState.selectedGenreId,
                    onGenreToggle = onGenreToggle,
                    modifier = Modifier.widthIn(max = 880.dp),
                    genresWithCounts = uiState.genresWithCounts
                )
            }

            if (uiState.isLoading && uiState.listings.isEmpty()) {
                FeedLoadingGrid(
                    columns = columns,
                    modifier = gridModifier,
                    contentPadding = gridPadding
                )
            } else if (uiState.listings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp, end = 24.dp, bottom = bottomClearance),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = colors.primaryContainer,
                            contentColor = colors.onPrimaryContainer
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoStories,
                                contentDescription = null,
                                modifier = Modifier.padding(18.dp).size(32.dp)
                            )
                        }
                        Text(
                            text = Strings.EmptyStates.NO_LISTINGS,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        uiState.selectedGenreId?.let { selectedGenre ->
                            TextButton(onClick = { onGenreToggle(selectedGenre) }) {
                                Text(Strings.Buttons.CLEAR_FILTER)
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = columns,
                    state = gridState,
                    modifier = gridModifier,
                    contentPadding = gridPadding,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(uiState.listings, key = { it.id }) { listing ->
                        ListingItem(
                            listing = listing,
                            onListingClick = onListingClick,
                            isOwnListing = listing.sellerId == uiState.currentUserId
                        )
                    }
                    if (uiState.isLoadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                BookLoadingIndicator(label = Strings.Loading.MORE_BOOKS)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Discover", widthDp = 390, heightDp = 780, showBackground = true)
@Preview(
    name = "Discover dark",
    widthDp = 390,
    heightDp = 780,
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun FeedScreenPreview() {
    TaleWeaverTheme {
        FeedScreenContent(
            uiState = FeedScreenState(
                availableGenres = listOf(
                    Genre(id = "fantasy", displayName = "Fantasy"),
                    Genre(id = "classics", displayName = "Classics"),
                    Genre(id = "mystery", displayName = "Mystery")
                ),
                listings = listOf(
                    Listing(
                        id = "1",
                        title = "The Name of the Wind",
                        author = "Patrick Rothfuss",
                        price = 12.50,
                        sellerUsername = "BookwormReader"
                    ),
                    Listing(
                        id = "2",
                        title = "Pride and Prejudice",
                        author = "Jane Austen",
                        price = 8.00,
                        sellerUsername = "PaperbackFan"
                    )
                )
            ),
            gridState = rememberLazyGridState(),
            snackbarHostState = remember { SnackbarHostState() },
            onListingClick = {},
            onGenreToggle = {}
        )
    }
}
