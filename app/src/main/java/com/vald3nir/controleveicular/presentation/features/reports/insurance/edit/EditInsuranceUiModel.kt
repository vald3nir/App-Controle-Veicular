package com.vald3nir.controleveicular.presentation.features.reports.insurance.edit

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.vald3nir.controleveicular.domain.dtos.InsuranceDTO
import com.vald3nir.toolkit.core.utils.extensions.encodeAppDate
import com.vald3nir.toolkit.core.utils.extensions.getShortDate
import com.vald3nir.toolkit.core.utils.security.generateUUID

internal data class EditInsuranceUiModel(
    val item: InsuranceDTO = InsuranceDTO(),
)

internal class EditInsuranceProvider : PreviewParameterProvider<EditInsuranceUiModel> {
    override val values: Sequence<EditInsuranceUiModel> = sequenceOf(
        EditInsuranceUiModel(
            item = InsuranceDTO(
                uuid = generateUUID(),
                date = getShortDate().encodeAppDate(),
                value = 1200.00,
                description = "Seguro anual",
                status = "Ativo",
            )
        )
    )
}
