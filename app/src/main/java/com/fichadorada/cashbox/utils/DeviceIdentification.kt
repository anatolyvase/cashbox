package com.fichadorada.cashbox.utils

import android.content.Context
import android.provider.Settings
import kotlin.collections.joinToString
import kotlin.collections.take
import kotlin.text.chunked
import kotlin.text.uppercase

object DeviceIdentification {
    fun getMacLikeId(context: Context): String {
        val id = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        return id.chunked(2).take(6).joinToString(":").uppercase()
    }
}