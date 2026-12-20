package com.vald3nir.controleveicular.repository.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Datas são guardadas como LocalDate.toEpochDay().

@Entity(tableName = "veiculos")
internal data class VeiculoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val placa: String,
)

@Entity(
    tableName = "abastecimentos",
    foreignKeys = [ForeignKey(VeiculoEntity::class, ["id"], ["veiculoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("veiculoId")],
)
internal data class AbastecimentoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val veiculoId: Long,
    val combustivel: String,
    val litros: Double,
    val valor: Double,
    val data: Long,
)

@Entity(
    tableName = "consertos",
    foreignKeys = [ForeignKey(VeiculoEntity::class, ["id"], ["veiculoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("veiculoId")],
)
internal data class ConsertoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val veiculoId: Long,
    val tipoReparo: String,
    val pecas: String,
    val valorPecas: Double,
    val valorMaoDeObra: Double,
    val data: Long,
)

@Entity(
    tableName = "manutencoes_preventivas",
    foreignKeys = [ForeignKey(VeiculoEntity::class, ["id"], ["veiculoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("veiculoId")],
)
internal data class PreventivaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val veiculoId: Long,
    val servico: String,
    val data: Long,
    val custoProdutos: Double,
    val custoMaoDeObra: Double,
    val intervaloMeses: Int?,
    val intervaloKm: Int?,
    val kmRealizado: Int?,
)

@Entity(
    tableName = "impostos_taxas",
    foreignKeys = [ForeignKey(VeiculoEntity::class, ["id"], ["veiculoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("veiculoId")],
)
internal data class ImpostoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val veiculoId: Long,
    val tipo: String,
    val valor: Double,
    val vencimento: Long,
    val pago: Boolean = false,
)

@Entity(
    tableName = "multas",
    foreignKeys = [ForeignKey(VeiculoEntity::class, ["id"], ["veiculoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("veiculoId")],
)
internal data class MultaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val veiculoId: Long,
    val descricao: String,
    val valor: Double,
    val data: Long,
)

@Entity(
    tableName = "financiamentos",
    foreignKeys = [ForeignKey(VeiculoEntity::class, ["id"], ["veiculoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("veiculoId")],
)
internal data class FinanciamentoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val veiculoId: Long,
    val totalParcelas: Int,
    val valorParcela: Double,
    val primeiroVencimento: Long,
    val parcelasPagas: Int = 0,
)

@Entity(
    tableName = "pecas_acessorios",
    foreignKeys = [ForeignKey(VeiculoEntity::class, ["id"], ["veiculoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("veiculoId")],
)
internal data class PecaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val veiculoId: Long,
    val descricao: String,
    val valor: Double,
    val data: Long,
)

@Entity(
    tableName = "negociacoes",
    foreignKeys = [ForeignKey(VeiculoEntity::class, ["id"], ["veiculoId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("veiculoId")],
)
internal data class NegociacaoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val veiculoId: Long,
    val tipo: String,
    val valor: Double,
    val data: Long,
    val observacao: String,
)
