package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DailyReport(
    @SerialName("sum_in_all")
    val sumInAll: Double = 0.00,
    @SerialName("sum_in_all_formatted")
    val sumInAllFormatted: String = "0.00",
    @SerialName("sum_out_all")
    val sumOutAll: Double = 0.00,
    @SerialName("sum_out_all_formatted")
    val sumOutAllFormatted: String = "0.00",
    @SerialName("sum_payout_all_pend")
    val sumPayoutAllPend: Double = 0.00,
    @SerialName("sum_payout_all_pend_formatted")
    val sumPayoutAllPendFormatted: String = "0.00",
    @SerialName("balance_all")
    val balanceAll: Double = 0.00,
    @SerialName("balance_all_formatted")
    val balanceAllFormatted: String = "0.00"
)

@Serializable
data class DailyReportRequest(
    @SerialName("date_start")
    val start: String,
    @SerialName("date_end")
    val end: String

)