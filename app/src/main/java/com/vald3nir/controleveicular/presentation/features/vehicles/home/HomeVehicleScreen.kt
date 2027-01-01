package com.vald3nir.controleveicular.presentation.features.vehicles.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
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
import com.vald3nir.controleveicular.presentation.components.AppListCell
import com.vald3nir.controleveicular.presentation.components.AppPreview
import com.vald3nir.controleveicular.presentation.components.TopBarWithAvatar
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitFloatingButton
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitEmptyStateScreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun HomeVehicleScreen(
    viewModel: HomeVehicleViewModel = hiltViewModel(),
    onRedirectToServices: (id: String) -> Unit,
    onRedirectToEdit: (id: String) -> Unit,
    onRedirectToCreate: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val onClickAddVehicle: () -> Unit = onRedirectToCreate
    val onAvatarClick: () -> Unit = { showLogoutDialog = true }

    when (uiState) {
        is BaseUiState.LoadingState -> ToolkitLoadingFullscreen()
        is BaseUiState.EmptyState -> EmptyState(
            uiModel = uiModel,
            onAvatarClick = onAvatarClick,
            onClickAddVehicle = onClickAddVehicle
        )
        else -> ScreenContent(
            uiModel = uiModel,
            onClickAddVehicle = onClickAddVehicle,
            onAvatarClick = onAvatarClick,
            onRedirectToServices = onRedirectToServices,
            onRedirectToEdit = onRedirectToEdit,
            onRefresh = viewModel::onRefresh,
            onDelete = viewModel::deleteVehicle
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
    uiModel: HomeVehicleUiModel,
    onAvatarClick: () -> Unit = {},
    onClickAddVehicle: () -> Unit = {},
    onRedirectToServices: (id: String) -> Unit = {},
    onRedirectToEdit: (id: String) -> Unit = {},
    onRefresh: () -> Unit = {},
    onDelete: (id: String) -> Unit = {},
) {
    ToolkitScaffold(
        topBar = {
            TopBarWithAvatar(
                title = stringResource(R.string.app_name),
                userImageUrl = uiModel.user?.photoUrl,
                onAvatarClick = onAvatarClick
            )
        },
        floatingActionButton = {
            ToolkitFloatingButton(onClick = onClickAddVehicle)
        },
        content = {
            PullToRefreshBox(
                isRefreshing = uiModel.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(ToolkitSpacingMd),
                    verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm),
                ) {
                    items(uiModel.items, key = { it.uuid.orEmpty() }) { item ->
                        val id = item.uuid.orEmpty()
                        AppListCell(
                            title = item.plate.orEmpty(),
                            subTitle = item.description.orEmpty(),
                            description = item.type.orEmpty(),
                            icon = item.icon(),
                            iconTint = item.iconColor(),
                            onClick = { onRedirectToServices(id) },
                            onClickEdit = { onRedirectToEdit(id) },
                            onClickDelete = { onDelete(id) },
                        )
                    }
                }
            }
        }
    )
}


@Composable
private fun EmptyState(
    uiModel: HomeVehicleUiModel,
    onAvatarClick: () -> Unit = {},
    onClickAddVehicle: () -> Unit = {}
) {
    ToolkitScaffold(
        topBar = {
            TopBarWithAvatar(
                title = stringResource(R.string.app_name),
                userImageUrl = uiModel.user?.photoUrl,
                onAvatarClick = onAvatarClick
            )
        },
        content = {
            ToolkitEmptyStateScreen(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                title = stringResource(R.string.vehicle_home_empty_state_message),
                btnText = stringResource(R.string.vehicle_home_empty_state_button),
                imageVector = ToolkitIconCatalog.DirectionsCar,
                onClickBtn = onClickAddVehicle,
            )
        }
    )
}


@AppPreview
@Composable
private fun PreviewContent(@PreviewParameter(HomeVehicleProvider::class) uiModel: HomeVehicleUiModel) {
    ToolkitPreviewContainer {
        ScreenContent(uiModel = uiModel)
    }
}

@AppPreview
@Composable
private fun PreviewEmptyState(@PreviewParameter(HomeVehicleProvider::class) uiModel: HomeVehicleUiModel) {
    ToolkitPreviewContainer {
        EmptyState(uiModel = uiModel)
    }
}