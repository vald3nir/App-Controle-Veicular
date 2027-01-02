package com.vald3nir.controleveicular.presentation.features.reports.export

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.domain.enums.FeaturesEnum
import com.vald3nir.controleveicular.presentation.components.TopBar
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.templates.ToolkitLoadingFullscreen
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ReportExportScreen(
    vehicleId: String,
    viewModel: ReportExportViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uiModel by viewModel.uiModel.collectAsStateWithLifecycle()
    val features = remember { FeaturesEnum.entries.filterNot { it == FeaturesEnum.REPORT } }
    var selectedFeatures by remember { mutableStateOf(features.toSet()) }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val latestUiModel by rememberUpdatedState(uiModel)
    val latestSelection by rememberUpdatedState(selectedFeatures)
    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf"),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val output = context.contentResolver.openOutputStream(uri)
                            ?: throw IOException("Não foi possível abrir o arquivo escolhido.")
                        output.use {
                            ReportPdfWriter.write(
                                output = it,
                                model = latestUiModel,
                                selectedFeatures = latestSelection,
                            )
                        }
                    }
                }
                result.onSuccess {
                    Toast.makeText(context, R.string.report_export_success, Toast.LENGTH_SHORT).show()
                }.onFailure { error ->
                    val message = error.localizedMessage ?: error.javaClass.simpleName
                    Toast.makeText(
                        context,
                        context.getString(R.string.report_export_error, message),
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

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
                title = stringResource(R.string.report_export_title),
                onBackPressed = viewModel::navigateBack,
            )
        },
        content = {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm),
            ) {
                Text(
                    text = stringResource(R.string.report_export_description),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = ToolkitSpacingMd, vertical = ToolkitSpacingSm),
                )
                Column(
                    modifier = Modifier.padding(horizontal = ToolkitSpacingMd),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(stringResource(R.string.report_export_selected_count, selectedFeatures.size))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = { selectedFeatures = features.toSet() },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.report_export_select_all))
                        }
                        TextButton(
                            onClick = { selectedFeatures = emptySet() },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(stringResource(R.string.report_export_clear))
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = ToolkitSpacingMd),
                    verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm),
                ) {
                    items(features, key = { it.name }) { feature ->
                        val checked = feature in selectedFeatures
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedFeatures = if (checked) {
                                        selectedFeatures - feature
                                    } else {
                                        selectedFeatures + feature
                                    }
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    selectedFeatures = if (isChecked) {
                                        selectedFeatures + feature
                                    } else {
                                        selectedFeatures - feature
                                    }
                                },
                            )
                            Column(modifier = Modifier.padding(start = ToolkitSpacingSm)) {
                                Text(feature.type, style = MaterialTheme.typography.titleSmall)
                                Text(feature.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                Button(
                    onClick = {
                        createPdfLauncher.launch("relatorio-${vehicleId.take(8)}.pdf")
                    },
                    enabled = selectedFeatures.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ToolkitSpacingMd, vertical = ToolkitSpacingSm),
                ) {
                    Text(stringResource(R.string.report_export_save))
                }
            }
        },
    )
}
