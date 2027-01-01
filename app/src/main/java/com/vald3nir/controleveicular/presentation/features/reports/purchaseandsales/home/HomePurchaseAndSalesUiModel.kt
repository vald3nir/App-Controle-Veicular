package com.vald3nir.controleveicular.presentation.features.reports.purchaseandsales.home

import com.vald3nir.controleveicular.domain.dtos.PurchaseAndSalesDTO

internal data class HomePurchaseAndSalesUiModel(
    val items: List<PurchaseAndSalesDTO> = emptyList(),
    val isRefreshing: Boolean = false,
)
