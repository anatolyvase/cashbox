package com.fichadorada.cashbox.utils

import android.annotation.SuppressLint

@SuppressLint("DefaultLocale")
fun formatSpeed(bps: Long): String {
    val kb = 1024.0
    val mb = kb * 1024
    val gb = mb * 1024
    return when {
        bps >= gb -> String.format("%.2f GB/s", bps / gb)
        bps >= mb -> String.format("%.2f MB/s", bps / mb)
        bps >= kb -> String.format("%.2f KB/s", bps / kb)
        else -> "$bps B/s"
    }
}

@SuppressLint("DefaultLocale")
fun formatBytes(bytes: Long): String {
    val kb = 1024.0
    val mb = kb * 1024
    val gb = mb * 1024

    return when {
        bytes >= gb -> String.format("%.2f GB", bytes / gb)
        bytes >= mb -> String.format("%.2f MB", bytes / mb)
        bytes >= kb -> String.format("%.2f KB", bytes / kb)
        else -> "$bytes B"
    }
}