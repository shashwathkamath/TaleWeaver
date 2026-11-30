package com.taleweaver.app.login.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Email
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taleweaver.app.core.components.BookPageLoadingAnimation
import com.taleweaver.app.core.components.ButtonVariant
import com.taleweaver.app.core.components.TaleWeaverButton
import com.taleweaver.app.core.components.TaleWeaverScaffold
import com.taleweaver.app.core.components.TaleWeaverTextField
import com.taleweaver.app.core.components.TopBars.AppBarType
import com.taleweaver.app.core.navigation.NavigationEvent
import com.taleweaver.app.core.util.Strings
import com.taleweaver.app.ui.theme.TaleWeaverTheme

@Composable
fun LoginScreen(
    viewmodel: LoginScreenViewmodel = hiltViewModel(),
    onNavigateToSignUp: () -> Unit,
    onNavigateToOtp: (email: String) -> Unit
) {
    val uiState by viewmodel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewmodel.navigationEvent.collect { event ->
            when (event) {
                is NavigationEvent.NavigateToOtp -> onNavigateToOtp(event.email)
                else -> {}
            }
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewmodel.onEvent(LoginUiEvent.ErrorDismissed)
        }
    }

    TaleWeaverScaffold(
        appBarType = AppBarType.None,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        LoginScreenContent(
            email = uiState.email,
            isLoading = uiState.isLoading,
            isButtonEnabled = uiState.isButtonEnabled,
            onEvent = viewmodel::onEvent,
            onNavigateToSignUp = onNavigateToSignUp,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
internal fun LoginScreenContent(
    email: String,
    isLoading: Boolean,
    isButtonEnabled: Boolean,
    onEvent: (LoginUiEvent) -> Unit,
    onNavigateToSignUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 440.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoStories,
                        contentDescription = null,
                        modifier = Modifier.padding(18.dp).size(30.dp)
                    )
                }
                Text(
                    text = Strings.Titles.TALE_WEAVER,
                    style = MaterialTheme.typography.displaySmall,
                    color = colors.onBackground
                )
                Text(
                    text = Strings.Messages.WELCOME_BACK,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant
                )
            }

            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TaleWeaverTextField(
                        value = email,
                        onValueChange = { onEvent(LoginUiEvent.OnEmailChange(it)) },
                        label = Strings.Labels.EMAIL,
                        leadingIcon = Icons.Default.Email,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onEvent(LoginUiEvent.SendCodeButtonPress)
                            }
                        )
                    )

                    Text(
                        text = "We'll send a one-time code to your inbox.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )

                    TaleWeaverButton(
                        onClick = { onEvent(LoginUiEvent.SendCodeButtonPress) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = isButtonEnabled && !isLoading,
                        variant = ButtonVariant.Primary
                    ) {
                        if (isLoading) {
                            BookPageLoadingAnimation(
                                size = 24.dp,
                                color = colors.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Send code",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = Strings.Messages.NEW_TO_TALEWEAVER,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                TextButton(onClick = onNavigateToSignUp) {
                    Text(
                        text = Strings.Buttons.CREATE_ACCOUNT,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Preview(name = "Sign in", widthDp = 390, heightDp = 740, showBackground = true)
@Composable
private fun LoginScreenPreview() {
    TaleWeaverTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            LoginScreenContent(
                email = "reader@example.com",
                isLoading = false,
                isButtonEnabled = true,
                onEvent = {},
                onNavigateToSignUp = {}
            )
        }
    }
}
