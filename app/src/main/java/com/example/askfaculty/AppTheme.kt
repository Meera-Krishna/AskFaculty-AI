package com.example.askfaculty

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PrimaryPurple = Color(0xFF6A4CFF)
val LightPurple = Color(0xFF8B79FF)
val AppBackground = Color(0xFFF1EEFE)
val PrimaryText = Color(0xFF1F1B3A)
val SecondaryText = Color(0xFF6B7280)
val AccentPurple = Color(0xFFD8B4FE)

private val AskFacultyColorScheme = lightColorScheme(
    primary = PrimaryPurple,
    secondary = LightPurple,
    background = AppBackground,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = PrimaryText,
    onSurface = PrimaryText,
)

@Composable
fun AskFacultyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AskFacultyColorScheme,
        content = content
    )
}
