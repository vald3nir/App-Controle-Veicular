package com.vald3nir.controleveicular.presentation.features.vehicles.create

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.presentation.features.vehicles.commons.VehicleForm
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen

@Composable
internal fun CreateVehicleScreen(viewModel: CreateVehicleViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    if (uiState is BaseUiState.ShowState) {
        VehicleForm(
            title = stringResource(R.string.vehicle_create_title),
            onSave = viewModel::insertVehicle,
            onBackPressed = viewModel::navigateBack,
        )
    } else {
        ToolkitLoadingFullscreen()
    }
}