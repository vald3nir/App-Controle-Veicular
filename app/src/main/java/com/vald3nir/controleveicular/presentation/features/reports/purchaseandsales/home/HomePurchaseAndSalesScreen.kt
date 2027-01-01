package com.vald3nir.controleveicular.presentation.features.reports.purchaseandsales.home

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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.domain.dtos.PurchaseAndSalesDTO
import com.vald3nir.controleveicular.presentation.components.AppListCell
import com.vald3nir.controleveicular.presentation.components.TopBar
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.utils.extensions.decodeAppDate
import com.vald3nir.toolkit.core.utils.extensions.toMoney
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitFloatingButton
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.templates.ToolkitEmptyStateScreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun HomePurchaseAndSalesScreen(
    vehicleId: String,
    viewModel: HomePurchaseAndSalesViewModel = hiltViewModel(),
    onRedirectToCreate: () -> Unit,
    onRedirectToEdit: (String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    LaunchedEffect(vehicleId) { viewModel.selectedVehicleIdFlow.value = vehicleId }

    if (uiState is BaseUiState.LoadingState) {
        ToolkitLoadingFullscreen()
    } else {
        ToolkitScaffold(
            topBar = { TopBar(stringResource(R.string.purchase_and_sales_home_title), viewModel::navigateBack) },
            floatingActionButton = {
                if (uiState !is BaseUiState.EmptyState) {
                    ToolkitFloatingButton(onClick = onRedirectToCreate)
                }
            },
            content = {
                if (uiState is BaseUiState.EmptyState) {
                    ToolkitEmptyStateScreen(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        title = stringResource(R.string.global_empty_state_message),
                        btnText = stringResource(R.string.global_empty_state_button),
                        imageVector = ToolkitIconCatalog.SwapHoriz,
                        onClickBtn = onRedirectToCreate,
                    )
                } else {
                    PullToRefreshBox(
                        isRefreshing = uiModel.isRefreshing,
                        onRefresh = viewModel::onRefresh,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(ToolkitSpacingMd),
                            verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm),
                        ) {
                            items(uiModel.items, key = { it.uuid.orEmpty() }) { item: PurchaseAndSalesDTO ->
                                AppListCell(
                                    title = item.description.orEmpty().ifBlank { item.type.orEmpty() },
                                    subTitle = item.date.orEmpty().decodeAppDate(),
                                    description = item.value.toMoney(),
                                    icon = ToolkitIconCatalog.SwapHoriz,
                                    onClick = { onRedirectToEdit(item.uuid.orEmpty()) },
                                    onClickDelete = { viewModel.deleteItem(item) },
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}
