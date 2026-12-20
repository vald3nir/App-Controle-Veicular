package com.vald3nir.controleveicular.presentation.main

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.vald3nir.controleveicular.presentation.features.app.AppScreen
import com.vald3nir.toolkit.core.baseclasses.BaseActivity
import com.vald3nir.toolkit.designsystem.theme.ToolkitTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SolicitarPermissaoDeNotificacao()
            ToolkitTheme(
                darkTheme = themeSettings.darkTheme,
                themeBrandEnum = themeSettings.themaBrandEnum,
                disableDynamicTheming = themeSettings.disableDynamicTheming,
            ) {
                AppScreen()
            }
        }
    }
}

/** Necessária no Android 13+ para exibir os avisos de vencimento e de manutenção. */
@Composable
private fun SolicitarPermissaoDeNotificacao() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val solicitar = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
        LaunchedEffect(Unit) { solicitar.launch(Manifest.permission.POST_NOTIFICATIONS) }
    }
}
