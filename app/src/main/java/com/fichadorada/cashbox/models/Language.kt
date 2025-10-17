package com.fichadorada.cashbox.models

import androidx.annotation.DrawableRes
import com.fichadorada.cashbox.R

enum class Language(val code: String, @param: DrawableRes val icon: Int) {
    EN("EN", R.drawable.en),
    ES("ES", R.drawable.es),
    FR("FR", R.drawable.fr),
    PT("PT", R.drawable.pt),
    RU("RU", R.drawable.ru)
}