package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.Serializable

@Serializable
data class SignInResponse(
    val currency: String,
    val username: String
)