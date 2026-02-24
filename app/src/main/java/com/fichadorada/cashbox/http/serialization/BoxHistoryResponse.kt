package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BoxHistoryResponse(
    @SerialName("total_refill")
    val totalRefill: String,
    @SerialName("total_withdraw")
    val totalWithdraw: String,
    val period: String,
    @SerialName("box_id")
    val boxId: Int,
    @SerialName("table_id")
    val tableId: Int,
    @SerialName("cnt_all")
    val cntAll: Int,
    val cnt: Int,
    val trans: List<Trans>
) {
    @Serializable
    data class Trans(
        val id: String,
        val dt: String,
        @SerialName("money_size")
        val moneySize: String,
        @SerialName("type_transactions")
        val typeTransactions: String,
        @SerialName("trans_type")
        val transType: String,
        @SerialName("trans_class")
        val transClass: String,
        val rn: String

    )
}
