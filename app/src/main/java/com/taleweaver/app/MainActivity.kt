package com.taleweaver.app

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.colorResource
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taleweaver.app.core.navigation.AppNavigation
import com.taleweaver.app.core.util.ApiResult
import com.taleweaver.app.splash.presentation.AuthViewModel
import com.taleweaver.app.ui.theme.TaleWeaverTheme
import dagger.hilt.android.AndroidEntryPoint

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen().setOnExitAnimationListener { provider ->
            provider.view.animate()
                .alpha(0f)
                .setDuration(160L)
                .withEndAction { provider.remove() }
                .start()
        }

        super.onCreate(savedInstanceState)

        setContent {
            TaleWeaverTheme {
                val authState by authViewModel.authState.collectAsStateWithLifecycle()
                val launchColor = colorResource(R.color.launch_background).toArgb()
                val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant.toArgb()
                val systemBarStyle = if (authState is ApiResult.Loading) {
                    SystemBarStyle.dark(launchColor)
                } else {
                    SystemBarStyle.auto(lightScrim = surfaceVariant, darkScrim = surfaceVariant)
                }

                SideEffect {
                    enableEdgeToEdge(
                        statusBarStyle = systemBarStyle,
                        navigationBarStyle = systemBarStyle
                    )
                }

                AppNavigation(authState = authState)
            }
        }
    }
}
