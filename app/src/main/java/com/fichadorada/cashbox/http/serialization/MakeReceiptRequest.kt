package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MakeReceiptRequest(
    val bill: String,
    val game: String,
    @SerialName("response_type")
    val responseType: String,
    val bets: List<Bet>
) {

    @Serializable
    data class Bet(
        val bet: String,
        @SerialName("bet_value")
        val betValue: String,
        @SerialName("bet_alias")
        val betAlias: String = "",
        val event: String,
        @SerialName("public_event")
        val publicEvent: String,
    )
}
