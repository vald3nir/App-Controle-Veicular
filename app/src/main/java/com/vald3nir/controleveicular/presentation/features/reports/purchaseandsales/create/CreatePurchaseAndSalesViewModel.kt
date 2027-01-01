package com.vald3nir.controleveicular.presentation.features.reports.purchaseandsales.create

import com.vald3nir.controleveicular.domain.dtos.PurchaseAndSalesDTO
import com.vald3nir.controleveicular.repository.usecases.PurchaseAndSalesUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class CreatePurchaseAndSalesViewModel @Inject constructor(
    private val useCase: PurchaseAndSalesUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {
    init {
        notifyState(BaseUiState.ShowState())
    }

    fun insertItem(item: PurchaseAndSalesDTO) {
        runTaskUiState {
            useCase.insertItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}
