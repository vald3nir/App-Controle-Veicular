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
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.VehicleTypeEnum
import com.vald3nir.toolkit.core.utils.extensions.lettersUppercase
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.dialogs.ToolkitAlertDialog
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputText
import com.vald3nir.toolkit.designsystem.components.selectors.ToolkitSelectionOptions

@Composable
internal fun AddVehicleDialog(
    onSave: (VehicleDTO) -> Unit,
    onDismissDialog: () -> Unit = {},
) {
    var plate by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(VehicleTypeEnum.CAR.value) }
    val typeOptions = remember { VehicleTypeEnum.entries.map { it.value } }
    val fieldModifier = Modifier.fillMaxWidth()

    ToolkitAlertDialog(
        onDismissRequest = onDismissDialog,
        title = stringResource(R.string.add_vehicle_dialog_title),
        btnConfirmLabel = stringResource(R.string.add_vehicle_dialog_btn_save),
        btnCancelLabel = stringResource(R.string.add_vehicle_dialog_btn_cancel),
        flagEnableBtnConfirm = plate.isNotBlank() && description.isNotBlank(),
        onCancel = onDismissDialog,
        onConfirm = {
            onSave(
                VehicleDTO(
                    plate = plate.trim().lettersUppercase(),
                    description = description.trim(),
                    type = selectedType,
                )
            )
            onDismissDialog()
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm)) {
                ToolkitInputText(
                    inputValue = plate,
                    onValueChange = { plate = it.uppercase().take(8) },
                    label = stringResource(R.string.add_vehicle_dialog_plate_label),
                    singleLine = true,
                    modifier = fieldModifier,
                )
                ToolkitInputText(
                    inputValue = description,
                    onValueChange = { description = it },
                    label = stringResource(R.string.add_vehicle_dialog_description_label),
                    singleLine = true,
                    modifier = fieldModifier,
                )
                ToolkitSelectionOptions(
                    label = stringResource(R.string.add_vehicle_dialog_type_label),
                    options = typeOptions,
                    selectedOption = selectedType,
                    onOptionSelected = { selectedType = it },
                )
            }
        },
    )
}
