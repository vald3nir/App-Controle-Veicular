package com.vald3nir.controleveicular.presentation.features.reports.accessories.home

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.AccessoriesDTO
import com.vald3nir.controleveicular.repository.usecases.AccessoriesUseCase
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
internal class HomeAccessoriesViewModel @Inject constructor(
    private val useCase: AccessoriesUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val selectedVehicleIdFlow = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)

    val uiModel: StateFlow<HomeAccessoriesUiModel> = selectedVehicleIdFlow.flatMapLatest { vehicleId ->
        if (vehicleId.isNullOrBlank()) {
            combine(flowOf(emptyList<AccessoriesDTO>()), isRefreshing) { items, refreshing ->
                HomeAccessoriesUiModel(items = items, isRefreshing = refreshing)
            }
        } else {
            combine(
                useCase.loadItemsStateFlow(vehicleId),
                isRefreshing,
            ) { items, refreshing ->
                HomeAccessoriesUiModel(
                    items = items.orEmpty(),
                    isRefreshing = refreshing,
                )
            }
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .catch { emit(HomeAccessoriesUiModel()) }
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
            initialValue = HomeAccessoriesUiModel()
        )

    fun deleteItem(item: AccessoriesDTO) {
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
