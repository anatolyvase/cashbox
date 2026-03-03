package com.fichadorada.cashbox.feature.report.model

import com.fichadorada.cashbox.http.serialization.TablesAggregation

data class TablesStatistics(
    val acceptedByCashier: Double,
    val acceptedByTable: Double,
    val payout: Double,
    val totalIncome: Double,
)


fun TablesAggregation.toDomain() = TablesStatistics(
    acceptedByCashier = inCashier.toDouble(),
    acceptedByTable = inWallet.toDouble(),
    payout = out.toDouble(),
    totalIncome = (inWallet.toDouble() + inCashier.toDouble()) - out.toDouble()
)