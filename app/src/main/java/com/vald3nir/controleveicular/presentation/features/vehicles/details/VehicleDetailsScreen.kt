package com.vald3nir.controleveicular.presentation.features.vehicles.details

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.domain.enums.FeaturesEnum
import com.vald3nir.controleveicular.presentation.components.AppPreview
import com.vald3nir.controleveicular.presentation.components.TopBar
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpaceHeight
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXxl
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.lists.ToolkitItemList
import com.vald3nir.toolkit.designsystem.components.lists.ToolkitItemListUiModel
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun VehicleDetailsScreen(
    viewModel: VehicleDetailsViewModel = hiltViewModel(),
    vehicleId: String,
    onRedirectToInputReports: (FeaturesEnum) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    var showAddVehicleDialog by remember { mutableStateOf(false) }

    LaunchedEffect(vehicleId) {
        viewModel.selectedVehicleIdFlow.value = vehicleId
    }

    when (uiState) {
        is BaseUiState.LoadingState -> ToolkitLoadingFullscreen()
        else -> ScreenContent(
            uiModel = uiModel,
            onBackPressed = viewModel::navigateBack,
            onClickEditVehicle = { showAddVehicleDialog = true },
            onRedirectToInputReports = onRedirectToInputReports,
        )
    }

    if (showAddVehicleDialog) {
        EditVehicleDialog(
            vehicle = uiModel.vehicle,
            onSave = viewModel::updateVehicle,
            onDismissDialog = { showAddVehicleDialog = false }
        )
    }
}

@Composable
private fun ScreenContent(
    uiModel: VehicleDetailsUiModel,
    onBackPressed: () -> Unit = {},
    onClickEditVehicle: () -> Unit = {},
    onRedirectToInputReports: (FeaturesEnum) -> Unit = {},
) {
    ToolkitScaffold(
        topBar = {
            TopBar(title = stringResource(R.string.vehicle_details_title), onBackPressed = onBackPressed)
        },
        content = {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = ToolkitSpacingMd, vertical = ToolkitSpacingXs)
            ) {

                uiModel.vehicle?.let { vehicle ->
                    item {
                        ToolkitText(text = "Meu Veiculo", style = ToolkitTextStyle.TitleMedium)
                        ToolkitItemList(
                            item = ToolkitItemListUiModel(
                                title = vehicle.plate.orEmpty(),
                                description = vehicle.description.orEmpty(),
                                icon = ToolkitIconCatalog.DirectionsCar,
                                iconTint = Color(0xFF4285F4)
                            ),
                            imageVector = ToolkitIconCatalog.Edit,
                            onClick = { onClickEditVehicle() },
                            showDivider = false
                        )
                        ToolkitSpaceHeight()
                        ToolkitText(text = "Serviços", style = ToolkitTextStyle.TitleMedium)
                        ToolkitSpaceHeight(ToolkitSpacingSm)
                    }
                }

                val items = FeaturesEnum.entries.toList()
                itemsIndexed(items) { index, option ->
                    ToolkitItemList(
                        item = ToolkitItemListUiModel(
                            title = option.type,
                            description = option.description,
                            icon = option.icon,
                            iconTint = Color(0xFF4285F4)
                        ),
                        imageVector = ToolkitIconCatalog.ArrowIndicatorRight,
                        onClick = { onRedirectToInputReports(option) },
                        showDivider = index != items.lastIndex
                    )
                }

                item {
                    ToolkitSpaceHeight(ToolkitSpacingXxl)
                }
            }
        }
    )
}

@AppPreview
@Composable
private fun Preview(@PreviewParameter(VehicleDetailsProvider::class) uiModel: VehicleDetailsUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel = uiModel)
    }
}