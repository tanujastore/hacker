package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulation.ConnectionPath
import com.example.simulation.HackerTheme
import com.example.simulation.NetworkNode
import com.example.simulation.NodeStatus
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WorldMapCanvas(
    modifier: Modifier = Modifier,
    nodes: List<NetworkNode>,
    activePaths: List<ConnectionPath>,
    theme: HackerTheme
) {
    // Rotation of active radar sweeper
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    // Pulse diameter for hacked targets
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 4f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Packet transmission progress
    val packetProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "packet"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            if (width < 20f || height < 20f) return@Canvas

            val primaryColor = Color(theme.primaryColor)
            val secondaryColor = Color(theme.secondaryColor)
            val accentColor = Color(theme.accentColor)

            // 1. Draw a retro-tech background grid
            val gridSpacing = 40f
            var x = 0f
            while (x < width) {
                drawLine(
                    color = primaryColor.copy(alpha = 0.04f),
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }
            var y = 0f
            while (y < height) {
                drawLine(
                    color = primaryColor.copy(alpha = 0.04f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }

            // 2. Draw cybernetic sonar range rings in back
            val center = Offset(width / 2f, height / 2f)
            drawCircle(
                color = primaryColor.copy(alpha = 0.1f),
                radius = (height * 0.35f).coerceAtLeast(30f),
                center = center,
                style = Stroke(width = 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 10f), 0f))
            )
            drawCircle(
                color = primaryColor.copy(alpha = 0.05f),
                radius = (height * 0.2f).coerceAtLeast(15f),
                center = center,
                style = Stroke(width = 1.5f)
            )

            // 3. Draw Rotating Radar Scanning Sweeper
            val radarRadius = (width * 0.45f).coerceAtLeast(100f)
            val sweepRadians = Math.toRadians(sweepAngle.toDouble())
            val targetSweepOffset = Offset(
                x = (center.x + radarRadius * cos(sweepRadians)).toFloat(),
                y = (center.y + radarRadius * sin(sweepRadians)).toFloat()
            )
            drawLine(
                color = primaryColor.copy(alpha = 0.25f),
                start = center,
                end = targetSweepOffset,
                strokeWidth = 2f
            )
            // Add sweeping radar shade
            drawArc(
                color = primaryColor.copy(alpha = 0.04f),
                startAngle = sweepAngle - 30f,
                sweepAngle = 30f,
                useCenter = true,
                topLeft = Offset(center.x - radarRadius, center.y - radarRadius),
                size = Size(radarRadius * 2, radarRadius * 2)
            )

            // Map Nodes to Positions dictionary for path tracing
            val nodesPositions = mutableMapOf<String, Offset>()

            // 4. Draw Geo Nodes on Map
            nodes.forEach { node ->
                val nodeX = width * node.longitudeFraction
                val nodeY = height * node.latitudeFraction
                val nodePos = Offset(nodeX, nodeY)
                nodesPositions[node.id] = nodePos

                // Color based on Node Threat/Attack status
                val nodeColor = when (node.status) {
                    NodeStatus.SECURE -> primaryColor.copy(alpha = 0.8f)
                    NodeStatus.ATTACKED -> accentColor
                    NodeStatus.BYPASSED -> Color.Yellow.copy(alpha = 0.9f)
                    NodeStatus.OFFLINE -> Color.Gray.copy(alpha = 0.5f)
                }

                // If node is under attack or bypassed, draw warning pulse rings
                if (node.status == NodeStatus.ATTACKED || node.status == NodeStatus.BYPASSED) {
                    drawCircle(
                        color = nodeColor.copy(alpha = (1f - (pulseScale / 18f)).coerceIn(0.1f, 0.8f)),
                        radius = pulseScale,
                        center = nodePos,
                        style = Stroke(width = 1.5f)
                    )
                }

                // Inner secure core
                drawCircle(
                    color = nodeColor,
                    radius = 5f,
                    center = nodePos
                )
                
                // Tech bounds around mainframe
                if (node.id == "mainframe") {
                    drawRect(
                        color = accentColor.copy(alpha = 0.4f),
                        topLeft = Offset(nodeX - 10f, nodeY - 10f),
                        size = Size(20f, 20f),
                        style = Stroke(width = 1f)
                    )
                }
            }

            // 5. Draw active hacking connection vectors and moving packet particles
            activePaths.forEach { path ->
                val startPos = nodesPositions[path.fromNodeId]
                val endPos = nodesPositions[path.toNodeId]

                if (startPos != null && endPos != null) {
                    // Vector link
                    drawLine(
                        color = secondaryColor.copy(alpha = 0.5f),
                        start = startPos,
                        end = endPos,
                        strokeWidth = 1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                    )

                    // Flying packet particle along vector
                    val curProgress = (packetProgress + path.progress) % 1.0f
                    val packetX = startPos.x + (endPos.x - startPos.x) * curProgress
                    val packetY = startPos.y + (endPos.y - startPos.y) * curProgress

                    drawCircle(
                        color = Color.White,
                        radius = 3.5f,
                        center = Offset(packetX, packetY)
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.7f),
                        radius = 7f,
                        center = Offset(packetX, packetY),
                        style = Stroke(width = 1f)
                    )
                }
            }
        }
        
        // Watermark technical code overlays in corners
        Text(
            text = "SCANNING SYSTEM GRID // ENCRYPT_RATIO: 1.4F",
            color = Color(theme.primaryColor).copy(alpha = 0.4f),
            fontSize = 8.sp,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(4.dp)
        )
    }
}
