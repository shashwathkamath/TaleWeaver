package com.taleweaver.app.home.presentation

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.taleweaver.app.cart.presentation.CartEvent
import com.taleweaver.app.cart.presentation.CartViewModel
import com.taleweaver.app.core.navigation.AppDestination
import com.taleweaver.app.core.navigation.HomeTabs
import com.taleweaver.app.core.util.UiEvent
import com.taleweaver.app.cart.presentation.CartScreen
import com.taleweaver.app.home.account.presentation.AccountScreen
import com.taleweaver.app.home.account.presentation.UserProfileScreen
import com.taleweaver.app.home.account.presentation.MyListingsScreen
import com.taleweaver.app.home.feed.presentation.FeedScreen
import com.taleweaver.app.home.listingDetail.presentation.screens.ListingDetailScreen
import com.taleweaver.app.home.search.presentation.SearchScreen
import com.taleweaver.app.home.sell.presentation.SellScreen
import com.taleweaver.app.rating.presentation.PostCheckoutRatingScreen
import timber.log.Timber

val baseTabs = listOf(
    HomeTabs.AllTales,
    HomeTabs.SearchBooks,
    HomeTabs.CreateTale,
    HomeTabs.Settings
)

// Child screens apply their own insets below the floating navigation bar.
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    rootNavController: androidx.navigation.NavController
) {
    val tabNavController = rememberNavController()
    val cartViewModel: CartViewModel = hiltViewModel()
    val cartItems by cartViewModel.cartItems.collectAsStateWithLifecycle()
    val cartItemCount by cartViewModel.cartItemCount.collectAsStateWithLifecycle()

    // Dynamic tabs list based on cart state
    val tabs = remember(cartItemCount) {
        if (cartItemCount > 0) {
            baseTabs + HomeTabs.Cart
        } else {
            baseTabs
        }
    }

    val tabBarHeight = 68.dp
    val tabBarShape = RoundedCornerShape(28.dp)

    val snackbarHostState = remember { SnackbarHostState() }

    // Tab bar visibility state
    var isTabBarVisible by remember { mutableStateOf(true) }

    // Always show tab bar when cart has items
    LaunchedEffect(cartItemCount) {
        if (cartItemCount > 0) {
            isTabBarVisible = true
        }
    }

    // Listen for cart events (snackbar notifications)
    LaunchedEffect(key1 = true) {
        cartViewModel.eventFlow.collect { event ->
            when (event) {
                is UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(message = event.message)
                }
            }
        }
    }

    // Get system navigation bar height (for Samsung/Android devices with bottom nav buttons)
    val navigationBarPadding =
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // Add base padding + system navigation bar padding
    val bottomPadding = 12.dp + navigationBarPadding

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AnimatedVisibility(
                visible = isTabBarVisible,
                enter = slideInVertically(tween(240)) { it / 2 } + fadeIn(tween(160)),
                exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(140))
            ) {
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth()
                        .widthIn(max = 560.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = bottomPadding)
                        .height(tabBarHeight)
                        .shadow(6.dp, tabBarShape)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, tabBarShape)
                        .clip(tabBarShape),
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    tonalElevation = 0.dp
                ) {
                    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
                    val currentDestination = navBackStackEntry?.destination

                    tabs.forEach { screen ->
                        // Animate the cart tab when it appears
                        val isCartTab = screen == HomeTabs.Cart

                        NavigationBarItem(
                            icon = {
                                if (isCartTab && cartItemCount > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                            ) {
                                                Text(text = cartItemCount.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            screen.icon,
                                            contentDescription = null,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                } else {
                                    Icon(
                                        screen.icon,
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            },
                            label = {
                                Text(
                                    screen.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                            alwaysShowLabel = true,
                            onClick = {
                                val isAlreadySelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true

                                if (isAlreadySelected && screen == HomeTabs.AllTales) {
                                    // If already on Home tab and not at feed screen, pop to feed
                                    if (currentDestination?.route != AppDestination.FEED_SCREEN) {
                                        tabNavController.navigate(AppDestination.FEED_SCREEN) {
                                            popUpTo(AppDestination.FEED_SCREEN) { inclusive = true }
                                        }
                                    }
                                } else {
                                    // Navigate to the tab
                                    tabNavController.navigate(screen.route) {
                                        popUpTo(tabNavController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) {
        NavHost(
            navController = tabNavController,
            startDestination = HomeTabs.AllTales.route,
            enterTransition = { fadeIn(tween(190)) },
            exitTransition = { fadeOut(tween(140)) }
        ) {
            navigation(
                startDestination = AppDestination.FEED_SCREEN,
                route = HomeTabs.AllTales.route
            ) {
                composable(route = AppDestination.FEED_SCREEN) {
                    FeedScreen(
                        onListingClick = { listingId ->
                            Timber.d("Listing clicked: $listingId")
                            tabNavController.navigate("${AppDestination.LISTING_DETAIL_SCREEN}/$listingId")
                        }
                    )
                }
                composable(
                    route = "${AppDestination.LISTING_DETAIL_SCREEN}/{${AppDestination.ARG_LISTING_ID}}",
                    arguments = listOf(navArgument(AppDestination.ARG_LISTING_ID) {
                        type = NavType.StringType
                    })
                ) {
                    ListingDetailScreen(
                        onNavigateUp = { tabNavController.navigateUp() },
                        onAddToCart = { listing ->
                            cartViewModel.onEvent(CartEvent.AddToCart(listing))
                        },
                        onSellerClick = { sellerId ->
                            Timber.d("Seller clicked: $sellerId")
                            tabNavController.navigate("${AppDestination.USER_PROFILE_SCREEN}/$sellerId")
                        }
                    )
                }
                composable(
                    route = "${AppDestination.USER_PROFILE_SCREEN}/{${AppDestination.ARG_USER_ID}}",
                    arguments = listOf(navArgument(AppDestination.ARG_USER_ID) {
                        type = NavType.StringType
                    })
                ) { backStackEntry ->
                    val userId = backStackEntry.arguments?.getString(AppDestination.ARG_USER_ID) ?: ""
                    UserProfileScreen(
                        userId = userId,
                        onNavigateUp = { tabNavController.navigateUp() },
                        onListingClick = { listingId ->
                            tabNavController.navigate("${AppDestination.LISTING_DETAIL_SCREEN}/$listingId")
                        },
                        onViewAllListingsClick = {
                            tabNavController.navigate("${AppDestination.USER_LISTINGS_SCREEN}/$userId")
                        }
                    )
                }
                composable(
                    route = "${AppDestination.USER_LISTINGS_SCREEN}/{${AppDestination.ARG_USER_ID}}",
                    arguments = listOf(navArgument(AppDestination.ARG_USER_ID) {
                        type = NavType.StringType
                    })
                ) { backStackEntry ->
                    val userId = backStackEntry.arguments?.getString(AppDestination.ARG_USER_ID) ?: ""
                    // We need to get the username from the back stack or state
                    // For now, we'll use a placeholder and fetch it in the screen
                    com.taleweaver.app.home.account.presentation.UserListingsScreen(
                        userId = userId,
                        username = "User", // Will be loaded by the screen
                        onNavigateUp = { tabNavController.navigateUp() },
                        onListingClick = { listingId ->
                            tabNavController.navigate("${AppDestination.LISTING_DETAIL_SCREEN}/$listingId")
                        }
                    )
                }
            }
            composable(HomeTabs.SearchBooks.route) {
                SearchScreen(
                    onListingClick = { listingId ->
                        Timber.d("Search listing clicked: $listingId")
                        tabNavController.navigate("${AppDestination.LISTING_DETAIL_SCREEN}/$listingId")
                    }
                )
            }
            composable(HomeTabs.CreateTale.route) {
                SellScreen(
                    onCameraStateChanged = { isInCamera ->
                        // Hide tab bar when in camera, show when not (unless cart forces it visible)
                        if (cartItemCount == 0) {
                            isTabBarVisible = !isInCamera
                        }
                    }
                )
            }
            composable(HomeTabs.Settings.route) {
                AccountScreen(
                    navController = rootNavController,
                    onListingClick = { listingId ->
                        tabNavController.navigate("${AppDestination.LISTING_DETAIL_SCREEN}/$listingId")
                    },
                    onViewAllListingsClick = {
                        tabNavController.navigate(AppDestination.MY_LISTINGS_SCREEN)
                    },
                    onBottomNavVisibilityChange = { visible ->
                        isTabBarVisible = visible
                    }
                )
            }
            composable(HomeTabs.Cart.route) {
                // Listen for checkout events
                LaunchedEffect(key1 = true) {
                    cartViewModel.checkoutEventFlow.collect { event ->
                        when (event) {
                            is com.taleweaver.app.cart.presentation.CartUiEvent.CheckoutSuccess -> {
                                tabNavController.navigate(HomeTabs.AllTales.route) {
                                    popUpTo(HomeTabs.AllTales.route) { inclusive = true }
                                }
                            }
                            is com.taleweaver.app.cart.presentation.CartUiEvent.CheckoutError -> {
                                snackbarHostState.showSnackbar(event.message)
                            }
                        }
                    }
                }

                CartScreen(
                    onItemClick = { listingId ->
                        tabNavController.navigate("${AppDestination.LISTING_DETAIL_SCREEN}/$listingId")
                    },
                    onCheckout = {
                        cartViewModel.onEvent(CartEvent.Checkout)
                    }
                )
            }
            composable(AppDestination.MY_LISTINGS_SCREEN) {
                MyListingsScreen(
                    onNavigateUp = { tabNavController.navigateUp() },
                    onListingClick = { listingId ->
                        tabNavController.navigate("${AppDestination.LISTING_DETAIL_SCREEN}/$listingId")
                    },
                    onEditListing = { listingId ->
                        // TODO: Navigate to edit screen
                        Timber.d("Edit listing: $listingId")
                    }
                )
            }
            composable(AppDestination.POST_CHECKOUT_RATING_SCREEN) {
                val ratingViewModel: com.taleweaver.app.rating.presentation.RatingViewModel = hiltViewModel()

                PostCheckoutRatingScreen(
                    cartItems = cartItems,
                    onRatingSubmitted = { sellerId, rating, comment ->
                        ratingViewModel.submitRating(sellerId, rating, comment)
                        Timber.d("Rating submitted for seller $sellerId: $rating - $comment")
                    },
                    onSkipRatings = {
                        cartViewModel.onEvent(CartEvent.ClearCart)
                        tabNavController.navigate(HomeTabs.AllTales.route) {
                            popUpTo(HomeTabs.AllTales.route) { inclusive = true }
                        }
                    },
                    onFinish = {
                        cartViewModel.onEvent(CartEvent.ClearCart)
                        tabNavController.navigate(HomeTabs.AllTales.route) {
                            popUpTo(HomeTabs.AllTales.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}