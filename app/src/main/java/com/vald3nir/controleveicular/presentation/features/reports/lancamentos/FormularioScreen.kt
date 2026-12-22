@file:OptIn(ExperimentalMaterial3Api::class)

package com.vald3nir.controleveicular.presentation.features.reports.lancamentos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.controleveicular.presentation.components.CampoDinamico
import com.vald3nir.controleveicular.presentation.components.TelaBase

@Composable
internal fun FormularioScreen(
    viewModel: FormularioViewModel = hiltViewModel(),
    onVoltar: () -> Unit,
) {
    val valores by viewModel.valores.collectAsState()
    val veiculo by viewModel.veiculo.collectAsState()

    TelaBase(titulo = viewModel.categoria.tituloNovo, onVoltar = onVoltar) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            veiculo?.let {
                Text(
                    text = "${it.nome} • placa ${it.placa}",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
            viewModel.campos.forEach { campo ->
                CampoDinamico(
                    campo = campo,
                    valor = valores[campo.chave].orEmpty(),
                    aoAlterar = { novo -> viewModel.alterar(campo.chave, novo) },
                )
            }
            Button(onClick = viewModel::salvar, modifier = Modifier.fillMaxWidth()) {
                Text("Salvar")
            }
        }
    }
}
