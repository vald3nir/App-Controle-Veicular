package com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.edit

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
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.domain.dtos.FuelSupplyDTO
import com.vald3nir.controleveicular.domain.enums.FuelSupplyTypeEnum
import com.vald3nir.controleveicular.presentation.components.AppPreview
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
import com.vald3nir.toolkit.designsystem.components.selectors.ToolkitSelectionOptions
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun EditFuelSupplyScreen(
    itemId: String,
    vehicleId: String,
    viewModel: EditFuelSupplyViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()

    LaunchedEffect(itemId) {
        viewModel.vehicleId = vehicleId
        viewModel.itemIdFlow.value = itemId
    }

    if (uiState is BaseUiState.ShowState) ScreenContent(
        uiModel = uiModel,
        onSave = viewModel::updateItem,
        onBackPressed = viewModel::navigateBack,
    ) else ToolkitLoadingFullscreen()
}

@Composable
private fun ScreenContent(
    uiModel: EditFuelSupplyUiModel,
    onSave: (item: FuelSupplyDTO) -> Unit = {},
    onBackPressed: () -> Unit = {},
) {
    var item by remember { mutableStateOf(uiModel.item) }
    val typeOptions = remember { FuelSupplyTypeEnum.entries.map { it.type } }
    val fieldModifier = Modifier.fillMaxWidth()

    ToolkitScaffold(
        topBar = {
            TopBar(
                title = stringResource(R.string.fuel_supply_edit_title),
                menuIcon = if (item.isValid) ToolkitIconCatalog.Save else null,
                onBackPressed = onBackPressed,
                onClickMenu = { onSave(item) }
            )
        },
        content = {
            ToolkitColumn(verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm)) {

                ToolkitInputDate(
                    modifier = fieldModifier,
                    inputValue = item.date?.decodeAppDate() ?: getShortDate(),
                    label = stringResource(R.string.global_select_date),
                    placeholder = stringResource(R.string.global_date_placeholder),
                    onValueChange = { item = item.copy(date = it.encodeAppDate()) }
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

                ToolkitInputInteger(
                    inputValue = item.liters.toIntOrZero(),
                    onValueChange = { item = item.copy(liters = it.toDouble()) },
                    label = stringResource(if (item.type == FuelSupplyTypeEnum.ELETRICO.type) R.string.fuel_supply_hours else R.string.fuel_supply_liters),
                    modifier = fieldModifier,
                )

                ToolkitSelectionOptions(
                    modifier = fieldModifier,
                    label = stringResource(R.string.fuel_supply_type_label),
                    options = typeOptions,
                    selectedOption = item.type,
                    onOptionSelected = { item = item.copy(type = it) },
                )
            }
        }
    )
}

@AppPreview
@Composable
private fun Preview(@PreviewParameter(EditFuelSupplyProvider::class) uiModel: EditFuelSupplyUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel = uiModel)
    }
}