package com.example.myapplication.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = Purple80, secondary = PurpleGrey80, tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40, secondary = PurpleGrey40, tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

private val CustomDarkColorScheme = darkColorScheme(
    primary = CyanPrimary,
    onPrimary = CyanOnPrimary,
    primaryContainer = CyanPrimaryContainer,
    onPrimaryContainer = CyanOnPrimaryContainer,

    background = DarkBackground,       // Основной фон (#1E1E1E)
    onBackground = MutedWhiteText,

    surface = DarkSurface,             // Цвет карточек аниме (#2D2D2D)
    onSurface = MutedWhiteText,

    // 🚀 НОВОЕ: Настраиваем контейнеры для боковых меню и шторки фильтров
    surfaceVariant = DarkSurfaceVariant, // Используется для панелей (#383838)
    onSurfaceVariant = MutedGrayText,

    // Дополнительные роли Material 3 для глубокого серого цвета панелей
    surfaceContainer = DarkSurface,
    surfaceContainerLow = DarkBackground,

    outline = DarkOutline,             // Границы полей ввода (#444444)
    outlineVariant = DarkOutline
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CustomDarkColorScheme, typography = Typography, content = content
    )
}