package com.fichadorada.cashbox.feature.tables.models

import com.fichadorada.cashbox.http.serialization.BoxHistoryResponse

data class BoxHistory(
    val totalRefill: Double,
    val totalWithdraw: Double,

    val period: String,
    val cntAll: Int,
    val cnt: Int,
    val transactions: List<Transaction>
) {
    data class Transaction(
        val id: String,
        val date: String,
        val amount: Double,
        val color: TransactionColor,
    )

    enum class TransactionColor {
        POSITIVE,
        NEGATIVE;

        companion object {
            fun from(color: String): TransactionColor {
                return when (color) {
                    "green" -> POSITIVE
                    "red" -> NEGATIVE
                    else -> POSITIVE
                }
            }
        }
    }
}

fun BoxHistoryResponse.toDomain(): BoxHistory = BoxHistory(
    totalRefill = totalRefill.toDouble(),
    totalWithdraw = totalWithdraw.toDouble(),
    period = period,
    cntAll = cntAll,
    cnt = cnt,
    transactions = trans.map {
        BoxHistory.Transaction(
            id = it.id,
            date = it.dt,
            amount = it.moneySize.toDouble(),
            color = BoxHistory.TransactionColor.from(it.transClass)
        )
    }
)