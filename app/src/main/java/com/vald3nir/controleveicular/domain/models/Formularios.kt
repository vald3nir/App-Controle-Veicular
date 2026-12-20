package com.vald3nir.controleveicular.domain.models

import com.vald3nir.controleveicular.domain.utils.paraDecimal
import java.time.LocalDate

internal enum class TipoCampo { TEXTO, DECIMAL, INTEIRO, DATA, OPCAO }

internal data class CampoFormulario(
    val chave: String,
    val rotulo: String,
    val tipo: TipoCampo,
    val obrigatorio: Boolean = true,
    val opcoes: List<String> = emptyList(),
    val ajuda: String? = null,
)

internal object Chave {
    const val COMBUSTIVEL = "combustivel"
    const val LITROS = "litros"
    const val VALOR = "valor"
    const val DATA = "data"
    const val TIPO_REPARO = "tipoReparo"
    const val PECAS = "pecas"
    const val VALOR_PECAS = "valorPecas"
    const val VALOR_MAO_DE_OBRA = "valorMaoDeObra"
    const val SERVICO = "servico"
    const val CUSTO_PRODUTOS = "custoProdutos"
    const val CUSTO_MAO_DE_OBRA = "custoMaoDeObra"
    const val INTERVALO_MESES = "intervaloMeses"
    const val INTERVALO_KM = "intervaloKm"
    const val KM_ATUAL = "kmAtual"
    const val TIPO_IMPOSTO = "tipoImposto"
    const val VENCIMENTO = "vencimento"
    const val DESCRICAO = "descricao"
    const val TOTAL_PARCELAS = "totalParcelas"
    const val VALOR_PARCELA = "valorParcela"
    const val PRIMEIRO_VENCIMENTO = "primeiroVencimento"
    const val TIPO_NEGOCIACAO = "tipoNegociacao"
    const val OBSERVACAO = "observacao"
}

/** Campos do formulário de cada categoria (o veículo e a placa vêm do veículo selecionado). */
internal fun CategoriaLancamento.campos(): List<CampoFormulario> = when (this) {
    CategoriaLancamento.ABASTECIMENTO -> listOf(
        CampoFormulario(Chave.COMBUSTIVEL, "Tipo de combustível", TipoCampo.OPCAO, opcoes = Combustivel.entries.map { it.rotulo }),
        CampoFormulario(Chave.LITROS, "Quantidade (litros)", TipoCampo.DECIMAL),
        CampoFormulario(Chave.VALOR, "Valor gasto (R$)", TipoCampo.DECIMAL),
        CampoFormulario(Chave.DATA, "Data do abastecimento", TipoCampo.DATA),
    )

    CategoriaLancamento.CONSERTO -> listOf(
        CampoFormulario(Chave.TIPO_REPARO, "Tipo de reparo realizado", TipoCampo.TEXTO),
        CampoFormulario(Chave.PECAS, "Peças substituídas", TipoCampo.TEXTO, obrigatorio = false),
        CampoFormulario(Chave.VALOR_PECAS, "Valor das peças (R$)", TipoCampo.DECIMAL),
        CampoFormulario(Chave.VALOR_MAO_DE_OBRA, "Valor da mão de obra (R$)", TipoCampo.DECIMAL),
        CampoFormulario(Chave.DATA, "Data do serviço", TipoCampo.DATA),
    )

    CategoriaLancamento.PREVENTIVA -> listOf(
        CampoFormulario(Chave.SERVICO, "Serviço (ex.: troca de óleo)", TipoCampo.TEXTO),
        CampoFormulario(Chave.DATA, "Data do serviço", TipoCampo.DATA),
        CampoFormulario(Chave.CUSTO_PRODUTOS, "Custo dos produtos (R$)", TipoCampo.DECIMAL),
        CampoFormulario(Chave.CUSTO_MAO_DE_OBRA, "Custo da mão de obra (R$)", TipoCampo.DECIMAL),
        CampoFormulario(
            Chave.INTERVALO_MESES, "Repetir a cada (meses)", TipoCampo.INTEIRO, obrigatorio = false,
            ajuda = "Informe o intervalo por tempo, por quilometragem ou os dois.",
        ),
        CampoFormulario(Chave.INTERVALO_KM, "Repetir a cada (km)", TipoCampo.INTEIRO, obrigatorio = false),
        CampoFormulario(
            Chave.KM_ATUAL, "Quilometragem atual (km)", TipoCampo.INTEIRO, obrigatorio = false,
            ajuda = "Usada para calcular a quilometragem da próxima manutenção.",
        ),
    )

    CategoriaLancamento.IMPOSTO -> listOf(
        CampoFormulario(Chave.TIPO_IMPOSTO, "Tipo", TipoCampo.OPCAO, opcoes = TipoImposto.entries.map { it.rotulo }),
        CampoFormulario(Chave.VALOR, "Valor (R$)", TipoCampo.DECIMAL),
        CampoFormulario(
            Chave.VENCIMENTO, "Data de vencimento", TipoCampo.DATA,
            ajuda = "Você será avisado por notificação um dia antes do vencimento.",
        ),
    )

    CategoriaLancamento.MULTA -> listOf(
        CampoFormulario(Chave.DESCRICAO, "Infração / descrição", TipoCampo.TEXTO),
        CampoFormulario(Chave.VALOR, "Valor (R$)", TipoCampo.DECIMAL),
        CampoFormulario(Chave.DATA, "Data da infração", TipoCampo.DATA),
    )

    CategoriaLancamento.FINANCIAMENTO -> listOf(
        CampoFormulario(Chave.TOTAL_PARCELAS, "Número total de parcelas", TipoCampo.INTEIRO),
        CampoFormulario(Chave.VALOR_PARCELA, "Valor de cada parcela (R$)", TipoCampo.DECIMAL),
        CampoFormulario(
            Chave.PRIMEIRO_VENCIMENTO, "Vencimento da primeira parcela", TipoCampo.DATA,
            ajuda = "As demais parcelas vencem no mesmo dia dos meses seguintes, com aviso um dia antes.",
        ),
    )

    CategoriaLancamento.PECA -> listOf(
        CampoFormulario(Chave.DESCRICAO, "Peça ou acessório", TipoCampo.TEXTO),
        CampoFormulario(Chave.VALOR, "Valor (R$)", TipoCampo.DECIMAL),
        CampoFormulario(Chave.DATA, "Data da compra", TipoCampo.DATA),
    )

    CategoriaLancamento.NEGOCIACAO -> listOf(
        CampoFormulario(Chave.TIPO_NEGOCIACAO, "Operação", TipoCampo.OPCAO, opcoes = TipoNegociacao.entries.map { it.rotulo }),
        CampoFormulario(
            Chave.VALOR, "Valor (R$)", TipoCampo.DECIMAL,
            ajuda = "Em compras financiadas, informe só a entrada: as parcelas pagas são somadas automaticamente.",
        ),
        CampoFormulario(Chave.DATA, "Data da operação", TipoCampo.DATA),
        CampoFormulario(Chave.OBSERVACAO, "Observações (vendedor, comprador...)", TipoCampo.TEXTO, obrigatorio = false),
    )
}

/** Valores iniciais: data de hoje nos campos de data e a primeira opção nas listas. */
internal fun List<CampoFormulario>.valoresIniciais(): Map<String, String> = associate { campo ->
    campo.chave to when (campo.tipo) {
        TipoCampo.DATA -> LocalDate.now().toString()
        TipoCampo.OPCAO -> campo.opcoes.first()
        else -> ""
    }
}

/** Devolve a mensagem de erro ou null quando os dados estão válidos. */
internal fun CategoriaLancamento.validar(valores: Map<String, String>): String? {
    for (campo in campos()) {
        val valor = valores[campo.chave].orEmpty().trim()
        if (valor.isEmpty()) {
            if (campo.obrigatorio) return "Preencha o campo \"${campo.rotulo}\"."
            continue
        }
        when (campo.tipo) {
            TipoCampo.DECIMAL -> if (valor.paraDecimal() == null) return "Valor inválido em \"${campo.rotulo}\"."
            TipoCampo.INTEIRO -> if (valor.toIntOrNull() == null) return "Número inválido em \"${campo.rotulo}\"."
            else -> Unit
        }
    }
    return when (this) {
        CategoriaLancamento.PREVENTIVA -> {
            val meses = valores[Chave.INTERVALO_MESES].orEmpty().toIntOrNull() ?: 0
            val km = valores[Chave.INTERVALO_KM].orEmpty().toIntOrNull() ?: 0
            if (meses <= 0 && km <= 0) "Informe o intervalo da próxima manutenção (meses e/ou km)." else null
        }

        CategoriaLancamento.FINANCIAMENTO -> {
            val parcelas = valores[Chave.TOTAL_PARCELAS].orEmpty().toIntOrNull() ?: 0
            if (parcelas <= 0) "O número de parcelas deve ser maior que zero." else null
        }

        CategoriaLancamento.ABASTECIMENTO -> {
            val litros = valores[Chave.LITROS].orEmpty().paraDecimal() ?: 0.0
            if (litros <= 0.0) "A quantidade de litros deve ser maior que zero." else null
        }

        else -> null
    }
}
