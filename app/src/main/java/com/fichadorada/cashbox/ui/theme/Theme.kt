package com.fichadorada.cashbox.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CashboxColorScheme = lightColorScheme(
    primary = Color(0xFF25558F),        // насыщенный синий (основной)
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0E0F19), // глубокий тёмный для хедера/контейнера
    onPrimaryContainer = Color.White,

    // Второстепенный акцент (оранжевый)
    secondary = Color(0xFFED6A3C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFAB91), // более мягкий оттенок
    onSecondaryContainer = Color.Black,

    tertiary = Color(0xFF2E7D32),          // глубокий зелёный (успешные действия, paid)
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC8E6C9), // мягкий мятно-зелёный фон для бейджей
    onTertiaryContainer = Color(0xFF1B5E20),

    // Поверхности
    background = Color(0xFFF3F3F3),
    onBackground = Color(0xFF1C1C1C),

    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0E0F19),

    outlineVariant = Color(0xFFE0E0E0),

    surfaceVariant = Color(0xFFF3F3F3), // серый для бордеров/подложек
    onSurfaceVariant = Color(0xFF424242),

    // Ошибки
    error = Color(0xFFD32F2F),
    onError = Color.White,
)

private val CashboxShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun CashboxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CashboxColorScheme,
        typography = Typography,
        shapes = CashboxShapes,
        content = content
    )
}