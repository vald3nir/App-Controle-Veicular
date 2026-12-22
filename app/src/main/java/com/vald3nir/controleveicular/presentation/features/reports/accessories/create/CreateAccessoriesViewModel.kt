package com.vald3nir.controleveicular.presentation.features.reports.accessories.create

import com.vald3nir.controleveicular.domain.dtos.AccessoriesDTO
import com.vald3nir.controleveicular.repository.usecases.AccessoriesUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class CreateAccessoriesViewModel @Inject constructor(
    private val useCase: AccessoriesUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    init {
        notifyState(BaseUiState.ShowState())
    }

    fun insertItem(item: AccessoriesDTO) {
        runTaskUiState {
            useCase.insertItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}