package com.fichadorada.cashbox.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fichadorada.cashbox.R

val LugfaFontFamily = FontFamily(
    Font(R.font.lufga_thin, weight = FontWeight.Thin),
    Font(R.font.lufga_extra_light, weight = FontWeight.ExtraLight),
    Font(R.font.lufga_light, weight = FontWeight.Light),
    Font(R.font.lufga_regular, weight = FontWeight.Normal),
    Font(R.font.lufga_medium, weight = FontWeight.Medium),
    Font(R.font.lufga_bold, weight = FontWeight.Bold),
    Font(R.font.lufga_semi_bold, weight = FontWeight.SemiBold),
    Font(R.font.lufga_extra_bold, weight = FontWeight.ExtraBold),
    Font(R.font.lufga_black, weight = FontWeight.Black)
)

val Typography = Typography(
    labelSmall = Typography().labelSmall.copy(fontFamily = LugfaFontFamily),
    labelMedium = Typography().labelMedium.copy(fontFamily = LugfaFontFamily),
    labelLarge = Typography().labelLarge.copy(fontFamily = LugfaFontFamily),

    bodySmall = Typography().bodySmall.copy(fontFamily = LugfaFontFamily),
    bodyMedium = Typography().bodyMedium.copy(fontFamily = LugfaFontFamily),
    bodyLarge = Typography().bodyLarge.copy(fontFamily = LugfaFontFamily),

    titleSmall = Typography().titleSmall.copy(fontFamily = LugfaFontFamily),
    titleMedium = Typography().titleMedium.copy(fontFamily = LugfaFontFamily),
    titleLarge = Typography().titleLarge.copy(fontFamily = LugfaFontFamily),

    headlineSmall = Typography().headlineSmall.copy(fontFamily = LugfaFontFamily),
    headlineMedium = Typography().headlineMedium.copy(fontFamily = LugfaFontFamily),
    headlineLarge = Typography().headlineLarge.copy(fontFamily = LugfaFontFamily),

    displaySmall = Typography().displaySmall.copy(fontFamily = LugfaFontFamily),
    displayMedium = Typography().displayMedium.copy(fontFamily = LugfaFontFamily),
    displayLarge = Typography().displayLarge.copy(fontFamily = LugfaFontFamily),
)