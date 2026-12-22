package com.vald3nir.controleveicular.domain.enums

internal enum class TaxeTypeEnum(val value: String) {
    IPVA("IPVA"),
    LICENCIAMENTO("Licenciamento"),
    SEGURO("Seguro obrigatório"),
    TRANSFERENCIA("Transferência de veículo"),
    DUT("DUT"),
    VISTORIA("Inspeção veicular"),
    OUTRA("Outra taxa"),
}