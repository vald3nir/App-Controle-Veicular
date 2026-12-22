package com.vald3nir.controleveicular.presentation.features.reports.accessories.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.domain.dtos.AccessoriesDTO
import com.vald3nir.controleveicular.presentation.components.AppListCell
import com.vald3nir.controleveicular.presentation.components.AppPreview
import com.vald3nir.controleveicular.presentation.components.TopBar
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.utils.extensions.decodeAppDate
import com.vald3nir.toolkit.core.utils.extensions.toMoney
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitFloatingButton
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitEmptyStateScreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun HomeAccessoriesScreen(
    vehicleId: String,
    viewModel: HomeAccessoriesViewModel = hiltViewModel(),
    onRedirectToCreate: () -> Unit,
    onRedirectToEdit: (id: String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()

    LaunchedEffect(vehicleId) {
        viewModel.selectedVehicleIdFlow.value = vehicleId
    }

    when (uiState) {
        is BaseUiState.LoadingState -> ToolkitLoadingFullscreen()
        is BaseUiState.EmptyState -> EmptyState(
            onClickAddData = onRedirectToCreate,
            onBackPressed = viewModel::navigateBack,
        )
        else -> ScreenContent(
            uiModel = uiModel,
            onClickAddData = onRedirectToCreate,
            onClickEdit = onRedirectToEdit,
            onDelete = viewModel::deleteItem,
            onRefresh = viewModel::onRefresh,
            onBackPressed = viewModel::navigateBack,
        )
    }
}

@Composable
private fun ScreenContent(
    uiModel: HomeAccessoriesUiModel,
    onClickAddData: () -> Unit = {},
    onClickEdit: (id: String) -> Unit = {},
    onDelete: (item: AccessoriesDTO) -> Unit = {},
    onRefresh: () -> Unit = {},
    onBackPressed: () -> Unit = {},
) {
    ToolkitScaffold(
        topBar = { TopBar(onBackPressed) },
        floatingActionButton = { ToolkitFloatingButton(onClick = onClickAddData) },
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
                            title = item.description.orEmpty(),
                            subTitle = item.date.orEmpty().decodeAppDate(),
                            description = item.value.toMoney(),
                            icon = ToolkitIconCatalog.ShoppingCart,
                            onClick = { onClickEdit(id) },
                            onClickDelete = { onDelete(item) },
                        )
                    }
                }
            }
        }
    )
}


@Composable
private fun EmptyState(onClickAddData: () -> Unit = {}, onBackPressed: () -> Unit = {}) {
    ToolkitScaffold(
        topBar = { TopBar(onBackPressed) },
        content = {
            ToolkitEmptyStateScreen(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                title = stringResource(R.string.global_empty_state_message),
                btnText = stringResource(R.string.global_empty_state_btn_label),
                imageVector = ToolkitIconCatalog.ShoppingCart,
                onClickBtn = onClickAddData,
            )
        }
    )
}

@Composable
private fun TopBar(onBackPressed: () -> Unit) {
    TopBar(
        title = stringResource(R.string.home_accessories_title),
        onBackPressed = onBackPressed
    )
}

@AppPreview
@Composable
private fun PreviewContent(@PreviewParameter(HomeAccessoriesProvider::class) uiModel: HomeAccessoriesUiModel) {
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