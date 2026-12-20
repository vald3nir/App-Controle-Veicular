package com.vald3nir.controleveicular.domain.utils

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

internal val LocaleBR: Locale = Locale.forLanguageTag("pt-BR")

private val formatoData: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun Double.emReais(): String = NumberFormat.getCurrencyInstance(LocaleBR).format(this)

internal fun Double.comDecimais(): String = NumberFormat.getNumberInstance(LocaleBR).apply {
    maximumFractionDigits = 2
}.format(this)

internal fun Int.comMilhar(): String = NumberFormat.getIntegerInstance(LocaleBR).format(this)

internal fun LocalDate.formatada(): String = format(formatoData)

internal fun Long.comoData(): LocalDate = LocalDate.ofEpochDay(this)

/** Aceita vírgula ou ponto como separador decimal. */
internal fun String.paraDecimal(): Double? = trim().replace(',', '.').toDoubleOrNull()
