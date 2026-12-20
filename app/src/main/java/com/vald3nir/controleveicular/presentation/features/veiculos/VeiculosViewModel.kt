package com.vald3nir.controleveicular.presentation.features.veiculos

import androidx.lifecycle.viewModelScope
import com.vald3nir.controleveicular.domain.models.Veiculo
import com.vald3nir.controleveicular.repository.ControleVeicularRepository
import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class VeiculosViewModel @Inject constructor(
    private val repositorio: ControleVeicularRepository,
    parameters: BaseViewModelParameters,
) : BaseViewModel(parameters) {

    val veiculos: StateFlow<List<Veiculo>> = repositorio.observarVeiculos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun adicionar(nome: String, placa: String, aoConcluir: () -> Unit) {
        val placaNormalizada = placa.filter { it.isLetterOrDigit() }.uppercase()
        if (nome.isBlank() || placaNormalizada.isBlank()) {
            notifyUiMessage("Informe o nome e a placa do veículo.")
            return
        }
        viewModelScope.launch {
            repositorio.salvarVeiculo(nome = nome.trim(), placa = placaNormalizada)
            aoConcluir()
        }
    }

    fun excluir(id: Long) {
        viewModelScope.launch { repositorio.excluirVeiculo(id) }
    }
}
