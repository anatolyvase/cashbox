package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Receipt(
    @SerialName("id")
    val id: String,

    @SerialName("all_can_payout")
    val allCanPayout: String = "n",

    @SerialName("can_cancel")
    val canCancel: String,

    @SerialName("cashier_accept")
    val cashierAccept: String,

    @SerialName("cashier_paid")
    val cashierPaid: String?,

    @SerialName("cashier_reject")
    val cashierReject: String?,

    @SerialName("check_data_tz")
    val checkDataTz: String,

    @SerialName("disable_print")
    val disablePrint: String = "n",

    @SerialName("game_name")
    val gameName: String? = null,

    @SerialName("is_protected")
    val isProtected: String,

    @SerialName("payout_date_tz")
    val payoutDateTz: String?,

    @SerialName("receipt_owner")
    val receiptOwner: String,

    @SerialName("reject_date_tz")
    val rejectDateTz: String?,

    @SerialName("status")
    var status: String,

    @SerialName("sum_bets")
    val sumBets: Double,

    @SerialName("sum_bets_formatted")
    val sumBetsFormatted: String,

    @SerialName("sum_payout")
    var sumPayout: Double?,

    @SerialName("sum_payout_formatted")
    val sumPayoutFormatted: String?,

    @SerialName("sum_payout_wo_jackpot")
    val sumPayoutWithoutJackpot: Double?,

    @SerialName("event_date")
    val eventDate: Long,

    @SerialName("animation_duration")
    val animationDuration: Int
)
