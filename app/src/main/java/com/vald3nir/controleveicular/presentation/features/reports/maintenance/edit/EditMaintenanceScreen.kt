package com.vald3nir.controleveicular.presentation.features.reports.maintenance.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.presentation.components.TopBar
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.utils.extensions.decodeAppDate
import com.vald3nir.toolkit.core.utils.extensions.encodeAppDate
import com.vald3nir.toolkit.core.utils.extensions.getShortDate
import com.vald3nir.toolkit.core.utils.extensions.orZero
import com.vald3nir.toolkit.core.utils.extensions.toIntOrZero
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputDate
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputInteger
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputMonetary
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputText
import com.vald3nir.toolkit.designsystem.components.selectors.ToolkitSelectionOptions
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun EditMaintenanceScreen(
    itemId: String,
    vehicleId: String,
    viewModel: EditMaintenanceViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    LaunchedEffect(itemId, vehicleId) {
        viewModel.vehicleId = vehicleId
        viewModel.itemIdFlow.value = itemId
    }

    if (uiState !is BaseUiState.ShowState) {
        ToolkitLoadingFullscreen()
        return
    }

    var item by remember(uiModel.item.uuid) { mutableStateOf(uiModel.item) }
    val fieldModifier = Modifier.fillMaxWidth()
    val isValid = !item.date.isNullOrBlank() && item.value != null
    ToolkitScaffold(
        topBar = {
            TopBar(
                title = stringResource(R.string.maintenance_edit_title),
                menuIcon = if (isValid) ToolkitIconCatalog.Save else null,
                onBackPressed = viewModel::navigateBack,
                onClickMenu = { viewModel.updateItem(item) },
            )
        },
        content = {
            ToolkitColumn(verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm)) {
                ToolkitInputText(
                    inputValue = item.description.orEmpty(),
                    onValueChange = { item = item.copy(description = it) },
                    label = stringResource(R.string.global_item_description),
                    modifier = fieldModifier,
                )
                ToolkitInputDate(
                    modifier = fieldModifier,
                    inputValue = item.date?.decodeAppDate().orEmpty().ifBlank { getShortDate() },
                    label = stringResource(R.string.global_select_date),
                    placeholder = stringResource(R.string.global_date_placeholder),
                    onValueChange = { item = item.copy(date = it.encodeAppDate()) },
                )
                ToolkitInputInteger(
                    inputValue = item.vehicleMileage.toIntOrZero(),
                    onValueChange = { item = item.copy(vehicleMileage = it.toDouble()) },
                    label = stringResource(R.string.global_vehicle_mileage),
                    modifier = fieldModifier,
                )
                ToolkitInputMonetary(
                    inputValue = item.value.orZero(),
                    onValueChange = { item = item.copy(value = it) },
                    label = stringResource(R.string.global_item_value),
                    modifier = fieldModifier,
                )
                ToolkitInputText(
                    inputValue = item.status.orEmpty(),
                    onValueChange = { item = item.copy(status = it) },
                    label = stringResource(R.string.global_item_status),
                    singleLine = true,
                    modifier = fieldModifier,
                )
                ToolkitSelectionOptions(
                    modifier = fieldModifier,
                    label = stringResource(R.string.maintenance_recurring),
                    options = listOf("Sim", "Não"),
                    selectedOption = item.isRecurring?.let { if (it) "Sim" else "Não" }.orEmpty(),
                    onOptionSelected = { item = item.copy(isRecurring = it == "Sim") },
                )
            }
        },
    )
}
