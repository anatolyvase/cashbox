package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BalanceResponse(
    val balance: String,
    @SerialName("balance_num")
    val balanceNum: Double,
    val ts: String
)
