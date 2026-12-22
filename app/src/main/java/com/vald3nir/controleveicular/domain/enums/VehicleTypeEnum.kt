package com.vald3nir.controleveicular.domain.enums

internal enum class VehicleTypeEnum(val value: String) {
    CAR("Carro"),
    MOTORCYCLE("Moto"),
    TRUCK("Caminhão"),
    BUS("Ônibus"),
    VAN("Van"),
    PICKUP("Picape"),
    SUV("SUV"),
    TRACTOR("Trator"),
    BICYCLE("Bicicleta"),
    SCOOTER("Patinete"),
    TRAILER("Reboque"),
    MOTORHOME("Motorhome"),
    BOAT("Barco"),
    OTHER("Outro");

    companion object {
        fun from(value: String?) = entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: OTHER
    }
}

