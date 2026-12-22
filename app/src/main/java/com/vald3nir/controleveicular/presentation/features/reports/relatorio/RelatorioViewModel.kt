package com.vald3nir.controleveicular.presentation.features.reports.relatorio

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.models.RelatorioVeiculo
import com.vald3nir.controleveicular.domain.models.Veiculo
import com.vald3nir.controleveicular.presentation.features.app.AppRoutes
import com.vald3nir.controleveicular.repository.ControleVeicularRepository
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
internal class RelatorioViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repositorio: ControleVeicularRepository,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    private val veiculoId: Long = checkNotNull(savedStateHandle.get<Long>(AppRoutes.VEHICLE_ID))

    val veiculo: StateFlow<Veiculo?> = repositorio.observarVeiculo(veiculoId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val relatorio: StateFlow<RelatorioVeiculo> = repositorio.observarRelatorio(veiculoId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RelatorioVeiculo())
}
