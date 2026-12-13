package com.muazdev26.androidaiseries.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = QuizGold,
    onPrimary = QuizNavy,
    secondary = QuizCorrect,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = QuizWrong,
    background = QuizNavy,
    onBackground = androidx.compose.ui.graphics.Color.White,
    surface = QuizCardNavy,
    onSurface = androidx.compose.ui.graphics.Color.White,
    surfaceVariant = QuizCardNavy,
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFBDCADE)
)

private val LightColorScheme = lightColorScheme(
    primary = QuizLightGold,
    onPrimary = QuizLightText,
    secondary = QuizLightCorrect,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    tertiary = QuizLightWrong,
    background = QuizLightBackground,
    onBackground = QuizLightText,
    surface = QuizLightSurface,
    onSurface = QuizLightText,
    surfaceVariant = androidx.compose.ui.graphics.Color(0xFFE6EBF2),
    onSurfaceVariant = androidx.compose.ui.graphics.Color(0xFF4A5C73)
)

@Composable
fun AndroidAISeriesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}