package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulation.HackerTheme

@Composable
fun CyberDeckKeyboard(
    theme: HackerTheme,
    autoHackingActive: Boolean,
    onKeyTap: (String) -> Unit,
    onAutoHackToggle: () -> Unit,
    onClearTerminal: () -> Unit,
    onMuteToggle: () -> Unit,
    isMuted: Boolean,
    modifier: Modifier = Modifier
) {
    val currentPrimary = Color(theme.primaryColor)
    val currentAccent = Color(theme.accentColor)
    val currentBg = Color(theme.backgroundColor)

    val rows = listOf(
        listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
        listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "_"),
        listOf("Z", "X", "C", "V", "B", "N", "M", "/", "<", ">")
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(currentBg.copy(alpha = 0.9f))
            .border(1.dp, currentPrimary.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
            .padding(8.dp)
    ) {
        // First top functions panel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Auto Hacker Switch
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
                    .height(38.dp)
                    .border(
                        1.dp,
                        if (autoHackingActive) currentAccent else currentPrimary.copy(alpha = 0.5f),
                        RoundedCornerShape(2.dp)
                    )
                    .background(
                        if (autoHackingActive) currentAccent.copy(alpha = 0.15f) else Color.Transparent
                    )
                    .clickable { onAutoHackToggle() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                // Signal LED
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            if (autoHackingActive) currentAccent else Color.DarkGray,
                            shape = RoundedCornerShape(50)
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AUTO TYPIST",
                    color = if (autoHackingActive) currentAccent else currentPrimary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            // Mute Switch
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp)
                    .height(38.dp)
                    .border(1.dp, currentPrimary.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                    .background(if (isMuted) currentPrimary.copy(alpha = 0.1f) else Color.Transparent)
                    .clickable { onMuteToggle() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isMuted) "SOUND: MUTED" else "SOUND: AUDIO ON",
                    color = currentPrimary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            // Kill Buffer / Purge Switch
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
                    .height(38.dp)
                    .border(1.dp, currentPrimary.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                    .clickable { onClearTerminal() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "PURGE STREAM",
                    color = currentPrimary,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Mechanical Key Grid
        rows.forEach { keyRow ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                keyRow.forEach { charKey ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                            .aspectRatio(1f) // Square tactile keys
                            .border(1.dp, currentPrimary.copy(alpha = 0.4f), RoundedCornerShape(3.dp))
                            .background(currentPrimary.copy(alpha = 0.04f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null // clean ripple, fully custom
                            ) {
                                onKeyTap(charKey)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = charKey,
                            color = currentPrimary,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Bottom space bar action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .border(1.dp, currentPrimary.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                    .background(currentPrimary.copy(alpha = 0.08f))
                    .clickable { onKeyTap(" ") },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "SPACE // EXTRACT ENCRYPTED CHUNK",
                    color = currentPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
