package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SignInResponse(
    val currency: String,
    val username: String,
    @SerialName("bill_groups")
    val billGroups: List<String> = emptyList(),
    val timezone: String,
)