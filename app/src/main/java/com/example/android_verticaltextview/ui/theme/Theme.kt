package com.example.android_verticaltextview.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF1C1B19)
private val Paper = Color(0xFFF3F0E8)
private val PaperRaised = Color(0xFFFFFCF7)
private val Moss = Color(0xFF1B7A32)
private val Cinnabar = Color(0xFFC62828)

private val LightColors = lightColorScheme(
    primary = Moss,
    onPrimary = Color.White,
    secondary = Cinnabar,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = PaperRaised,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE7E1D6),
    onSurfaceVariant = Color(0xFF4E4942),
    outline = Color(0xFFC9C1B4),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD6A2),
    onPrimary = Color(0xFF003915),
    secondary = Color(0xFFFFB4AB),
    onSecondary = Color(0xFF690005),
    background = Color(0xFF141412),
    onBackground = Color(0xFFE8E4DC),
    surface = Color(0xFF1E1E1B),
    onSurface = Color(0xFFE8E4DC),
    surfaceVariant = Color(0xFF33312C),
    onSurfaceVariant = Color(0xFFD0C9BC),
    outline = Color(0xFF7A746A),
)

private val AppTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
)

@Composable
fun VerticalTextTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content,
    )
}
