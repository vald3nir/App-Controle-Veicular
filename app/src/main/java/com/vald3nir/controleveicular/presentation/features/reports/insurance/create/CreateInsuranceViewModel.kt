package com.vald3nir.controleveicular.presentation.features.reports.insurance.create

import com.vald3nir.controleveicular.domain.dtos.InsuranceDTO
import com.vald3nir.controleveicular.repository.usecases.InsuranceUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class CreateInsuranceViewModel @Inject constructor(
    private val useCase: InsuranceUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    init {
        notifyState(BaseUiState.ShowState())
    }

    fun insertItem(item: InsuranceDTO) {
        runTaskUiState {
            useCase.insertItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}
