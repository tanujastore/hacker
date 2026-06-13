package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.simulation.HackerTheme

@Composable
fun CrtOverlay(
    theme: HackerTheme,
    modifier: Modifier = Modifier,
    enableScanlines: Boolean = true,
    enableFlicker: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "FlickerAnimation")
    
    // Subtle screen flickering factor
    val screenAlpha by if (enableFlicker) {
        infiniteTransition.animateFloat(
            initialValue = 0.98f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(RandomFrameRate.getRandomRate(), easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
    } else {
        rememberUpdatedState(1.0f)
    }

    // Dynamic horizontal bar scanning downwards
    val scanlineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scanline"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        if (width < 10f || height < 10f) return@Canvas

        val themePrimary = Color(theme.primaryColor)

        // 1. CRT Scanlines
        if (enableScanlines) {
            val scanlineGap = 8f  // 4 pixels gaps
            var currentY = 0f
            while (currentY < height) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.09f),
                    start = Offset(0f, currentY),
                    end = Offset(width, currentY),
                    strokeWidth = 2.5f
                )
                currentY += scanlineGap
            }
        }

        // 2. Continuous voltage scan sweeping line (green phosphor discharge)
        val relativeScanlineY = (scanlineY / 1000f) * height
        drawLine(
            color = themePrimary.copy(alpha = 0.05f),
            start = Offset(0f, relativeScanlineY),
            end = Offset(width, relativeScanlineY),
            strokeWidth = 24f
        )

        // 3. Phosphor Vignette / Outer Shadows (Curved glass tube reflection)
        val glassShade = Brush.radialGradient(
            colors = listOf(
                Color.Transparent,
                Color.Black.copy(alpha = (0.22f * (2f - screenAlpha)).coerceAtMost(0.4f)),
                Color.Black.copy(alpha = 0.65f)
            ),
            center = Offset(width / 2f, height / 2f),
            radius = (width * 0.72f).coerceAtLeast(300f)
        )
        drawRect(brush = glassShade)

        // 4. Tint Overlay
        drawRect(
            color = themePrimary.copy(alpha = 0.015f * screenAlpha)
        )
    }
}

object RandomFrameRate {
    fun getRandomRate(): Int {
        return (60..140).random()
    }
}
