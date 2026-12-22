package com.vald3nir.controleveicular.presentation.features.reports.accessories.edit

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.AccessoriesDTO
import com.vald3nir.toolkit.core.utils.extensions.encodeAppDate
import com.vald3nir.toolkit.core.utils.extensions.getShortDate
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class EditAccessoriesUiModel(
    val item: AccessoriesDTO = AccessoriesDTO()
)

internal class EditAccessoriesProvider : PreviewParameterProvider<EditAccessoriesUiModel> {
    override val values: Sequence<EditAccessoriesUiModel> = sequenceOf(
        EditAccessoriesUiModel(
            item = AccessoriesDTO(
                uuid = generateUUID(),
                date = getShortDate().encodeAppDate(),
                value = 120.00,
                description = "Farol cromado"
            )
        )
    )
}