package com.example

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 30.dp,
    borderWidth: Dp = 1.dp,
    padding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    
    // Transparent glass surface colors matching the exact color palette
    val surfaceColor = if (isDark) {
        GlassTheme.glassSurfaceDark // Color(0x1EFFFFFF) - rgba(255,255,255,0.12)
    } else {
        GlassTheme.glassSurfaceLight // Color(0x1B000000) - rgba(0,0,0,0.11)
    }

    // Border gradients mimicking light refraction on glass bevels
    val borderBrush = if (isDark) {
        Brush.linearGradient(
            colors = listOf(
                Color(0x4DFFFFFF), // rgba(255,255,255,0.30)
                Color(0x13FFFFFF), // rgba(255,255,255,0.07)
                Color(0x08FFFFFF), // rgba(255,255,255,0.03)
                Color(0x2EFFFFFF)  // rgba(255,255,255,0.18)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0x4D000000), // rgba(0,0,0,0.30)
                Color(0x13000000), // rgba(0,0,0,0.07)
                Color(0x0D000000), // rgba(0,0,0,0.05)
                Color(0x26000000)  // rgba(0,0,0,0.15)
            )
        )
    }

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            // Layered soft haptic shadow
            .shadow(
                elevation = 8.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.2f),
                spotColor = Color.Black.copy(alpha = 0.4f)
            )
            // Frosted container body
            .clip(shape)
            .background(surfaceColor)
            // Refractive bezel border
            .border(borderWidth, borderBrush, shape)
            .padding(padding),
        content = content
    )
}
