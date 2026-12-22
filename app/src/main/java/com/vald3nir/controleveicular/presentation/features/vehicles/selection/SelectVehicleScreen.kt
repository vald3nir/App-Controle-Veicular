package com.vald3nir.controleveicular.presentation.features.vehicles.selection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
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
import com.vald3nir.controleveicular.presentation.components.AppPreview
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitFloatingButton
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.topbars.ToolkitTopBarWithAvatar
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitEmptyStateScreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun SelectVehicleScreen(
    viewModel: SelectVehicleViewModel = hiltViewModel(),
    onRedirectToDetails: (id: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    var showAddVehicleDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val onClickAddVehicle: () -> Unit = { showAddVehicleDialog = true }
    when (uiState) {
        is BaseUiState.LoadingState -> ToolkitLoadingFullscreen()
        is BaseUiState.EmptyState   -> EmptyState(onClickAddVehicle = onClickAddVehicle)
        else                        -> ScreenContent(
            uiModel = uiModel,
            onClickAddVehicle = onClickAddVehicle,
            onAvatarClick = { showLogoutDialog = true },
            onRedirectToDetails = onRedirectToDetails,
            onDelete = viewModel::deleteVehicle,
        )
    }
    if (showAddVehicleDialog) {
        AddVehicleDialog(
            onSave = viewModel::insertVehicle,
            onDismissDialog = { showAddVehicleDialog = false }
        )
    }
    if (showLogoutDialog) {
        LogoutDialog(
            user = uiModel.user,
            onConfirm = viewModel::logout,
            onDismissDialog = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun ScreenContent(
    uiModel: SelectVehicleUiModel,
    onAvatarClick: () -> Unit = {},
    onClickAddVehicle: () -> Unit = {},
    onRedirectToDetails: (id: String) -> Unit = {},
    onDelete: (id: String) -> Unit = {},
) {
    ToolkitScaffold(
        topBar = {
            ToolkitTopBarWithAvatar(
                title = stringResource(R.string.app_name),
                textCenterAligned = true,
                userImageUrl = uiModel.user?.photoUrl,
                onAvatarClick = onAvatarClick
            )
        },
        floatingActionButton = {
            ToolkitFloatingButton(onClick = onClickAddVehicle)
        },
        content = {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(ToolkitSpacingMd),
                verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm),
            ) {
                items(uiModel.items, key = { it.uuid.orEmpty() }) { vehicle ->
                    SelectVehicleCell(vehicle = vehicle, onRedirectToDetails = onRedirectToDetails, onDelete = onDelete)
                }
            }
        }
    )
}


@Composable
private fun EmptyState(onClickAddVehicle: () -> Unit = {}) {
    ToolkitColumn {
        ToolkitEmptyStateScreen(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            title = stringResource(R.string.home_empty_state_message),
            btnText = stringResource(R.string.home_empty_state_btn_label),
            imageVector = ToolkitIconCatalog.Inbox,
            onClickBtn = onClickAddVehicle,
        )
    }
}

@AppPreview
@Composable
private fun PreviewContent(@PreviewParameter(SelectVehicleProvider::class) uiModel: SelectVehicleUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel = uiModel)
    }
}

@AppPreview
@Composable
private fun PreviewEmptyState() {
    ToolkitPreviewContainer {
        EmptyState()
    }
}