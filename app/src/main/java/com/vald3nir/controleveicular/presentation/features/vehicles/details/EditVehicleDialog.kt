package com.vald3nir.controleveicular.presentation.features.vehicles.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.VehicleTypeEnum
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.dialogs.ToolkitAlertDialog
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputText
import com.vald3nir.toolkit.designsystem.components.selectors.ToolkitSelectionOptions

@Composable
internal fun EditVehicleDialog(
    vehicle: VehicleDTO?,
    onSave: (VehicleDTO) -> Unit,
    onDismissDialog: () -> Unit = {},
) {
    val typeOptions = remember { VehicleTypeEnum.entries.map { it.value } }
    var draft by remember(vehicle) {
        mutableStateOf(
            (vehicle ?: VehicleDTO()).copy(
                plate = vehicle?.plate.orEmpty(),
                description = vehicle?.description.orEmpty(),
                type = VehicleTypeEnum.from(vehicle?.type).value,
            )
        )
    }
    val plate = draft.plate.orEmpty()
    val description = draft.description.orEmpty()
    val canSave = plate.isNotBlank() && description.isNotBlank()

    ToolkitAlertDialog(
        onDismissRequest = onDismissDialog,
        title = stringResource(R.string.add_vehicle_dialog_title),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm)) {
                ToolkitInputText(
                    inputValue = plate,
                    onValueChange = { draft = draft.copy(plate = it.uppercase().take(8)) },
                    label = stringResource(R.string.add_vehicle_dialog_plate_label),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ToolkitInputText(
                    inputValue = description,
                    onValueChange = { draft = draft.copy(description = it) },
                    label = stringResource(R.string.add_vehicle_dialog_description_label),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ToolkitSelectionOptions(
                    label = stringResource(R.string.add_vehicle_dialog_type_label),
                    options = typeOptions,
                    selectedOption = draft.type.orEmpty(),
                    onOptionSelected = { draft = draft.copy(type = it) },
                )
            }
        },
        btnConfirmLabel = stringResource(R.string.add_vehicle_dialog_btn_save),
        btnCancelLabel = stringResource(R.string.add_vehicle_dialog_btn_cancel),
        flagEnableBtnConfirm = canSave,
        onConfirm = {
            onDismissDialog()
            onSave(draft.copy(plate = plate.trim(), description = description.trim()))
        },
        onCancel = onDismissDialog,
    )
}