package com.vald3nir.controleveicular.presentation.features.vehicles.edit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.presentation.features.vehicles.commons.VehicleForm
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen

@Composable
internal fun EditVehicleScreen(
    vehicleId: String,
    viewModel: EditVehicleViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()

    LaunchedEffect(vehicleId) {
        viewModel.vehicleIdFlow.value = vehicleId
    }

    if (uiState is BaseUiState.ShowState && uiModel.uuid != null) {
        VehicleForm(
            title = stringResource(R.string.vehicle_edit_title),
            vehicle = uiModel,
            onSave = viewModel::updateVehicle,
            onBackPressed = viewModel::navigateBack,
        )
    } else {
        ToolkitLoadingFullscreen()
    }
}