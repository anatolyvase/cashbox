package com.fichadorada.cashbox.models

import androidx.annotation.DrawableRes
import com.fichadorada.cashbox.R

enum class Language(val code: String, @param:DrawableRes val icon: Int, val label: String = code) {
    EN("EN", R.drawable.en, "English"),
    ES("ES", R.drawable.es, "Español"),
    FR("FR", R.drawable.fr, "Français"),
    PT("PT", R.drawable.br, "Português"),
    RU("RU", R.drawable.ru, "Русский"),
}