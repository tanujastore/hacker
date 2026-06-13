package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import com.example.simulation.HackerTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun MatrixDigitalRain(
    modifier: Modifier = Modifier,
    theme: HackerTheme,
    intensityPercent: Int = 80
) {
    val charList = remember {
        "0123456789ABCDEFｦｧｨｩｪｫｬｭｮｯｰｱｲｳｴｵｶｷｸｹｺｻｼｽｾｿﾀﾁﾂﾃﾄﾅﾆﾇﾈﾉﾊﾋﾌﾍﾎﾏﾐﾑﾒﾓﾔﾕﾖﾗﾘﾙﾚﾛﾜﾝ".toList()
    }
    
    // Total streams based on screen size (we initialize on first sizing block)
    var canvasSize by remember { mutableStateOf(Pair(0, 0)) }
    val columnsCount = if (canvasSize.first > 0) (canvasSize.first / 28) else 15
    
    // We maintain state of the rain columns
    val streams = remember(columnsCount) {
        List(columnsCount) { col ->
            createRandomStream(col, canvasSize.second, charList)
        }
    }
    
    // Tick system update coroutine
    LaunchedEffect(canvasSize, intensityPercent) {
        while (true) {
            delay(50) // 20 frames per second for smooth cybernetic style
            streams.forEach { stream ->
                // Move stream down
                stream.yOffset += stream.speed
                
                // Randomly flicker letters
                if (Random.nextFloat() < 0.15f) {
                    stream.mutateCharacters(charList)
                }
                
                // Reset stream if fully offscreen
                if (stream.yOffset > (canvasSize.second + 300f)) {
                    stream.reset(canvasSize.second, Random.nextFloat() * 1.5f + 0.5f)
                }
            }
            // Trigger recomposition on Canvas by updating a lightweight counter
        }
    }
    
    // Direct render block
    Canvas(
        modifier = modifier
            .fillMaxSize()
    ) {
        val width = size.width.toInt()
        val height = size.height.toInt()
        
        if (width != canvasSize.first || height != canvasSize.second) {
            canvasSize = Pair(width, height)
        }
        
        drawIntoCanvas { canvas ->
            val nativeCanvas = canvas.nativeCanvas
            val paint = android.graphics.Paint().apply {
                isAntiAlias = true
                textSize = 24f
                typeface = android.graphics.Typeface.MONOSPACE
            }
            
            val themePrimary = theme.primaryColor
            
            streams.forEach { stream ->
                val colX = stream.colIndex * (width.getColRatio(columnsCount))
                
                for (i in 0 until stream.length) {
                    val charY = stream.yOffset - (i * 30f)
                    // Skip if off above screen boundaries 
                    if (charY < -30f || charY > height + 30) continue
                    
                    val charStr = stream.characters.getOrNull(i % stream.characters.size)?.toString() ?: "A"
                    
                    // The leading head characters glow neon white, transition to full primary color, then fade
                    val fontColor = when (i) {
                        0 -> Color.White // glowing tip
                        1 -> Color(theme.accentColor) // neon accent
                        else -> {
                            val alphaFraction = (1.0f - (i.toFloat() / stream.length.toFloat())).coerceIn(0.1f, 1.0f)
                            Color(themePrimary).copy(alpha = alphaFraction)
                        }
                    }
                    
                    paint.color = fontColor.hashCode()
                    nativeCanvas.drawText(charStr, colX, charY, paint)
                }
            }
        }
    }
}

private fun Int.getColRatio(count: Int): Float {
    if (count <= 0) return 30f
    return this.toFloat() / count.toFloat()
}

class RainColumnState(
    val colIndex: Int,
    var yOffset: Float,
    var speed: Float,
    var length: Int,
    var characters: List<Char>
) {
    fun reset(screenHeight: Int, speedMultiplier: Float) {
        yOffset = -Random.nextInt(100, 800).toFloat()
        speed = (Random.nextFloat() * 12f + 8f) * speedMultiplier
        length = Random.nextInt(8, 22)
    }
    
    fun mutateCharacters(corpus: List<Char>) {
        if (characters.isNotEmpty()) {
            val list = characters.toMutableList()
            val indexToChange = Random.nextInt(list.size)
            list[indexToChange] = corpus.random()
            characters = list
        }
    }
}

private fun createRandomStream(colIndex: Int, height: Int, corpus: List<Char>): RainColumnState {
    val initialY = -Random.nextInt(50, 1200).toFloat()
    val initialSpeed = Random.nextFloat() * 14f + 8f
    val initialLength = Random.nextInt(8, 22)
    val words = List(initialLength) { corpus.random() }
    return RainColumnState(colIndex, initialY, initialSpeed, initialLength, words)
}
