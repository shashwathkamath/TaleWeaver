package com.taleweaver.app.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class HomeTabs(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    object AllTales : HomeTabs(
        "all_listings",
        "Discover",
        Icons.Filled.AutoStories
    )

    object SearchBooks : HomeTabs(
        "search",
        "Search",
        Icons.Filled.Search
    )

    object CreateTale : HomeTabs(
        "create_listing",
        "Sell",
        Icons.Filled.AddCircleOutline
    )

    object Settings : HomeTabs(
        "my_account",
        "Account",
        Icons.Filled.PersonOutline
    )

    object Cart : HomeTabs(
        "cart",
        "Cart",
        Icons.Filled.ShoppingCart
    )
}