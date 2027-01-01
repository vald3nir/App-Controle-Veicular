package com.vald3nir.controleveicular.presentation.features.vehicles.commons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vald3nir.controleveicular.R
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.domain.enums.VehicleTypeEnum
import com.vald3nir.controleveicular.presentation.components.AppPreview
import com.vald3nir.controleveicular.presentation.components.TopBar
import com.vald3nir.toolkit.core.utils.extensions.lettersUppercase
import com.vald3nir.toolkit.core.utils.extensions.orFalse
import com.vald3nir.toolkit.core.utils.security.generateUUID
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingXs
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputText
import com.vald3nir.toolkit.designsystem.components.selectors.ToolkitCheckBox
import com.vald3nir.toolkit.designsystem.components.selectors.ToolkitSelectionOptions
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer
import com.vald3nir.toolkit.designsystem.templates.ToolkitColumn
import com.vald3nir.toolkit.designsystem.templates.ToolkitScaffold

@Composable
internal fun VehicleForm(
    title: String,
    vehicle: VehicleDTO = VehicleDTO(),
    onSave: (VehicleDTO) -> Unit = {},
    onBackPressed: () -> Unit = {},
) {
    var item by remember { mutableStateOf(vehicle) }
    val typeOptions = remember { VehicleTypeEnum.entries.map { it.value } }

    ToolkitScaffold(
        topBar = {
            TopBar(
                title = title,
                menuIcon = if (item.isValid) ToolkitIconCatalog.Save else null,
                onBackPressed = onBackPressed,
                onClickMenu = {
                    onSave(
                        item.copy(
                            plate = item.plate.orEmpty().trim().lettersUppercase(),
                            description = item.description.orEmpty().trim(),
                        )
                    )
                },
            )
        },
        content = {
            ToolkitColumn(verticalArrangement = Arrangement.spacedBy(ToolkitSpacingSm)) {

                ToolkitInputText(
                    inputValue = item.plate.orEmpty(),
                    onValueChange = { item = item.copy(plate = it.uppercase().take(8)) },
                    label = stringResource(R.string.vehicle_plate_label),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                ToolkitInputText(
                    inputValue = item.description.orEmpty(),
                    onValueChange = { item = item.copy(description = it) },
                    label = stringResource(R.string.vehicle_description_label),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                ToolkitSelectionOptions(
                    modifier = Modifier.fillMaxWidth(),
                    label = stringResource(R.string.vehicle_type_label),
                    options = typeOptions,
                    selectedOption = item.type.orEmpty(),
                    onOptionSelected = { item = item.copy(type = it) },
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(ToolkitSpacingXs)
                ) {
                    ToolkitText(
                        text = stringResource(R.string.vehicle_mark_as_sold),
                        style = ToolkitTextStyle.BodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    ToolkitCheckBox(
                        checked = item.markedAsSold.orFalse(),
                        onCheckedChange = { item = item.copy(markedAsSold = it) }
                    )
                }
            }
        },
    )
}

@AppPreview
@Composable
private fun Preview() {
    ToolkitPreviewContainer {
        VehicleForm(
            title = stringResource(R.string.vehicle_create_title),
            vehicle = VehicleDTO(
                uuid = generateUUID(),
                plate = "ABC1234",
                type = VehicleTypeEnum.CAR.value,
                description = "Fiat Amarelo 2016"
            )
        )
    }
}
