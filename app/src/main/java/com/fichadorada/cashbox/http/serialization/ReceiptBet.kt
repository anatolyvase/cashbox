package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class ReceiptBet(
    @SerialName("bet_event")
    val betEvent: String,
    val receipt: String,
    @SerialName("bet_sum")
    val betSum: Double,
    @SerialName("bet_value")
    val betValue: String,
    @SerialName("bet_name")
    val betName: String,
    val status: String,
    val payout: Double?,
    @SerialName("payout_num")
    val payoutNum: Double?,
    @SerialName("public_id")
    val publicId: String,
    @SerialName("fid_group")
    val fidGroup: String?,
    @SerialName("bet_alias")
    val betAlias: String?,
    @SerialName("bet_need_translate")
    val needTranslate: String,
    @SerialName("event_date")
    val eventDate: Long,
    @SerialName("game_id")
    val gameId: String,
    @SerialName("game_name")
    val gameName: String,
    @SerialName("animation_duration")
    val animationDuration: Int,
    @SerialName("bet_id")
    val betId: String,
    @SerialName("bonus_multiplier")
    val bonusMultiplier: Double,
    @SerialName("event_result")
    val eventResult: String,
    @SerialName("total_payout")
    val totalPayout: Double?,
    @SerialName("receipt_rejects_left")
    val receiptRejectsLeft: String,
    val ord: Int,
)
