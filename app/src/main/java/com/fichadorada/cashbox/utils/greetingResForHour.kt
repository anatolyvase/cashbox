package com.fichadorada.cashbox.utils

import androidx.annotation.StringRes
import com.fichadorada.cashbox.R

@StringRes
fun greetingResForHour(hour: Int): Int = when (hour) {
    in 5..10 -> R.string.greeting_morning   // 05:00–10:59
    in 11..16 -> R.string.greeting_afternoon // 11:00–16:59
    in 17..22 -> R.string.greeting_evening   // 17:00–22:59
    else -> R.string.greeting_night          // 23:00–04:59
}

fun currentHour(): Int =
    java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)