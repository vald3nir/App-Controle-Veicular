package com.vald3nir.controleveicular.presentation.features.vehicles.selection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.vald3nir.controleveicular.domain.dtos.VehicleDTO
import com.vald3nir.controleveicular.presentation.components.AppPreview
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitDeleteButton
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

@Composable
internal fun SelectVehicleCell(vehicle: VehicleDTO, onRedirectToDetails: (id: String) -> Unit, onDelete: (id: String) -> Unit) {
    val id = vehicle.uuid.orEmpty()
    Card(
        onClick = { onRedirectToDetails(id) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(ToolkitSpacingMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ToolkitSpacingMd),
        ) {
            ToolkitIcon(imageVector = ToolkitIconCatalog.DirectionsCar)
            Column(modifier = Modifier.weight(1f)) {
                ToolkitText(text = vehicle.plate.orEmpty(), style = ToolkitTextStyle.BodyLarge)
                ToolkitText(text = vehicle.description.orEmpty(), style = ToolkitTextStyle.BodyMedium)
                ToolkitText(text = vehicle.type.orEmpty(), style = ToolkitTextStyle.BodySmall)
            }
            var confirmState by remember { mutableStateOf(false) }
            ToolkitDeleteButton(
                confirmState = confirmState,
                onClickRemove = {
                    onDelete(id)
                    confirmState = false
                },
                onClickCancel = { confirmState = false },
                onClickShowConfirm = { confirmState = true },
            )
        }
    }
}

@AppPreview
@Composable
private fun PreviewContent(@PreviewParameter(SelectVehicleProvider::class) uiModel: SelectVehicleUiModel) {
    ToolkitPreviewContainer {
        SelectVehicleCell(vehicle = uiModel.items.first(), onRedirectToDetails = {}, onDelete = {})
    }
}