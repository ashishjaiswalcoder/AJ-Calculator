package com.example

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// --- Color Palette Tokens ---
object GlassTheme {
    // Background gradient colors
    val bgDarkSlate = Color(0xFF0F172A)
    val bgMediumSlate = Color(0xFF1E293B)
    val bgAccentBlue = Color(0xFF3B82F6)

    // Glass styles
    val glassSurfaceDark = Color(0x1AFFFFFF)  // rgba(255, 255, 255, 0.10)
    val glassBorderDark = Color(0x33FFFFFF)   // rgba(255, 255, 255, 0.20)
    
    val glassSurfaceLight = Color(0x14000000) // rgba(0, 0, 0, 0.08)
    val glassBorderLight = Color(0x1F000000)  // rgba(0, 0, 0, 0.12)

    // Common Accent Colors
    val accentBlue = Color(0xFF93C5FD)        // text-blue-300
    val accentPurple = Color(0xFF8B5CF6)
    val accentRed = Color(0x33EF4444)         // bg-red-500/20
    val accentRedText = Color(0xFFF87171)     // text-red-400
    val textPrimaryDark = Color(0xFFFFFFFF)
    val textPrimaryLight = Color(0xFF0F172A)
    val textSecondaryDark = Color(0x66FFFFFF) // text-white/40
    val textSecondaryLight = Color(0x660F172A)

    // Gradients for operators
    val operatorGradStart = Color(0x4D3B82F6) // bg-blue-500/30
    val operatorGradEnd = Color(0x4D3B82F6)

    // Gradients for equals button
    val equalGradStart = Color(0xFF3B82F6)    // from-blue-500
    val equalGradEnd = Color(0xFF4338CA)      // to-indigo-700
}

private val DarkColorScheme = darkColorScheme(
    primary = GlassTheme.accentBlue,
    secondary = GlassTheme.accentPurple,
    background = GlassTheme.bgDarkSlate,
    surface = GlassTheme.glassSurfaceDark,
    onPrimary = Color.white,
    onSecondary = Color.white,
    onBackground = GlassTheme.textPrimaryDark,
    onSurface = GlassTheme.textPrimaryDark
)

private val LightColorScheme = lightColorScheme(
    primary = GlassTheme.operatorGradStart,
    secondary = GlassTheme.equalGradStart,
    background = Color(0xFFF1F5F9),
    surface = GlassTheme.glassSurfaceLight,
    onPrimary = Color.white,
    onSecondary = Color.white,
    onBackground = GlassTheme.textPrimaryLight,
    onSurface = GlassTheme.textPrimaryLight
)

@Composable
fun GlassCalculatorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val typography = androidx.compose.material3.Typography(
        displayLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Light,
            fontSize = 56.sp,
            lineHeight = 64.sp,
            letterSpacing = (-0.25).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.15.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.5.sp
        )
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}

val Color.Companion.white: Color get() = Color(0xFFFFFFFF)
