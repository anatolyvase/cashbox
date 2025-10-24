package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LastEvent(
    val tir: String,
    val result: String,
    val status: String,

    @SerialName("event_date")
    val eventDate: String,

    @SerialName("event_date_ts")
    val eventTs: String
)

