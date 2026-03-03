package com.fichadorada.cashbox.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CashboxColorScheme = lightColorScheme(
    primary = Color(0xFF1447E6),
    onPrimary = Color(0xFFFAFAFA),
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF001257),

    secondary = Color(0xFFF4F4F5),          // zinc-100 ok
    onSecondary = Color(0xFF18181B),        // zinc-900
    secondaryContainer = Color(0xFFE4E4E7), // zinc-200 ok
    onSecondaryContainer = Color(0xFF18181B),

    tertiary = Color(0xFF16A34A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFDCFCE7),
    onTertiaryContainer = Color(0xFF05210F),

    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF09090B),

    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF09090B),

    surfaceVariant = Color(0xFFEDEFF3),     // чуть темнее/холоднее чем zinc-100
    onSurfaceVariant = Color(0xFF3F3F46),   // zinc-700

    surfaceTint = Color(0xFF1447E6),

    inverseSurface = Color(0xFF18181B),
    inverseOnSurface = Color(0xFFFAFAFA),
    inversePrimary = Color(0xFF1447E6),

    // === BORDERS ===
    outline = Color(0xFFD4D4D8),            // zinc-300
    outlineVariant = Color(0xFFE4E4E7),     // zinc-200

    scrim = Color(0x66000000),

    // === DESTRUCTIVE ===
    error = Color(0xFFEF4444),
    onError = Color(0xFFFAFAFA),
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF410000),
)

private val CashboxDarkColorScheme = darkColorScheme(

    // === BRAND / PRIMARY ===
    primary = Color(0xFF1447e6),
    onPrimary = Color(0xFFFAFAFA),
    primaryContainer = Color(0xFF111C45),
    onPrimaryContainer = Color(0xFFDDE4FF),

    // === ACCENT ===
    secondary = Color(0xFF27272A),
    onSecondary = Color(0xFFFAFAFA),
    secondaryContainer = Color(0xFF1F1F22),
    onSecondaryContainer = Color(0xFFFAFAFA),

    tertiary = Color(0xFF4ADE80),            // green-400
    onTertiary = Color(0xFF05210F),
    tertiaryContainer = Color(0xFF123218),
    onTertiaryContainer = Color(0xFFC8FACC),

    // === BACKGROUNDS ===
    background = Color(0xFF09090B),
    onBackground = Color(0xFFFAFAFA),

    surface = Color(0xFF18181B),
    onSurface = Color(0xFFFAFAFA),

    surfaceVariant = Color(0xFF27272A),      // secondary/muted/accent
    onSurfaceVariant = Color(0xFFA1A1AA),    // muted-foreground

    inverseSurface = Color(0xFFFAFAFA),
    inverseOnSurface = Color(0xFF18181B),
    inversePrimary = Color(0xFF27272A),

    // === BORDERS ===
    outline = Color(0xFFFFFFFF).copy(alpha = 0.10f),        // border 10%
    outlineVariant = Color(0xFFFFFFFF).copy(alpha = 0.08f), // чуть мягче
    surfaceTint = Color(0xFF71717A),

    // === SYSTEM ===
    error = Color(0xFFEF4444),
    onError = Color(0xFF0B0D12),
    errorContainer = Color(0xFF3A0B0B),
    onErrorContainer = Color(0xFFFFDAD6),

    scrim = Color(0x99000000),
)

private val CashboxShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),   // badges / chips / small inputs
    small = RoundedCornerShape(8.dp),        // inputs / buttons
    medium = RoundedCornerShape(10.dp),      // cards small
    large = RoundedCornerShape(14.dp),       // cards
    extraLarge = RoundedCornerShape(18.dp)   // dialogs / sheets
)

@Composable
fun CashboxTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) CashboxDarkColorScheme else CashboxColorScheme,
        typography = Typography,
        shapes = CashboxShapes,
        content = content
    )
}
