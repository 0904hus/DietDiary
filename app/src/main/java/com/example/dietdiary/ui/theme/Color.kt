package com.example.dietdiary.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// 깔끔한 금융앱 느낌: 옅은 회색 바탕 + 흰 카드 + 파란색 하나로 강조. 바탕은 색을 섞지 않은 회색이라 눈이 덜 피곤하다.
// 파란 글자/버튼은 흰 바탕 대비 4.5:1 이상 (0xFF2E66CC, 원색보다 살짝 차분하게).
val LightColors = lightColorScheme(
    primary = Color(0xFF2E66CC),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6EEFB),
    onPrimaryContainer = Color(0xFF214A8F),
    secondary = Color(0xFF4E5968),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6EEFB),
    onSecondaryContainer = Color(0xFF214A8F),
    tertiary = Color(0xFF4E5968),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF2F4F6),
    onTertiaryContainer = Color(0xFF191F28),
    background = Color(0xFFF2F4F6),
    onBackground = Color(0xFF191F28),
    surface = Color(0xFFF2F4F6),
    onSurface = Color(0xFF191F28),
    surfaceVariant = Color(0xFFE5E8EB),
    onSurfaceVariant = Color(0xFF4E5968),
    outline = Color(0xFF8B95A1),
    outlineVariant = Color(0xFFD1D6DB),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF9FAFB),
    surfaceContainer = Color(0xFFF2F4F6),
    surfaceContainerHigh = Color(0xFFE5E8EB),
    surfaceContainerHighest = Color(0xFFE5E8EB),
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF7AA8EE),
    onPrimary = Color(0xFF002E6A),
    primaryContainer = Color(0xFF1C3A66),
    onPrimaryContainer = Color(0xFFD6E8FF),
    secondary = Color(0xFFB0B8C1),
    onSecondary = Color(0xFF191F28),
    secondaryContainer = Color(0xFF1C3A66),
    onSecondaryContainer = Color(0xFFD6E8FF),
    tertiary = Color(0xFFB0B8C1),
    onTertiary = Color(0xFF191F28),
    tertiaryContainer = Color(0xFF2C2C35),
    onTertiaryContainer = Color(0xFFE4E4E5),
    background = Color(0xFF101013),
    onBackground = Color(0xFFE4E4E5),
    surface = Color(0xFF101013),
    onSurface = Color(0xFFE4E4E5),
    surfaceVariant = Color(0xFF2C2C35),
    onSurfaceVariant = Color(0xFFB0B8C1),
    outline = Color(0xFF7E8590),
    outlineVariant = Color(0xFF3A3A44),
    surfaceContainerLowest = Color(0xFF1E1E24),
    surfaceContainerLow = Color(0xFF1A1A1F),
    surfaceContainer = Color(0xFF202027),
    surfaceContainerHigh = Color(0xFF2C2C35),
    surfaceContainerHighest = Color(0xFF34343E),
)
