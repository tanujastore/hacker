package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulation.HackerTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun EncryptionHexScanner(
    theme: HackerTheme,
    modifier: Modifier = Modifier
) {
    val currentPrimary = Color(theme.primaryColor)
    val currentAccent = Color(theme.accentColor)

    // Maintaining State of 6 rows of 6 hex bytes
    var hexGrid by remember { mutableStateOf(generateInitialHexGrid()) }
    var currentAlgorithm by remember { mutableStateOf("RSA-2048") }
    var hashAttempt by remember { mutableStateOf(randomHashString()) }

    LaunchedEffect(Unit) {
        val algorithms = listOf("AES-256", "RSA-4096", "SHA-512", "CHACHA20", "ECC-SEC256K1")
        while (true) {
            delay(120) // Fast cyber calculations
            
            // Randomly update 2-3 hex values
            val updated = hexGrid.map { row ->
                row.map { byte ->
                    if (Random.nextFloat() < 0.25f) randomHexByte() else byte
                }
            }
            hexGrid = updated

            // Cycle security details
            if (Random.nextFloat() < 0.05f) {
                currentAlgorithm = algorithms.random()
            }
            if (Random.nextFloat() < 0.35f) {
                hashAttempt = randomHashString()
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "ALCO_CORE: $currentAlgorithm",
                color = currentAccent,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "SEED: 0x${hashAttempt.take(6)}",
                color = currentPrimary.copy(alpha = 0.8f),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        // Hexadecimal Grid blocks
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            hexGrid.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { byte ->
                        val isHighlighted = byte.startsWith("F") || byte.endsWith("0")
                        Text(
                            text = byte,
                            color = if (isHighlighted) currentAccent else currentPrimary.copy(alpha = 0.9f),
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Decrypt key hash status line
        Text(
            text = "HASH: $hashAttempt",
            color = currentPrimary,
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}

private fun generateInitialHexGrid(): List<List<String>> {
    return List(6) {
        List(6) { randomHexByte() }
    }
}

private fun randomHexByte(): String {
    val chars = "0123456789ABCDEF"
    return "${chars.random()}${chars.random()}"
}

private fun randomHashString(): String {
    val chars = "0123456789abcdef"
    val sb = StringBuilder()
    repeat(32) {
        sb.append(chars.random())
    }
    return sb.toString()
}
