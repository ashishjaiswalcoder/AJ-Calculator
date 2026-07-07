package com.example

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class GlassButtonStyle {
    NUMBER,
    OPERATOR,
    EQUAL,
    CLEAR,
    SECONDARY
}

@Composable
fun GlassButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: GlassButtonStyle = GlassButtonStyle.NUMBER
) {
    val isDark = isSystemInDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Interactive scale animation on click: subtle scale down to 92%
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = tween(durationMillis = 80),
        label = "ButtonScale"
    )

    val shape = CircleShape

    // Solid flat premium coloring matching the video perfectly
    val backgroundColor = when (style) {
        GlassButtonStyle.NUMBER -> {
            if (isDark) {
                if (isPressed) Color(0xFF3D3D48) else Color(0xFF2C2C35)
            } else {
                if (isPressed) Color(0xFFD4D4DC) else Color(0xFFEAEAF2)
            }
        }
        GlassButtonStyle.OPERATOR, GlassButtonStyle.EQUAL -> {
            if (isPressed) Color(0xFF1F3FA0) else Color(0xFF2F58CD)
        }
        GlassButtonStyle.CLEAR, GlassButtonStyle.SECONDARY -> {
            if (isDark) {
                if (isPressed) Color(0xFF606272) else Color(0xFF4E505E)
            } else {
                if (isPressed) Color(0xFFC4C4CC) else Color(0xFFD4D4DC)
            }
        }
    }

    val textAnimatedColor by animateColorAsState(
        targetValue = when (style) {
            GlassButtonStyle.NUMBER -> if (isDark) Color.white else Color(0xFF17171C)
            GlassButtonStyle.OPERATOR, GlassButtonStyle.EQUAL -> Color.white
            GlassButtonStyle.CLEAR, GlassButtonStyle.SECONDARY -> if (isDark) Color.white else Color(0xFF17171C)
        },
        animationSpec = tween(durationMillis = 100),
        label = "ButtonTextColor"
    )

    // Circular button container
    Box(
        modifier = modifier
            .testTag("btn_$label")
            .scale(animatedScale)
            .aspectRatio(1f)
            .sizeIn(minWidth = 56.dp, minHeight = 56.dp)
            .clip(shape)
            .background(backgroundColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null, // Visual press feedback is handled gracefully by backgroundColor change
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textAnimatedColor,
            fontSize = if (label.length > 2) 16.sp else 24.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(4.dp)
        )
    }
}
