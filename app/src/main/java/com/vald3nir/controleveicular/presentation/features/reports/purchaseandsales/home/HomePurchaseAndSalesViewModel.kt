package com.vald3nir.controleveicular.presentation.features.reports.purchaseandsales.home

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.PurchaseAndSalesDTO
import com.vald3nir.controleveicular.repository.usecases.PurchaseAndSalesUseCase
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
internal class HomePurchaseAndSalesViewModel @Inject constructor(
    private val useCase: PurchaseAndSalesUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {
    val selectedVehicleIdFlow = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)

    val uiModel: StateFlow<HomePurchaseAndSalesUiModel> =
        selectedVehicleIdFlow.flatMapLatest { vehicleId ->
            if (vehicleId.isNullOrBlank()) {
                combine(flowOf(emptyList<PurchaseAndSalesDTO>()), isRefreshing) { items, refreshing ->
                    HomePurchaseAndSalesUiModel(items, refreshing)
                }
            } else {
                combine(useCase.loadItemsStateFlow(vehicleId), isRefreshing) { items, refreshing ->
                    HomePurchaseAndSalesUiModel(items.orEmpty(), refreshing)
                }
            }
        }.onStart { notifyState(BaseUiState.LoadingState) }
            .catch { emit(HomePurchaseAndSalesUiModel()) }
            .onEach {
                if (it.items.isEmpty()) notifyState(BaseUiState.EmptyState)
                else notifyState(BaseUiState.ShowState())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomePurchaseAndSalesUiModel())

    fun deleteItem(item: PurchaseAndSalesDTO) {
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
