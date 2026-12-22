package com.vald3nir.controleveicular.presentation.features.reports.fuelsupply.home

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.FuelSupplyDTO
import com.vald3nir.controleveicular.repository.usecases.FuelSupplyUseCase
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
internal class HomeFuelSupplyViewModel @Inject constructor(
    private val useCase: FuelSupplyUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val selectedVehicleIdFlow = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)

    val uiModel: StateFlow<HomeFuelSupplyUiModel> = selectedVehicleIdFlow.flatMapLatest { vehicleId ->
        if (vehicleId.isNullOrBlank()) {
            combine(flowOf(emptyList<FuelSupplyDTO>()), isRefreshing) { items, refreshing ->
                HomeFuelSupplyUiModel(items = items, isRefreshing = refreshing)
            }
        } else {
            combine(
                useCase.loadItemsStateFlow(vehicleId),
                isRefreshing,
            ) { items, refreshing ->
                HomeFuelSupplyUiModel(
                    items = items.orEmpty(),
                    isRefreshing = refreshing,
                )
            }
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .catch { emit(HomeFuelSupplyUiModel()) }
        .onEach {
            if (it.items.isEmpty()) {
                notifyState(BaseUiState.EmptyState)
                return@onEach
            }
            notifyState(BaseUiState.ShowState())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeFuelSupplyUiModel()
        )

    fun deleteItem(item: FuelSupplyDTO) {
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
