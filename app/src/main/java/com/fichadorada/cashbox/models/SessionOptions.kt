package com.fichadorada.cashbox.models

import kotlinx.serialization.Serializable

@Serializable
data class SessionOptions(
    val billOptions: List<String> = emptyList(),
    val timezone: String = "UTC-5"
)