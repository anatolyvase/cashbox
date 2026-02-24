package com.fichadorada.cashbox.feature.tables.models

import com.fichadorada.cashbox.http.serialization.BoxDto

data class Box(
    val id: Int,
    val num: Int,
    val state: BoxState,
    val balance: String,
    val payout: String
)

fun BoxDto.toDomain(): Box =
    Box(
        id = boxId.toInt(),
        num = boxNum.toInt(),
        state = BoxState.from(state),
        balance = balance,
        payout = payoutSum
    )
