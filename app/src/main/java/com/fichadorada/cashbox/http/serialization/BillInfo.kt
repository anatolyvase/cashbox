package com.fichadorada.cashbox.http.serialization

import com.fichadorada.cashbox.utils.MoneyFormatter
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BillInfo(
    val b1: String = "0",
    val b2: String = "0",
    val b3: String = "0",
    val b4: String = "0",
    val b5: String = "0",
    val b6: String = "0",
    @SerialName("min_bet")
    val minValue: Double,
    @SerialName("max_bet")
    val maxValue: Double,
    val bill: Int = 0,
    val symbol: String = "$",
    val iso: String = "USD",
    val precision: Int = 0
) {
    fun getButtons(): List<String> {
        return listOf(
            b1,
            b2,
            b3,
            b4,
            b5,
            b6
        )
    }
}