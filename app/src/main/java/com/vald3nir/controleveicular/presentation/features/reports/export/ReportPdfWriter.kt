package com.vald3nir.controleveicular.presentation.features.reports.export

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.vald3nir.controleveicular.domain.enums.FeaturesEnum
import java.io.OutputStream
import java.text.NumberFormat
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object ReportPdfWriter {
    private val brazilianLocale = Locale.forLanguageTag("pt-BR")
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", brazilianLocale)
    private val monthFormatter = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", brazilianLocale)

    fun write(
        output: OutputStream,
        model: ReportExportUiModel,
        selectedFeatures: Set<FeaturesEnum>,
    ) {
        val document = PdfDocument()
        try {
            val writer = PageWriter(document)
            val selectedEntries = model.entries.filter { it.feature in selectedFeatures }
            val expenses = selectedEntries.filterNot { it.isIncome }.sumOf { it.amount }
            val income = selectedEntries.filter { it.isIncome }.sumOf { it.amount }

            writer.heading("Relatório do veículo")
            model.vehicle?.let {
                writer.text("${it.description.orEmpty()} • ${it.plate.orEmpty()}", size = 14f)
            }
            writer.text("Gerado em ${LocalDate.now().format(dateFormatter)}")
            writer.gap()
            writer.heading("Resumo")
            writer.text("Total de despesas: ${expenses.toCurrency()}")
            writer.text("Total de créditos: ${income.toCurrency()}")
            writer.text("Saldo: ${(income - expenses).toCurrency()}")

            selectedFeatures.sortedBy { it.ordinal }.forEach { feature ->
                val featureEntries = selectedEntries.filter { it.feature == feature }
                val featureExpenses = featureEntries.filterNot { it.isIncome }.sumOf { it.amount }
                val featureIncome = featureEntries.filter { it.isIncome }.sumOf { it.amount }
                writer.gap()
                writer.heading(feature.type)
                writer.text("${featureEntries.size} lançamento(s) • Despesas: ${featureExpenses.toCurrency()}")
                if (featureIncome > 0.0) writer.text("Créditos: ${featureIncome.toCurrency()}")
                if (featureEntries.isEmpty()) {
                    writer.text("Nenhum lançamento cadastrado.")
                } else {
                    featureEntries.sortedBy { it.parsedDate() ?: LocalDate.MAX }.forEach { entry ->
                        writer.entry(
                            title = "${entry.date.toDisplayDate()} • ${entry.description.ifBlank { "Sem descrição" }}",
                            amount = entry.amount.toCurrency(),
                            isIncome = entry.isIncome,
                        )
                    }
                }
            }

            writer.gap()
            writer.heading("Linha do tempo mensal")
            writer.text("Movimentações agrupadas por mês, no formato de fatura.")
            if (selectedEntries.isEmpty()) {
                writer.text("Nenhum lançamento nas categorias selecionadas.")
            } else {
                val monthlyGroups = selectedEntries
                    .sortedBy { it.parsedDate() ?: LocalDate.MAX }
                    .groupBy { entry ->
                        entry.parsedDate()?.let { YearMonth.from(it) }
                    }
                monthlyGroups.forEach { (month, entries) ->
                    writer.gap()
                    writer.subheading(month?.format(monthFormatter)?.replaceFirstChar { it.titlecase(brazilianLocale) }
                        ?: "Data não informada")
                    val monthExpenses = entries.filterNot { it.isIncome }.sumOf { it.amount }
                    val monthIncome = entries.filter { it.isIncome }.sumOf { it.amount }
                    writer.text("Despesas: ${monthExpenses.toCurrency()} • Créditos: ${monthIncome.toCurrency()}")
                    entries.forEach { entry ->
                        writer.entry(
                            title = "${entry.date.toDisplayDate()} • ${entry.feature.type}: " +
                                entry.description.ifBlank { "Sem descrição" },
                            amount = entry.amount.toCurrency(),
                            isIncome = entry.isIncome,
                        )
                    }
                }
            }

            writer.finish()
            document.writeTo(output)
        } finally {
            document.close()
        }
    }

    private fun ReportExportEntry.parsedDate(): LocalDate? {
        val value = date?.trim().orEmpty()
        return runCatching {
            if (value.length >= 10 && value[4] == '-') {
                LocalDate.parse(value.take(10))
            } else {
                LocalDate.parse(value, dateFormatter)
            }
        }.getOrNull()
    }

    private fun String?.toDisplayDate(): String {
        val value = this?.trim().orEmpty()
        if (value.isBlank()) return "Data não informada"
        val parsed = runCatching {
            if (value.length >= 10 && value[4] == '-') LocalDate.parse(value.take(10))
            else LocalDate.parse(value, dateFormatter)
        }.getOrNull()
        return parsed?.format(dateFormatter) ?: value
    }

    private fun Double.toCurrency(): String = NumberFormat.getCurrencyInstance(brazilianLocale).format(this)

    private class PageWriter(private val document: PdfDocument) {
        private val pageWidth = 595
        private val pageHeight = 842
        private val left = 44f
        private val right = 551f
        private var pageNumber = 0
        private var page: PdfDocument.Page? = null
        private var y = 0f

        init {
            startPage()
        }

        fun heading(value: String) {
            ensureSpace(32f)
            drawLeft(value, 20f, bold = true)
            y += 12f
        }

        fun subheading(value: String) {
            ensureSpace(25f)
            drawLeft(value, 14f, bold = true)
        }

        fun text(value: String, size: Float = 11f) {
            ensureSpace(size + 8f)
            drawLeft(value, size)
        }

        fun entry(title: String, amount: String, isIncome: Boolean) {
            ensureSpace(28f)
            val canvas = requireNotNull(page).canvas
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 10f
                color = if (isIncome) 0xFF176B36.toInt() else 0xFF202124.toInt()
            }
            val amountPaint = Paint(paint).apply { textAlign = Paint.Align.RIGHT }
            val availableWidth = right - left - 120f
            canvas.drawText(ellipsize(title, paint, availableWidth), left, y, paint)
            canvas.drawText(amount, right, y, amountPaint)
            y += 16f
        }

        fun gap() {
            y += 8f
            ensureSpace(1f)
        }

        fun finish() {
            page?.let(document::finishPage)
            page = null
        }

        private fun drawLeft(value: String, size: Float, bold: Boolean = false) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = size
                color = 0xFF202124.toInt()
                typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            }
            requireNotNull(page).canvas.drawText(ellipsize(value, paint, right - left), left, y, paint)
            y += size + 8f
        }

        private fun ensureSpace(height: Float) {
            if (y + height > pageHeight - 42f) {
                page?.let(document::finishPage)
                startPage()
            }
        }

        private fun startPage() {
            pageNumber++
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = document.startPage(pageInfo)
            y = 52f
        }

        private fun ellipsize(value: String, paint: Paint, availableWidth: Float): String {
            if (paint.measureText(value) <= availableWidth) return value
            var shortened = value
            while (shortened.isNotEmpty() && paint.measureText("$shortened…") > availableWidth) {
                shortened = shortened.dropLast(1)
            }
            return "$shortened…"
        }
    }
}
