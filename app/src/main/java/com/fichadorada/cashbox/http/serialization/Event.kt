package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Event(
    val id: String,
    @SerialName("event_date")
    val date: String,
    val game: Int,
    val status: String,
    @SerialName("event_result")
    val result: String?,
    @SerialName("public_id")
    val publicId: String,
    @SerialName("event_title")
    val title: String,
    @SerialName("time_to")
    val timeTo: Long,
    @SerialName("is_active_bets")
    val isActiveBets: String
)
