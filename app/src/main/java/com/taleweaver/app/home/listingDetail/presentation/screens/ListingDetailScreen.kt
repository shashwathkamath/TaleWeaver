package com.taleweaver.app.home.listingDetail.presentation.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taleweaver.app.cart.presentation.CartViewModel
import com.taleweaver.app.home.feed.domain.model.BookCondition
import com.taleweaver.app.home.feed.domain.model.Listing
import com.taleweaver.app.home.listingDetail.presentation.ListingDetailState
import com.taleweaver.app.home.listingDetail.presentation.ListingDetailViewModel
import com.taleweaver.app.core.components.TaleWeaverScaffold
import com.taleweaver.app.core.components.TopBars.AppBarType
import com.taleweaver.app.core.components.BookLoadingIndicator
import com.taleweaver.app.core.util.Strings
import com.taleweaver.app.home.listingDetail.presentation.components.ListingDetails

@Composable
fun ListingDetailScreen(
    viewModel: ListingDetailViewModel = hiltViewModel(),
    cartViewModel: CartViewModel = hiltViewModel(),
    onNavigateUp: () -> Unit,
    onAddToCart: (Listing) -> Unit,
    onSellerClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Get the listing ID from the current state
    val listingId = uiState.listing?.id ?: ""
    val isInCart by cartViewModel.isItemInCart(listingId).collectAsStateWithLifecycle(initialValue = false)

    ListingDetailContent(
        uiState = uiState,
        isInCart = isInCart,
        isOwnListing = uiState.isOwnListing,
        onNavigateUp = onNavigateUp,
        onAddToCart = onAddToCart,
        onSellerClick = onSellerClick
    )
}


@Composable
private fun ListingDetailContent(
    uiState: ListingDetailState,
    isInCart: Boolean,
    isOwnListing: Boolean,
    onNavigateUp: () -> Unit,
    onAddToCart: (Listing) -> Unit,
    onSellerClick: (String) -> Unit
) {
    TaleWeaverScaffold(
        appBarType = AppBarType.Default(Strings.Titles.LISTING_DETAILS),
        navigationIcon = {
            IconButton(onClick = onNavigateUp) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = Strings.ContentDescriptions.BACK
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading -> {
                    BookLoadingIndicator(label = Strings.Loading.BOOK_DETAILS)
                }

                uiState.error != null -> {
                    Text(
                        text = Strings.Formats.errorMessage(uiState.error),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                uiState.listing != null -> {
                    ListingDetails(
                        listing = uiState.listing,
                        isInCart = isInCart,
                        isOwnListing = isOwnListing,
                        onAddToCart = { onAddToCart(uiState.listing) },
                        onSellerClick = { sellerId ->
                            // Only navigate to user profile if it's not the current user's listing
                            if (!isOwnListing) {
                                onSellerClick(sellerId)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ListingDetailContentLoadingPreview() {
    ListingDetailContent(
        uiState = ListingDetailState(isLoading = true),
        isInCart = false,
        isOwnListing = false,
        onNavigateUp = {},
        onAddToCart = {},
        onSellerClick = {}
    )
}

// Preview for the success state
@Preview(showBackground = true)
@Composable
fun ListingDetailContentSuccessPreview() {
    val dummyListing = Listing(
        title = "Project Hail Mary",
        author = "Andy Weir",
        price = 15.00,
        condition = BookCondition.LIKE_NEW,
        description = "A thrilling sci-fi novel about a lone astronaut on a mission to save humanity. Read once, in excellent condition.",
        sellerUsername = "SciFiSteve"
    )
    ListingDetailContent(
        uiState = ListingDetailState(listing = dummyListing),
        isInCart = false,
        isOwnListing = false,
        onNavigateUp = {},
        onAddToCart = {},
        onSellerClick = {}
    )
}