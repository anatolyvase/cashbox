package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MakeReceiptRequest(
    val bill: Int,
    val game: Int,
    @SerialName("response_type")
    val responseType: String,
    val bets: List<Bet>
) {

    @Serializable
    data class Bet(
        val bet: String,
        @SerialName("bet_value")
        val betValue: Double,
        @SerialName("bet_alias")
        val betAlias: String = "",
        val event: String,
        @SerialName("public_event")
        val publicEvent: String,
    )
}
