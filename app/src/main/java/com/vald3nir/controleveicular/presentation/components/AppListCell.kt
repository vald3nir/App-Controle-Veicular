package com.vald3nir.controleveicular.presentation.components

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingMd
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitDeleteButton
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

@Composable
internal fun AppListCell(
    title: String,
    subTitle: String,
    description: String,
    icon: ImageVector,
    iconTint: Color? = null,
    onClick: () -> Unit = {},
    onClickEdit: (() -> Unit)? = null,
    onClickDelete: () -> Unit = {},
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(ToolkitSpacingMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(ToolkitSpacingMd),
        ) {
            ToolkitIcon(imageVector = icon, tint = iconTint)
            Column(modifier = Modifier.weight(1f)) {
                ToolkitText(text = title, style = ToolkitTextStyle.BodyLarge)
                ToolkitText(text = subTitle, style = ToolkitTextStyle.BodyMedium)
                ToolkitText(text = description, style = ToolkitTextStyle.BodySmall)
            }
            if (onClickEdit != null) {
                ToolkitIcon(
                    imageVector = ToolkitIconCatalog.Edit,
                    onClick = onClickEdit
                )
            }
            var confirmState by remember { mutableStateOf(false) }
            ToolkitDeleteButton(
                confirmState = confirmState,
                onClickRemove = {
                    onClickDelete()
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
private fun PreviewContent() {
    ToolkitPreviewContainer {
        AppListCell(
            title = "ABC1234",
            subTitle = "Fiat Estrada Vermelho Ano 2015",
            description = "Carro ",
            icon = ToolkitIconCatalog.DirectionsCar,
        )
    }
}