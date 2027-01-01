package com.vald3nir.controleveicular.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.vald3nir.controleveicular.R
import com.vald3nir.toolkit.core.utils.extensions.isoToShortDate
import com.vald3nir.toolkit.designsystem.components.ToolkitSpaceHeight
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitLinkButton
import com.vald3nir.toolkit.designsystem.components.dialogs.toolkitDatePickerDialog
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle
import com.vald3nir.toolkit.designsystem.extensions.ToolkitPreviewContainer

@Composable
internal fun AppSelectDate(
    modifier: Modifier = Modifier,
    selectedDate: String = "",
    onSelectDate: (String) -> Unit = {},
) {
    val textStyle = ToolkitTextStyle.TitleSmall
    val context = LocalContext.current
    val datePickerDialog = toolkitDatePickerDialog(context = context, onSelect = onSelectDate)
    Column(modifier = modifier) {
        ToolkitText(
            text = stringResource(R.string.global_date_picker_description),
            style = textStyle
        )
        if (selectedDate.isNotEmpty()) {
            ToolkitSpaceHeight()
            ToolkitText(
                text = stringResource(R.string.global_date_picker_selected, selectedDate.isoToShortDate()),
                style = textStyle
            )
        }
        ToolkitSpaceHeight()
        ToolkitLinkButton(
            onClick = { datePickerDialog.show() },
            label = stringResource(R.string.global_date_picker_button),
        )
    }
}

@AppPreview
@Composable
private fun Preview() {
    ToolkitPreviewContainer {
        AppSelectDate(selectedDate = "02/05/2026")
    }
}