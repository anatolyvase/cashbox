package com.fichadorada.cashbox.http.serialization

import kotlinx.serialization.Serializable

@Serializable
data class UpdateResponse(
    val updateAvailable: Boolean,
    val versionName: String? = null,
    val versionCode: Int? = null,
    val channel: String? = null,
    val notes: String? = null,
    val artifact: Artifact? = null
) {
    @Serializable()
    data class Artifact(
        val id: Int,
        val type: String,
        val size: Long,
        val hashAlgo: String,
        val hashHex: String,
        val downloadUrl: String
    )

}