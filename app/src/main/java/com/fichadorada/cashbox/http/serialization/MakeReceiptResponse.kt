package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.Serializable

@Serializable
data class MakeReceiptResponse(
    val result: Int,
    val message: String,
    val receipt: String,
    val html: String,
)
