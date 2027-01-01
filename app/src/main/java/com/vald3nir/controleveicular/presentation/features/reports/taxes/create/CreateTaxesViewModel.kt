package com.vald3nir.controleveicular.presentation.features.reports.taxes.create

import com.vald3nir.controleveicular.domain.dtos.TaxesDTO
import com.vald3nir.controleveicular.repository.usecases.TaxesUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class CreateTaxesViewModel @Inject constructor(
    private val useCase: TaxesUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {
    init {
        notifyState(BaseUiState.ShowState())
    }

    fun insertItem(item: TaxesDTO) {
        runTaskUiState {
            useCase.insertItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}
