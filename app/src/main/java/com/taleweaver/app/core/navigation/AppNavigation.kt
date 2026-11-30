package com.taleweaver.app.core.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import authNavGraph
import com.taleweaver.app.core.util.ApiResult
import com.taleweaver.app.home.presentation.HomeScreen
import com.taleweaver.app.splash.domain.usecases.AuthState
import com.taleweaver.app.splash.presentation.TaleWeaverSplash

@Composable
fun AppNavigation(authState: ApiResult<AuthState>) {
    val isStarting = authState is ApiResult.Loading

    Box(modifier = Modifier.fillMaxSize()) {
        if (!isStarting) {
            val startDestination = if (
                authState is ApiResult.Success && authState.data == AuthState.AUTHENTICATED
            ) AppDestination.HOME_SCREEN else AppDestination.AUTH_FLOW

            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { fadeIn(tween(220)) },
                exitTransition = { fadeOut(tween(150)) }
            ) {
                authNavGraph(navController)
                composable(AppDestination.HOME_SCREEN) {
                    HomeScreen(rootNavController = navController)
                }
            }
        }

        AnimatedVisibility(
            visible = isStarting,
            exit = fadeOut(tween(190))
        ) {
            TaleWeaverSplash()
        }
    }
}
