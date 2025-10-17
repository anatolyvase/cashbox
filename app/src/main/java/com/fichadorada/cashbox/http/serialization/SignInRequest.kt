package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.Serializable

@Serializable
data class SignInRequest(val login: String, val password: String, val lang: String = "es")