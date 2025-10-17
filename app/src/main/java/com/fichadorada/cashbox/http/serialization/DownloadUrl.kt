package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.Serializable

@Serializable()
data class DownloadUrl(val url: String, val expiresIn: Int)