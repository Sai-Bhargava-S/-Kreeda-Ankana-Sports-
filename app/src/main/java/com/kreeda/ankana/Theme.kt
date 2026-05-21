package com.kreeda.ankana

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B4F28),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB4F3BF),
    secondary = Color(0xFF2E7D32),
    onSecondary = Color.White,
    background = Color(0xFFEDF7ED),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B3B24),
    error = Color(0xFFB00020),
    onError = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF87D88D),
    onPrimary = Color(0xFF092107),
    primaryContainer = Color(0xFF0E3816),
    secondary = Color(0xFF8BD48B),
    onSecondary = Color(0xFF0F290E),
    background = Color(0xFF0D1F0E),
    surface = Color(0xFF152B18),
    onSurface = Color(0xFFE0F3D7),
    error = Color(0xFFCF6679),
    onError = Color(0xFF370B0B)
)

private val AppTypography = Typography(
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun KreedaAnkanaTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
