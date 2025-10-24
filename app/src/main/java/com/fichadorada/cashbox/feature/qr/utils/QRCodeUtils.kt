package com.fichadorada.cashbox.feature.qr.utils

import com.fichadorada.cashbox.config.Configuration

object QRCodeUtils {
    data class Data(
        val id: String,
        val link: String
    )

    fun generateData(id: String): Data {
        val link = generateQrLink(id)
        return Data(id, link)
    }

    private fun generateQrLink(id: String): String {
        val base = Configuration.QR_URL
        return "$base/?id=$id"
    }
}