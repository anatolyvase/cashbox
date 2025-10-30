package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BillInfo(
    val b1: Double = 0.00,
    val b2: Double = 0.00,
    val b3: Double = 0.00,
    val b4: Double = 0.00,
    val b5: Double = 0.00,
    val b6: Double = 0.00,
    @SerialName("min_bet")
    val minValue: Double,
    @SerialName("max_bet")
    val maxValue: Double,
    val bill: Int = 0,
    val symbol: String = "$",
    val iso: String = "USD",
    val precision: Int = 0
)
