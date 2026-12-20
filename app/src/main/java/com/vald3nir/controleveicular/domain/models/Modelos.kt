package com.vald3nir.controleveicular.domain.models

internal enum class Combustivel(val rotulo: String) {
    GASOLINA("Gasolina"),
    ETANOL("Etanol"),
    DIESEL("Diesel"),
    GNV("GNV"),
    ELETRICO("Elétrico"),
}

internal enum class TipoNegociacao(val rotulo: String) {
    COMPRA("Compra"),
    VENDA("Venda"),
}

internal enum class TipoImposto(val rotulo: String) {
    IPVA("IPVA"),
    LICENCIAMENTO("Licenciamento"),
    SEGURO("Seguro obrigatório"),
    OUTRA("Outra taxa"),
}

/** Cada categoria corresponde a uma funcionalidade de registro do app. */
internal enum class CategoriaLancamento(
    val titulo: String,
    val tituloNovo: String,
    val descricao: String,
) {
    ABASTECIMENTO("Abastecimentos", "Novo abastecimento", "Combustível, litros e valor gasto"),
    CONSERTO("Oficina e consertos", "Novo conserto", "Reparos, peças e mão de obra"),
    PREVENTIVA("Manutenção preventiva", "Nova manutenção preventiva", "Revisões com lembrete por tempo ou km"),
    IMPOSTO("Impostos e taxas", "Novo imposto ou taxa", "IPVA, licenciamento e outros vencimentos"),
    MULTA("Multas", "Nova multa", "Infrações de trânsito"),
    FINANCIAMENTO("Financiamento", "Novo financiamento", "Parcelas e vencimentos do boleto"),
    PECA("Peças e acessórios", "Nova compra de peça ou acessório", "Compras avulsas para o veículo"),
    NEGOCIACAO("Compra e venda", "Nova compra ou venda", "Histórico patrimonial do veículo"),
}

/** Categorias exibidas no relatório por veículo. */
internal enum class CategoriaRelatorio(val titulo: String) {
    COMBUSTIVEL("Combustível"),
    MANUTENCAO("Manutenção"),
    CONSERTOS("Consertos"),
    TAXAS_E_MULTAS("Taxas e multas"),
    COMPRA("Compra"),
    VENDA("Venda"),
}

internal data class Veiculo(
    val id: Long,
    val nome: String,
    val placa: String,
)

/** Item genérico exibido nas listas de lançamentos de qualquer categoria. */
internal data class ItemLancamento(
    val id: Long,
    val titulo: String,
    val detalhe: String,
    val valor: Double,
    val acaoLabel: String? = null,
)

internal data class RelatorioVeiculo(
    val totais: Map<CategoriaRelatorio, Double> = emptyMap(),
) {
    fun total(categoria: CategoriaRelatorio): Double = totais[categoria] ?: 0.0

    /** Tudo que foi gasto (a venda é receita e fica de fora). */
    val totalGastos: Double
        get() = CategoriaRelatorio.entries
            .filter { it != CategoriaRelatorio.VENDA }
            .sumOf { total(it) }

    val resultado: Double
        get() = total(CategoriaRelatorio.VENDA) - totalGastos
}
