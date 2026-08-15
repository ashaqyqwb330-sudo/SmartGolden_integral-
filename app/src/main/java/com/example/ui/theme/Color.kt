package com.example.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val GoldenNavyDark = Color(0xFF0B132B)
val GoldenNavyPrimary = Color(0xFF1C2541)
val GoldenNavySurface = Color(0xFF1E293B)
val GoldenNavySurfaceVariant = Color(0xFF334155)

val GoldenGold = Color(0xFFD4AF37)
val GoldenGoldLight = Color(0xFFFDE68A)
val GoldenAccentOrange = Color(0xFFF59E0B)
val GoldenBlueInfo = Color(0xFF3B82F6)
val GoldenGreenSuccess = Color(0xFF10B981)
val GoldenPurple = Color(0xFF8B5CF6)

val LightColorScheme = lightColorScheme(
    primary = GoldenNavyPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE2E8F0),
    secondary = GoldenGold,
    onSecondary = Color.Black,
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B)
)

val DarkColorScheme = darkColorScheme(
    primary = GoldenGold,
    onPrimary = GoldenNavyDark,
    primaryContainer = GoldenNavyPrimary,
    secondary = GoldenAccentOrange,
    onSecondary = Color.Black,
    surface = GoldenNavyDark,
    onSurface = Color(0xFFF8FAFC),
    background = Color(0xFF070B19),
    onBackground = Color(0xFFF8FAFC),
    surfaceVariant = GoldenNavySurface,
    onSurfaceVariant = Color(0xFFCBD5E1)
)
