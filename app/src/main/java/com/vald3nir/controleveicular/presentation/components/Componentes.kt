@file:OptIn(ExperimentalMaterial3Api::class)

package com.vald3nir.controleveicular.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vald3nir.controleveicular.domain.models.CampoFormulario
import com.vald3nir.controleveicular.domain.models.TipoCampo
import com.vald3nir.controleveicular.domain.utils.formatada
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
internal fun TelaBase(
    titulo: String,
    onVoltar: (() -> Unit)? = null,
    floatingActionButton: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            TopAppBar(
                title = { Text(titulo) },
                navigationIcon = {
                    if (onVoltar != null) {
                        IconButton(onClick = onVoltar) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                        }
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        floatingActionButton = floatingActionButton,
        content = content,
    )
}

@Composable
internal fun EstadoVazio(mensagem: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier
        .fillMaxSize()
        .padding(32.dp), contentAlignment = Alignment.Center) {
        Text(
            text = mensagem,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Composable
internal fun DialogoConfirmacao(
    titulo: String,
    mensagem: String,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(mensagem) },
        confirmButton = { TextButton(onClick = onConfirmar) { Text("Excluir") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } },
    )
}

/** Renderiza o campo de formulário correspondente ao tipo definido em [CampoFormulario]. */
@Composable
internal fun CampoDinamico(campo: CampoFormulario, valor: String, aoAlterar: (String) -> Unit) {
    val rotulo = if (campo.obrigatorio) campo.rotulo else "${campo.rotulo} (opcional)"
    when (campo.tipo) {
        TipoCampo.TEXTO -> OutlinedTextField(
            value = valor,
            onValueChange = aoAlterar,
            label = { Text(rotulo) },
            supportingText = if (campo.ajuda != null) {
                { Text(campo.ajuda) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
        )

        TipoCampo.DECIMAL -> OutlinedTextField(
            value = valor,
            onValueChange = { novo ->
                if (novo.all { it.isDigit() || it == ',' || it == '.' }) aoAlterar(
                    novo
                )
            },
            label = { Text(rotulo) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            supportingText = if (campo.ajuda != null) {
                { Text(campo.ajuda) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
        )

        TipoCampo.INTEIRO -> OutlinedTextField(
            value = valor,
            onValueChange = { novo -> if (novo.all { it.isDigit() }) aoAlterar(novo) },
            label = { Text(rotulo) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            supportingText = if (campo.ajuda != null) {
                { Text(campo.ajuda) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
        )

        TipoCampo.OPCAO -> CampoOpcao(rotulo, valor, campo.opcoes, aoAlterar)
        TipoCampo.DATA -> CampoData(rotulo, valor, campo.ajuda, aoAlterar)
    }
}

@Composable
private fun CampoOpcao(
    rotulo: String,
    valor: String,
    opcoes: List<String>,
    aoAlterar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            readOnly = true,
            label = { Text(rotulo) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(modifier = Modifier
            .matchParentSize()
            .clickable { expandido = true })
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opcoes.forEach { opcao ->
                DropdownMenuItem(
                    text = { Text(opcao) },
                    onClick = {
                        aoAlterar(opcao)
                        expandido = false
                    },
                )
            }
        }
    }
}

/** O valor trafega como data ISO (yyyy-MM-dd) e é exibido como dd/MM/yyyy. */
@Composable
private fun CampoData(
    rotulo: String,
    valorIso: String,
    ajuda: String?,
    aoAlterar: (String) -> Unit
) {
    var aberto by remember { mutableStateOf(false) }
    val data = runCatching { LocalDate.parse(valorIso) }.getOrDefault(LocalDate.now())

    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = data.formatada(),
            onValueChange = {},
            readOnly = true,
            label = { Text(rotulo) },
            trailingIcon = {
                Icon(
                    Icons.Default.CalendarMonth,
                    contentDescription = "Escolher data"
                )
            },
            supportingText = if (ajuda != null) {
                { Text(ajuda) }
            } else null,
            modifier = Modifier.fillMaxWidth(),
        )
        Box(modifier = Modifier
            .matchParentSize()
            .clickable { aberto = true })
    }

    if (aberto) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = data.atStartOfDay(ZoneOffset.UTC).toInstant()
                .toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { aberto = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        estado.selectedDateMillis?.let { millis ->
                            val escolhida =
                                Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            aoAlterar(escolhida.toString())
                        }
                        aberto = false
                    },
                ) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { aberto = false }) { Text("Cancelar") } },
        ) {
            DatePicker(state = estado)
        }
    }
}
