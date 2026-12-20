@file:OptIn(ExperimentalMaterial3Api::class)

package com.vald3nir.controleveicular.presentation.features.veiculos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.vald3nir.controleveicular.domain.models.Veiculo
import com.vald3nir.controleveicular.presentation.components.DialogoConfirmacao
import com.vald3nir.controleveicular.presentation.components.EstadoVazio
import com.vald3nir.controleveicular.presentation.components.TelaBase

@Composable
internal fun VeiculosScreen(
    viewModel: VeiculosViewModel = hiltViewModel(),
    onAbrirVeiculo: (Long) -> Unit,
) {
    val veiculos by viewModel.veiculos.collectAsState()
    var mostrarCadastro by remember { mutableStateOf(false) }
    var veiculoParaExcluir by remember { mutableStateOf<Veiculo?>(null) }

    TelaBase(
        titulo = "Meus veículos",
        floatingActionButton = {
            FloatingActionButton(onClick = { mostrarCadastro = true }) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar veículo")
            }
        },
    ) { padding ->
        if (veiculos.isEmpty()) {
            EstadoVazio(
                mensagem = "Nenhum veículo cadastrado.\nToque em + para adicionar o primeiro.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(veiculos, key = { it.id }) { veiculo ->
                    Card(onClick = { onAbrirVeiculo(veiculo.id) }, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Icon(Icons.Default.DirectionsCar, contentDescription = null)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(veiculo.nome, style = MaterialTheme.typography.titleMedium)
                                Text(veiculo.placa, style = MaterialTheme.typography.bodyMedium)
                            }
                            IconButton(onClick = { veiculoParaExcluir = veiculo }) {
                                Icon(Icons.Default.Delete, contentDescription = "Excluir veículo")
                            }
                        }
                    }
                }
            }
        }
    }

    if (mostrarCadastro) {
        DialogoNovoVeiculo(
            onSalvar = { nome, placa ->
                viewModel.adicionar(nome, placa) { mostrarCadastro = false }
            },
            onCancelar = { mostrarCadastro = false },
        )
    }

    veiculoParaExcluir?.let { veiculo ->
        DialogoConfirmacao(
            titulo = "Excluir veículo",
            mensagem = "Todos os lançamentos de ${veiculo.nome} (${veiculo.placa}) também serão apagados.",
            onConfirmar = {
                viewModel.excluir(veiculo.id)
                veiculoParaExcluir = null
            },
            onCancelar = { veiculoParaExcluir = null },
        )
    }
}

@Composable
private fun DialogoNovoVeiculo(onSalvar: (String, String) -> Unit, onCancelar: () -> Unit) {
    var nome by remember { mutableStateOf("") }
    var placa by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Novo veículo") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nome,
                    onValueChange = { nome = it },
                    label = { Text("Veículo (ex.: Fiat Uno 2015)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = placa,
                    onValueChange = { placa = it.uppercase().take(8) },
                    label = { Text("Placa") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSalvar(nome, placa) }) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } },
    )
}
