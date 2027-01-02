@file:OptIn(ExperimentalMaterial3Api::class)

package com.vald3nir.controleveicular.presentation.features.reports.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.presentation.components.TopBar
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.utils.extensions.toMoney
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun ReportsSummaryScreen(
    vehicleId: String,
    onExportPdf: () -> Unit,
    viewModel: ReportsSummaryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()

    LaunchedEffect(vehicleId) {
        viewModel.selectedVehicleIdFlow.value = vehicleId
    }

    if (uiState is BaseUiState.LoadingState) {
        ToolkitLoadingFullscreen()
        return
    }

    ToolkitScaffold(
        topBar = {
            TopBar(
                title = stringResource(R.string.report_home_title),
                onBackPressed = viewModel::navigateBack,
            )
        },
        content = {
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
                    uiModel.vehicle?.let { vehicle ->
                        item {
                            Text(
                                text = "${vehicle.description.orEmpty()} • ${vehicle.plate.orEmpty()}",
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }

                    item {
                        Button(
                            onClick = onExportPdf,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.report_export_pdf))
                        }
                    }

                    items(uiModel.topics, key = { it.feature.name }) { topic ->
                        val progress = if (uiModel.totalExpenses > 0.0) {
                            (topic.expenses / uiModel.totalExpenses).toFloat().coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        Card(modifier = Modifier.fillMaxWidth()) {
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.padding(ToolkitSpacingMd),
                                verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(ToolkitSpacingSm),
                                ) {
                                    ToolkitIcon(imageVector = topic.feature.icon)
                                    androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                                        Text(topic.feature.type, style = MaterialTheme.typography.titleMedium)
                                        Text(topic.feature.description, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(topic.expenses.toMoney(), style = MaterialTheme.typography.titleMedium)
                                }
                                if (uiModel.totalExpenses > 0.0) {
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                if (topic.sales > 0.0) {
                                    Text(
                                        text = stringResource(R.string.report_sales_total, topic.sales.toMoney()),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            androidx.compose.foundation.layout.Column(
                                modifier = Modifier.padding(ToolkitSpacingMd),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    stringResource(R.string.report_total_expenses),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    uiModel.totalExpenses.toMoney(),
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                                if (uiModel.totalSales > 0.0) {
                                    Text(
                                        stringResource(
                                            R.string.report_net_result,
                                            (uiModel.totalSales - uiModel.totalExpenses).toMoney(),
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    )
}
