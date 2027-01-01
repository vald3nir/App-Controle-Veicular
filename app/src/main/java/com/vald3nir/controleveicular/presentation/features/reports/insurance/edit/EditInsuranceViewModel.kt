package com.vald3nir.controleveicular.presentation.features.reports.insurance.edit

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.dtos.InsuranceDTO
import com.vald3nir.controleveicular.repository.usecases.InsuranceUseCase
import com.vald3nir.toolkit.core.baseclasses.BaseUiState
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import com.vald3nir.toolkit.core.utils.extensions.encodeAppDate
import com.vald3nir.toolkit.core.utils.extensions.getShortDate
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class EditInsuranceViewModel @Inject constructor(
    private val useCase: InsuranceUseCase,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val itemIdFlow = MutableStateFlow<String?>(null)
    var vehicleId: String? = null

    val uiModel: StateFlow<EditInsuranceUiModel> = itemIdFlow.flatMapLatest { id ->
        if (id.isNullOrBlank()) {
            flowOf(EditInsuranceUiModel())
        } else {
            useCase.loadByIdFlow(id).map { item ->
                EditInsuranceUiModel(
                    item ?: InsuranceDTO(vehicleId = vehicleId, date = getShortDate().encodeAppDate())
                )
            }
        }
    }.onStart { notifyState(BaseUiState.LoadingState) }
        .catch { emit(EditInsuranceUiModel()) }
        .onEach { notifyState(BaseUiState.ShowState()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EditInsuranceUiModel()
        )

    fun updateItem(item: InsuranceDTO?) {
        runTaskUiState {
            useCase.updateItem(item)
            notifyState(BaseUiState.IdleState)
            navigateBack()
        }
    }
}
