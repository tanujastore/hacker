package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulation.HackerTheme
import kotlin.math.roundToInt

@Composable
fun CyberWindow(
    title: String,
    theme: HackerTheme,
    modifier: Modifier = Modifier,
    isDraggable: Boolean = true,
    initialX: Float = 0f,
    initialY: Float = 0f,
    onClose: () -> Unit = {},
    content: @Composable BoxScope.() -> Unit
) {
    var offset by remember { mutableStateOf(Offset(initialX, initialY)) }
    var isExpanded by remember { mutableStateOf(true) }
    
    val currentPrimary = Color(theme.primaryColor)
    val currentAccent = Color(theme.accentColor)
    val currentSurfaceColor = Color(theme.surfaceColor)
    
    val windowModifier = if (isDraggable) {
        modifier
            .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
    } else {
        modifier
    }

    Box(
        modifier = windowModifier
            .border(
                width = 1.dp,
                color = currentPrimary.copy(alpha = 0.8f),
                shape = RoundedCornerShape(2.dp)
            )
            .background(
                color = currentSurfaceColor,
                shape = RoundedCornerShape(2.dp)
            )
    ) {
        // Neon top header frame
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(currentPrimary.copy(alpha = 0.15f))
                    .border(width = 0.5.dp, color = currentPrimary.copy(alpha = 0.4f))
                    .then(
                        if (isDraggable) {
                            Modifier.pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    offset = Offset(
                                        x = (offset.x + dragAmount.x).coerceIn(-100f, 1500f),
                                        y = (offset.y + dragAmount.y).coerceIn(0f, 2000f)
                                    )
                                }
                            }
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Glow marker and Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(currentAccent, RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title.uppercase(),
                        color = currentPrimary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Window Actions (Min, Max/Expand, Close)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Minimize",
                        tint = currentPrimary.copy(alpha = 0.7f),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { isExpanded = !isExpanded }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowUp,
                        contentDescription = "Expand",
                        tint = currentPrimary.copy(alpha = 0.7f),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { isExpanded = true }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color(theme.accentColor),
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { onClose() }
                    )
                }
            }

            // Window Content wrapper
            if (isExpanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                ) {
                    content()
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .background(currentPrimary.copy(alpha = 0.05f))
                ) {
                    Text(
                        text = "WINDOW RETRACTED // BUFFERS PREPARED",
                        color = currentPrimary.copy(alpha = 0.5f),
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}
