package com.vald3nir.controleveicular.presentation.features.vehicles.selection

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
import com.vald3nir.controleveicular.domain.enums.VehicleTypeEnum
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.dialogs.ToolkitAlertDialog
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputText
import com.vald3nir.toolkit.designsystem.components.selectors.ToolkitSelectionOptions

@Composable
internal fun AddVehicleDialog(onSave: (String, String, String) -> Unit, onDismissDialog: () -> Unit = {}) {
    var plate by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(VehicleTypeEnum.CAR.value) }
    ToolkitAlertDialog(
        onDismissRequest = onDismissDialog,
        title = stringResource(R.string.add_vehicle_dialog_title),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm)) {
                ToolkitInputText(
                    inputValue = plate,
                    onValueChange = { plate = it.uppercase().take(8) },
                    label = stringResource(R.string.add_vehicle_dialog_plate_label),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ToolkitInputText(
                    inputValue = description,
                    onValueChange = { description = it },
                    label = stringResource(R.string.add_vehicle_dialog_description_label),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                ToolkitSelectionOptions(
                    label = stringResource(R.string.add_vehicle_dialog_type_label),
                    options = VehicleTypeEnum.entries.map { it.value },
                    selectedOption = selectedType,
                    onOptionSelected = { selectedType = it }
                )
            }
        },
        btnConfirmLabel = stringResource(R.string.add_vehicle_dialog_btn_save),
        btnCancelLabel = stringResource(R.string.add_vehicle_dialog_btn_cancel),
        flagEnableBtnConfirm = description.isNotBlank() && plate.isNotBlank(),
        onConfirm = {
            onDismissDialog()
            onSave(description, plate, selectedType)
        },
        onCancel = onDismissDialog,
    )
}