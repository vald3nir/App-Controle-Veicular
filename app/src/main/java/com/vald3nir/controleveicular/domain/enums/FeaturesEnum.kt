package com.vald3nir.controleveicular.domain.enums

import androidx.compose.ui.graphics.vector.ImageVector
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog

internal enum class FeaturesEnum(val title: String, val description: String, val icon: ImageVector) {
    REPORT(title = "Relatório de gastos", description = "Total por categoria deste veículo", icon = ToolkitIconCatalog.BarChart),
    FUEL_SUPPLY(title = "Abastecimentos", description = "Combustível, litros e valor gasto", icon = ToolkitIconCatalog.LocalGasStation),
    MAINTENANCE(title = "Oficina e consertos", description = "Reparos, peças e mão de obra", icon = ToolkitIconCatalog.Build),
    PREVENTIVE_MAINTENANCE(title = "Manutenção preventiva", description = "Revisões com lembrete por tempo ou km", icon = ToolkitIconCatalog.EventRepeat),
    TAXES(title = "Impostos e taxas", description = "IPVA, licenciamento e outros vencimentos", icon = ToolkitIconCatalog.Receipt),
    TRAFFIC_VIOLATIONS(title = "Multas", description = "Infrações de trânsito", icon = ToolkitIconCatalog.Warning),
    FINANCING(title = "Financiamento", description = "Parcelas e vencimentos do boleto", icon = ToolkitIconCatalog.AccountBalance),
    ACCESSORIES(title = "Peças e acessórios", description = "Compras avulsas para o veículo", icon = ToolkitIconCatalog.ShoppingCart),
    PURCHASE_AND_SALE(title = "Compra e venda", description = "Histórico patrimonial do veículo", icon = ToolkitIconCatalog.SwapHoriz)
}