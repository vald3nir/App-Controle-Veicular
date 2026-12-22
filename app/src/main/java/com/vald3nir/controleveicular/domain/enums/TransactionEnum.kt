package com.vald3nir.controleveicular.domain.enums

internal enum class TransactionEnum(val value: String) {
    PURCHASE("Compra"),
    SALES("Venda"),
    DOWN_PAYMENT_AMOUNT("Entrada"),
    FINANCING_INSTALLMENT("Parcela"),
}