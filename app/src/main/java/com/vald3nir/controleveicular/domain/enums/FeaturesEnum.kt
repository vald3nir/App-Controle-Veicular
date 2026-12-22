package com.vald3nir.controleveicular.domain.enums

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.ui.graphics.vector.ImageVector
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog

internal enum class FeaturesEnum(title: String, description: String, icon: ImageVector) {
    REPORT(title = "Relatório", description = "Visualize o relatório do veículo", icon = ToolkitIconCatalog.LocalGasStation),
    ABASTECIMENTO(title = "Abastecimento", description = "Registre o abastecimento do veículo", icon = Icons.Default.LocalGasStation),
    MANUTENCAO(title = "Manutenção", description = "Registre a manutenção do veículo", icon = Icons.Default.LocalGasStation),
    DESPESA(title = "Despesa", description = "Registre uma despesa do veículo", icon = Icons.Default.LocalGasStation),
    VIAGEM(title = "Viagem", description = "Registre uma viagem do veículo", icon = Icons.Default.LocalGasStation),
}