package org.alphacode.hopeflow.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object HopeColors {
    val Primary = Color(0xFF1E88E5)       // Brand Vibrant Blue
    val PrimaryHover = Color(0xFF1976D2)
    val PrimaryLight = Color(0xFFEEF7FF)  // Soft tint
    val PrimaryContainer = Color(0xFFE3F2FD)

    val Background = Color(0xFFF8FAFC)    // Slate light background
    val Surface = Color(0xFFFFFFFF)       // Crisp white cards
    val Border = Color(0xFFE2E8F0)        // Subtle card border
    val BorderLight = Color(0xFFF1F5F9)

    val TextPrimary = Color(0xFF0F172A)   // Dark slate heading
    val TextSecondary = Color(0xFF475569) // Body text
    val TextMuted = Color(0xFF94A3B8)     // Subtitles / placeholders

    val Success = Color(0xFF10B981)       // Green
    val SuccessLight = Color(0xFFECFDF5)
    val Warning = Color(0xFFF59E0B)       // Amber
    val WarningLight = Color(0xFFFFFBEB)
    val Danger = Color(0xFFEF4444)        // Red
    val DangerLight = Color(0xFFFEF2F2)
    val Info = Color(0xFF3B82F6)
    val InfoLight = Color(0xFFEFF6FF)
}

@Composable
fun HopeFlowTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = HopeColors.Primary,
        onPrimary = Color.White,
        primaryContainer = HopeColors.PrimaryContainer,
        onPrimaryContainer = HopeColors.TextPrimary,
        background = HopeColors.Background,
        surface = HopeColors.Surface,
        onBackground = HopeColors.TextPrimary,
        onSurface = HopeColors.TextPrimary,
        outline = HopeColors.Border
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
