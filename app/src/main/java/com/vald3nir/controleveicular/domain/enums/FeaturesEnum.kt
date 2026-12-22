package com.vald3nir.controleveicular.domain.enums

import androidx.compose.ui.graphics.vector.ImageVector
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog

internal enum class FeaturesEnum(val type: String, val description: String, val icon: ImageVector) {
    REPORT(type = "Relatório de gastos", description = "Total por categoria deste veículo", icon = ToolkitIconCatalog.BarChart),
    FUEL_SUPPLY(type = "Abastecimentos", description = "Combustível, litros e valor gasto", icon = ToolkitIconCatalog.LocalGasStation),
    ACCESSORIES(type = "Peças e acessórios", description = "Compras avulsas para o veículo", icon = ToolkitIconCatalog.ShoppingCart),
    MAINTENANCE(type = "Oficina e consertos", description = "Reparos, peças e mão de obra", icon = ToolkitIconCatalog.Build),
    PREVENTIVE_MAINTENANCE(type = "Manutenção preventiva", description = "Revisões com lembrete por tempo ou km", icon = ToolkitIconCatalog.EventRepeat),
    TAXES(type = "Impostos e taxas", description = "IPVA, licenciamento e outros vencimentos", icon = ToolkitIconCatalog.Receipt),
    TRAFFIC_VIOLATIONS(type = "Multas", description = "Infrações de trânsito", icon = ToolkitIconCatalog.Warning),
    INSURANCE(type = "Seguros", description = "Gestão de seguros veiculares", icon = ToolkitIconCatalog.CarCrash),
    PURCHASE_AND_SALE(type = "Compra e venda", description = "Histórico patrimonial do veículo", icon = ToolkitIconCatalog.SwapHoriz),
    FINANCING(type = "Financiamento", description = "Parcelas e vencimentos do boleto", icon = ToolkitIconCatalog.AccountBalance),
}