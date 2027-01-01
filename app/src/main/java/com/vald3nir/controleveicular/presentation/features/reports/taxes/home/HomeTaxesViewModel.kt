package com.vald3nir.controleveicular.presentation.features.reports.taxes.home

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.TaxesDTO
import com.vald3nir.controleveicular.repository.usecases.TaxesUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class HomeTaxesViewModel @Inject constructor(
    private val useCase: TaxesUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {
    val selectedVehicleIdFlow = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)

    val uiModel: StateFlow<HomeTaxesUiModel> = selectedVehicleIdFlow.flatMapLatest { vehicleId ->
        if (vehicleId.isNullOrBlank()) {
            combine(flowOf(emptyList<TaxesDTO>()), isRefreshing) { items, refreshing ->
                HomeTaxesUiModel(items, refreshing)
            }
        } else {
            combine(useCase.loadItemsStateFlow(vehicleId), isRefreshing) { items, refreshing ->
                HomeTaxesUiModel(items.orEmpty(), refreshing)
            }
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .catch { emit(HomeTaxesUiModel()) }
        .onEach {
            if (it.items.isEmpty()) notifyState(BaseUiState.EmptyState)
            else notifyState(BaseUiState.ShowState())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeTaxesUiModel())

    fun deleteItem(item: TaxesDTO) {
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                useCase.deleteItem(item)
            } finally {
                isRefreshing.value = false
            }
        }
    }

    fun onRefresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            try {
                useCase.updateStateFlow(selectedVehicleIdFlow.value)
            } finally {
                isRefreshing.value = false
            }
        }
    }
}
