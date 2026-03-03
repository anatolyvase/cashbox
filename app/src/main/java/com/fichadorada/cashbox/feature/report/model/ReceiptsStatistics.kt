package com.fichadorada.cashbox.feature.report.model

import com.fichadorada.cashbox.http.serialization.ReceiptsAggregation

data class ReceiptsStatistics(
    val total: Double,
    val payout: Double,
    val income: Double,
    val pending: Double,
    val accepted: Int,
    val rejected: Int
)

fun ReceiptsAggregation.toDomain() = ReceiptsStatistics(
    total = sumBetsAllNum.toDouble(),
    payout = sumPayoutAllNum.toDouble(),
    income = sumBetsAllNum.toDouble() - sumPayoutAllNum.toDouble(),
    pending = sumPayoutAllPendNum.toDouble(),
    accepted = receiptsCnt.toInt(),
    rejected = receiptsCntRej.toInt()
)

