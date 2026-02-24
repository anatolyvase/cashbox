package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BoxDto(
    @SerialName("balance")
    val balance: String,

    @SerialName("box_id")
    val boxId: String,

    @SerialName("box_num")
    val boxNum: String,

    val state: String,

    val pin: String? = null,

    @SerialName("payout_sum")
    val payoutSum: String
)

@Serializable
data class TableDto(
    @SerialName("table_name")
    val tableName: String,

    @SerialName("table_status")
    val tableStatus: String,

    @SerialName("table_class")
    val tableClass: String,

    val boxes: List<BoxDto>
)

typealias TablesResponseDto = Map<Int, TableDto>
