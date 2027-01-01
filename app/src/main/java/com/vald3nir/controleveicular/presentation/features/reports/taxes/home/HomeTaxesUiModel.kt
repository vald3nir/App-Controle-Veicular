package com.vald3nir.controleveicular.presentation.features.reports.taxes.home

import com.vald3nir.controleveicular.domain.dtos.TaxesDTO

internal data class HomeTaxesUiModel(
    val items: List<TaxesDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)
