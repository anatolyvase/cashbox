package com.fichadorada.cashbox.utils

import androidx.compose.ui.graphics.Color


object RouletteColor {
    val Black = Color(0xFF333333)
    val Red = Color(0xFFE53935)
}

fun getRouletteNumColor(id: String): Color {
    return when (id) {
        "1" -> RouletteColor.Red
        "2" -> RouletteColor.Black
        "3" -> RouletteColor.Red
        "4" -> RouletteColor.Black
        "5" -> RouletteColor.Red
        "6" -> RouletteColor.Black
        "7" -> RouletteColor.Red
        "8" -> RouletteColor.Black
        "9" -> RouletteColor.Red
        "10" -> RouletteColor.Black
        "11" -> RouletteColor.Black
        "12" -> RouletteColor.Red
        "13" -> RouletteColor.Black
        "14" -> RouletteColor.Red
        "15" -> RouletteColor.Black
        "16" -> RouletteColor.Red
        "17" -> RouletteColor.Black
        "18" -> RouletteColor.Red
        "19" -> RouletteColor.Red
        "20" -> RouletteColor.Black
        "21" -> RouletteColor.Red
        "22" -> RouletteColor.Black
        "23" -> RouletteColor.Red
        "24" -> RouletteColor.Black
        "25" -> RouletteColor.Red
        "26" -> RouletteColor.Black
        "27" -> RouletteColor.Red
        "28" -> RouletteColor.Black
        "29" -> RouletteColor.Black
        "30" -> RouletteColor.Red
        "31" -> RouletteColor.Black
        "32" -> RouletteColor.Red
        "33" -> RouletteColor.Black
        "34" -> RouletteColor.Red
        "35" -> RouletteColor.Black
        "36" -> RouletteColor.Red
        else -> Color(0xFF008000)
    }
}