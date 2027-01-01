package com.vald3nir.controleveicular.presentation.features.reports.maintenance.create

import com.vald3nir.controleveicular.domain.dtos.MaintenanceDTO
import com.vald3nir.controleveicular.repository.usecases.MaintenanceUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class CreateMaintenanceViewModel @Inject constructor(
    private val useCase: MaintenanceUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {
    init {
        notifyState(BaseUiState.ShowState())
    }

    fun insertItem(item: MaintenanceDTO) {
        runTaskUiState {
            useCase.insertItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}
