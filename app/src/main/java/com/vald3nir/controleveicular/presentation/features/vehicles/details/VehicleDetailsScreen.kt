package com.vald3nir.controleveicular.presentation.features.vehicles.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.domain.enums.FeaturesEnum
import com.vald3nir.controleveicular.presentation.components.AppPreview
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.lists.ToolkitItemList
import com.vald3nir.toolkit.designsystem.components.lists.ToolkitItemListUiModel
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitTopBar
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitTopBarWithAvatar
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun VehicleDetailsScreen(viewModel: VehicleDetailsViewModel = hiltViewModel()) {
//    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
//    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
//    var showAddVehicleDialog by remember { mutableStateOf(false) }
//    var showLogoutDialog by remember { mutableStateOf(false) }
//    val onClickAddVehicle: () -> Unit = { showAddVehicleDialog = true }
//    when (uiState) {
//        is BaseUiState.LoadingState -> ToolkitLoadingFullscreen()
//        is BaseUiState.EmptyState   -> EmptyState(onClickAddVehicle = onClickAddVehicle)
//        else                        -> ScreenContent(
//            uiModel = uiModel,
//            onClickAddVehicle = onClickAddVehicle,
//            onAvatarClick = { showLogoutDialog = true },
//            onRedirectToDetails = onRedirectToDetails,
//            onDelete = viewModel::deleteVehicle,
//        )
//    }
//    if (showAddVehicleDialog) {
//        AddVehicleDialog(
//            onSave = viewModel::insertVehicle,
//            onDismissDialog = { showAddVehicleDialog = false }
//        )
//    }
//    if (showLogoutDialog) {
//        LogoutDialog(
//            user = uiModel.user,
//            onConfirm = viewModel::logout,
//            onDismissDialog = { showLogoutDialog = false }
//        )
//    }
}

@Composable
private fun ScreenContent(
    uiModel: VehicleDetailsUiModel,
    onAvatarClick: () -> Unit = {},
    onClickAddVehicle: () -> Unit = {},
    onRedirectToDetails: (id: String) -> Unit = {},
    onDelete: (id: String) -> Unit = {},
) {
    ToolkitScaffold(
        topBar = {
            ToolkitTopBar(
                title = stringResource(R.string.app_name),
                textCenterAligned = true,
            )
        },
        content = {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = ToolkitSpacingMd, vertical = ToolkitSpacingXs)
            ) {
                item {
                    ToolkitItemList(
                        item = ToolkitItemListUiModel(
                            title = "xxxfre",
                            description = "dfdfdfdfdfd",
                            icon = ToolkitIconCatalog.DirectionsCar,
                            iconTint = Color(0xFF4285F4)
                        ),
                        imageVector = ToolkitIconCatalog.Edit
                    )
                }
                items(FeaturesEnum.entries.toList()) { option ->
                    ToolkitItemList(
                        item = ToolkitItemListUiModel(
                            title = option.title,
                            description = option.description,
                            icon = option.icon,
                            iconTint = Color(0xFF4285F4)
                        ),
                        imageVector = ToolkitIconCatalog.ArrowIndicatorRight
                    )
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