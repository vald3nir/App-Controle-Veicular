package com.vald3nir.controleveicular.presentation.features.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.BuildConfig
import com.vald3nir.controleveicular.presentation.main.startMainActivity
import com.vald3nir.toolkit.auth.presentation.AuthScreen
import com.vald3nir.toolkit.designsystem.components.containers.ToolkitBackground
import com.vald3nir.toolkit.designsystem.components.containers.ToolkitGradientBackground
import com.vald3nir.toolkit.designsystem.theme.providers.LocalGradientColors

@Composable
internal fun AuthScreen(viewModel: AuthViewModel = hiltViewModel()) {
    val userAuthenticated by viewModel.userAuthenticated.collectAsStateWithLifecycle()
    ToolkitBackground(modifier = Modifier) {
        ToolkitGradientBackground(gradientColors = LocalGradientColors.current) {
            if (userAuthenticated == null) {
                AuthScreen(
                    appPrivacyPolicyURL = BuildConfig.APP_PRIVACY_POLICY_URL,
                    appTermsUseLink = BuildConfig.APP_TERMS_USE_URL,
                    webGoogleClientID = BuildConfig.WEB_GOOGLE_CLIENT_ID,
                )
            } else {
                LocalContext.current.startMainActivity()
            }
        }
    }
}