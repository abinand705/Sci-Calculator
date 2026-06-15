package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun GlassmorphicBackground(
    isDark: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_glow")
    
    // Orb 1 coordinates (moving across the screen diagonally back and forth)
    val floatX1 by infiniteTransition.animateFloat(
        initialValue = -100f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "c1_x"
    )
    val floatY1 by infiniteTransition.animateFloat(
        initialValue = 200f,
        targetValue = 2200f,
        animationSpec = infiniteRepeatable(
            animation = tween(22000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "c1_y"
    )

    // Orb 2 coordinates
    val floatX2 by infiniteTransition.animateFloat(
        initialValue = 1100f,
        targetValue = -200f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "c2_x"
    )
    val floatY2 by infiniteTransition.animateFloat(
        initialValue = 1800f,
        targetValue = -100f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "c2_y"
    )

    // Orb 3 breath size
    val floatScale3 by infiniteTransition.animateFloat(
        initialValue = 250f,
        targetValue = 480f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "c3_scale"
    )

    val baseBgColor = if (isDark) Color(0xFF08090C) else Color(0xFFFAF8F5)
    
    // Luxury Neo-Gold & Amber Accent Colors
    val amberGold = Color(0xFFDCA158)
    val copperRose = Color(0xFFC57C50)
    val warmChampagne = Color(0xFFE2D6CB)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(baseBgColor)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .blur(90.dp)
        ) {
            // Draw Amber-Gold luxury glowing orb
            drawCircle(
                color = if (isDark) amberGold.copy(alpha = 0.16f) else amberGold.copy(alpha = 0.08f),
                radius = 450f,
                center = Offset(floatX1, floatY1)
            )

            // Draw Copper-Rose secondary deep orb
            drawCircle(
                color = if (isDark) copperRose.copy(alpha = 0.12f) else copperRose.copy(alpha = 0.06f),
                radius = 550f,
                center = Offset(floatX2, floatY2)
            )

            // Draw Warm Champagne center breathing core orb
            drawCircle(
                color = if (isDark) warmChampagne.copy(alpha = 0.12f) else warmChampagne.copy(alpha = 0.05f),
                radius = floatScale3,
                center = Offset(size.width * 0.5f, size.height * 0.45f)
            )
        }
        
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

fun Modifier.glassPanel(
    cornerRadius: Dp = 20.dp,
    isDark: Boolean = true,
    borderColorAlphaMultiplier: Float = 1.0f,
    glassAlphaMultiplier: Float = 1.0f
): Modifier = this
    .clip(RoundedCornerShape(cornerRadius))
    .background(
        Brush.verticalGradient(
            listOf(
                if (isDark) Color(0xFF14151B).copy(alpha = 0.75f * glassAlphaMultiplier) else Color(0xFFFFFDFB).copy(alpha = 0.85f * glassAlphaMultiplier),
                if (isDark) Color(0xFF0C0D11).copy(alpha = 0.90f * glassAlphaMultiplier) else Color(0xFFF7F5EF).copy(alpha = 0.70f * glassAlphaMultiplier)
            )
        )
    )
    .border(
        width = 1.2.dp,
        brush = Brush.linearGradient(
            listOf(
                if (isDark) Color(0xFFE5B57A).copy(alpha = 0.22f * borderColorAlphaMultiplier) else Color(0xFF9E8D77).copy(alpha = 0.35f * borderColorAlphaMultiplier),
                if (isDark) Color(0xFFFFFFFF).copy(alpha = 0.03f) else Color(0xFF000000).copy(alpha = 0.04f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        ),
        shape = RoundedCornerShape(cornerRadius)
    )

fun Modifier.bounceClick(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1.0f,
        animationSpec = spring(
            dampingRatio = 0.70f,
            stiffness = 380f
        ),
        label = "bounceScale"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.foundation.LocalIndication.current,
            enabled = enabled,
            onClick = onClick
        )
}
