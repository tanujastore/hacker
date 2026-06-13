package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simulation.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HackerDashboard(modifier: Modifier = Modifier) {
    val engine = remember { HackerEngine() }
    val audioSynth = remember { SoundSynthesizer() }
    
    // Engine State collectors
    val currentTheme by engine.currentTheme.collectAsState()
    val terminalLogs by engine.terminalOutputList.collectAsState()
    val progressFirewall by engine.progressBypassingFirewall.collectAsState()
    val progressDatabase by engine.progressDecryptingDatabase.collectAsState()
    val progressMainframe by engine.progressAccessingMainframe.collectAsState()
    val progressPayload by engine.progressUploadingPayload.collectAsState()
    val threatLevel by engine.threatLevel.collectAsState()
    val popupAlert by engine.popupAlert.collectAsState()
    val systemStats by engine.systemStats.collectAsState()
    val autoHackingActive by engine.autoHackingEnabled.collectAsState()
    val connectionPaths by engine.activePaths.collectAsState()

    var isMuted by remember { mutableStateOf(false) }
    var sandboxModeActive by remember { mutableStateOf(false) } // Sandbox Drag vs Tiled Dashboard

    val coroutineScope = rememberCoroutineScope()
    val terminalListState = rememberLazyListState()

    // Sound manager mute synchronizer
    LaunchedEffect(isMuted) {
        audioSynth.isMuted = isMuted
    }

    // Auto Hacking Typist Coroutine Loop
    LaunchedEffect(autoHackingActive) {
        if (autoHackingActive) {
            while (autoHackingActive) {
                delay(Random.nextLong(150, 300))
                val advanced = engine.simulateType(charCount = Random.nextInt(12, 24))
                if (advanced) {
                    audioSynth.playTypeTick()
                }
                
                // Randomly spawn popups during active hacking cycles
                if (Random.nextFloat() < 0.05f) {
                    val messages = listOf(
                        "ACCESS GRANTED // BYPASS PROTOCOL VERIFIED",
                        "SECURITY OVERRIDE CODE: 99x-A7a-PP2",
                        "CONNECTION ESTABLISHED // PORT 22 TUNNELS INJECTED",
                        "ROOT ACCESS ENABLED: PRIORITY SHELL DEPLOYED"
                    )
                    val alertType = if (Random.nextFloat() < 0.4f) AlertType.SUCCESS else AlertType.SYSTEM
                    val msg = messages.random()
                    engine.triggerPopup(msg, alertType)
                }
            }
        }
    }

    // Trigger audio effects when any alert popup occurs
    LaunchedEffect(popupAlert) {
        popupAlert?.let { alert ->
            when (alert.alertType) {
                AlertType.SUCCESS -> audioSynth.playAccessSuccessChime()
                AlertType.WARNING, AlertType.CRITICAL -> audioSynth.playWarningAlarm()
                else -> audioSynth.playNotificationBeep()
            }
        }
    }

    // Auto-scroll terminal log to bottom on additions
    LaunchedEffect(terminalLogs.size) {
        if (terminalLogs.isNotEmpty()) {
            terminalListState.animateScrollToItem(terminalLogs.size - 1)
        }
    }

    val currentPrimary = Color(currentTheme.primaryColor)
    val currentAccent = Color(currentTheme.accentColor)
    val currentSecondary = Color(currentTheme.secondaryColor)
    val currentBg = Color(currentTheme.backgroundColor)
    val currentSurface = Color(currentTheme.surfaceColor)

    // Main layout container with full screen styling
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(currentBg)
    ) {
        // 1. Digital Matrix Rain on Background
        MatrixDigitalRain(
            theme = currentTheme,
            intensityPercent = 80
        )

        // 2. Main Dashboard Panel
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding())
        ) {
            // Header panel (Status bar safe margin included)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Title and Threat Status
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .background(currentAccent, shape = RoundedCornerShape(50))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "HACKER_NET // SYS_V3.9",
                            color = currentPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = 1.sp
                        )
                    }

                    // Sound Toggle Indicator
                    Icon(
                        imageVector = if (isMuted) Icons.Default.Lock else Icons.Default.PlayArrow,
                        contentDescription = "Sound trigger",
                        tint = currentPrimary,
                        modifier = Modifier
                            .size(20.dp)
                            .clickable { isMuted = !isMuted }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Theme selection triggers (Horizontal Row of Phosphors)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HackerTheme.values().forEach { t ->
                        val selected = currentTheme == t
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    1.dp,
                                    if (selected) Color(t.accentColor) else Color(t.primaryColor).copy(alpha = 0.4f),
                                    RoundedCornerShape(2.dp)
                                )
                                .background(
                                    if (selected) Color(t.primaryColor).copy(alpha = 0.15f) else Color.Transparent
                                )
                                .clickable {
                                    audioSynth.playNotificationBeep()
                                    engine.changeTheme(t)
                                }
                                .padding(vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = t.displayName.split(" ")[0].uppercase(),
                                color = if (selected) Color(t.accentColor) else Color(t.primaryColor).copy(alpha = 0.7f),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tactical Control Row: Interactive mode switches
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sandbox Layout vs Tiled grid dashboard mode toggle button
                    Row(
                        modifier = Modifier
                            .border(1.dp, currentPrimary.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
                            .clickable {
                                sandboxModeActive = !sandboxModeActive
                                audioSynth.playNotificationBeep()
                                engine.addTerminalLog("[SYS] Switched panel view mode to ${if (sandboxModeActive) "DRAGGABLE SANDBOX" else "TILED GRIDS"}")
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (sandboxModeActive) Icons.Default.Settings else Icons.Default.Menu,
                            contentDescription = "Viewport switch",
                            tint = currentPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (sandboxModeActive) "MODE: DRAGGABLE DECKS" else "MODE: TILED TILES",
                            color = currentPrimary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Threat gauge readout
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "THREAT GAUGE:",
                            color = currentPrimary.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        val threatText = when {
                            threatLevel > 80f -> "CRITICAL BREACH"
                            threatLevel > 50f -> "ELEVATED ALERT"
                            threatLevel > 25f -> "ACTIVE TRACING"
                            else -> "SYSTEM COVERT"
                        }
                        Text(
                            text = "$threatText [${threatLevel.toInt()}%]".uppercase(),
                            color = if (threatLevel > 80f) currentAccent else currentPrimary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(if (threatLevel > 80f) currentAccent.copy(alpha = 0.15f) else Color.Transparent)
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = currentPrimary.copy(alpha = 0.3f))

            // 3. Central Working Deck Port (Responsive Split depending on viewport flag)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (sandboxModeActive) {
                    // Truly Draggable overlapping cyber window sandbox viewport
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Background message
                        Text(
                            text = "HACKER SANDBOX DECKS\nDRAG HEADERS TO ARRANGE VECTORS",
                            color = currentPrimary.copy(alpha = 0.15f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.Center)
                        )

                        // Window 1: Terminal Typist (Left main deck)
                        CyberWindow(
                            title = "Mainframe Terminal Logs (Interactive)",
                            theme = currentTheme,
                            initialX = 20f,
                            initialY = 40f,
                            modifier = Modifier
                                .width(310.dp)
                                .height(260.dp),
                            onClose = { sandboxModeActive = false }
                        ) {
                            TerminalTypistLogsView(
                                terminalLogs = terminalLogs,
                                currentTheme = currentTheme,
                                listState = terminalListState,
                                onScreenTap = {
                                    engine.simulateType()
                                    audioSynth.playTypeTick()
                                }
                            )
                        }

                        // Window 2: Global Cyber Relays Map (Header center right)
                        CyberWindow(
                            title = "Tactical Overpass Location Radar",
                            theme = currentTheme,
                            initialX = 60f,
                            initialY = 280f,
                            modifier = Modifier
                                .width(320.dp)
                                .height(220.dp)
                        ) {
                            WorldMapCanvas(
                                nodes = engine.mapNodes,
                                activePaths = connectionPaths,
                                theme = currentTheme,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Window 3: Encryption Progress Diagnostics & Stats (Lower left)
                        CyberWindow(
                            title = "Intrusion Metrics Engine",
                            theme = currentTheme,
                            initialX = 30f,
                            initialY = 510f,
                            modifier = Modifier
                                .width(300.dp)
                                .height(200.dp)
                        ) {
                            ProgressAndDiagnosticsBlock(
                                theme = currentTheme,
                                progressFirewall = progressFirewall,
                                progressDatabase = progressDatabase,
                                progressMainframe = progressMainframe,
                                progressPayload = progressPayload,
                                systemStats = systemStats
                            )
                        }

                        // Window 4: Hex Hash Grid Scanner (Lower center right)
                        CyberWindow(
                            title = "Cipher Keys (AES-256 Blocks)",
                            theme = currentTheme,
                            initialX = 20f,
                            initialY = 720f,
                            modifier = Modifier
                                .width(320.dp)
                                .height(160.dp)
                        ) {
                            EncryptionHexScanner(theme = currentTheme)
                        }
                    }
                } else {
                    // Flowing Tiled Dashboard (Mobile safe scrolling list)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Part A: Map
                        item {
                            CyberWindow(
                                title = "Tactical Overpass Location Radar",
                                theme = currentTheme,
                                isDraggable = false
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                ) {
                                    WorldMapCanvas(
                                        nodes = engine.mapNodes,
                                        activePaths = connectionPaths,
                                        theme = currentTheme,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        // Part B: Hacking Terminal Logs (Interactive viewport)
                        item {
                            CyberWindow(
                                title = "Mainframe Terminal Logs (Interactive)",
                                theme = currentTheme,
                                isDraggable = false
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = "* TAP INSIDE TERMINAL AREA OR PRESS DECK KEYS TO HACK *",
                                        color = currentAccent,
                                        fontSize = 8.sp,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                    ) {
                                        TerminalTypistLogsView(
                                            terminalLogs = terminalLogs,
                                            currentTheme = currentTheme,
                                            listState = terminalListState,
                                            onScreenTap = {
                                                engine.simulateType()
                                                audioSynth.playTypeTick()
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Part C: Threat Status & Auto Metrics
                        item {
                            CyberWindow(
                                title = "Intrusion Metrics Engine",
                                theme = currentTheme,
                                isDraggable = false
                            ) {
                                ProgressAndDiagnosticsBlock(
                                    theme = currentTheme,
                                    progressFirewall = progressFirewall,
                                    progressDatabase = progressDatabase,
                                    progressMainframe = progressMainframe,
                                    progressPayload = progressPayload,
                                    systemStats = systemStats
                                )
                            }
                        }

                        // Part D: Crypt Cryptography scanner keys
                        item {
                            CyberWindow(
                                title = "Cipher Decryption (Hex Streams)",
                                theme = currentTheme,
                                isDraggable = false
                            ) {
                                EncryptionHexScanner(theme = currentTheme)
                            }
                        }

                        // Part E: Manual Alarm Tester Buttons
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, currentAccent.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
                                        .background(currentAccent.copy(alpha = 0.15f))
                                        .clickable {
                                            engine.triggerPopup(
                                                "ACCESS GRANTED // MAINFRAME ENCRYPT BYPASSED",
                                                AlertType.SUCCESS
                                            )
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "TEST ACCESS POPUP",
                                        color = currentAccent,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, Color.Red.copy(alpha = 0.8f), RoundedCornerShape(2.dp))
                                        .background(Color.Red.copy(alpha = 0.15f))
                                        .clickable {
                                            engine.triggerPopup(
                                                "CRITICAL SECURITY OVERRIDE WARNING",
                                                AlertType.CRITICAL
                                            )
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "TEST ERROR POPUP",
                                        color = Color.Red,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Cyber Mechanical Keypad at bottom base
            CyberDeckKeyboard(
                theme = currentTheme,
                autoHackingActive = autoHackingActive,
                onKeyTap = { key ->
                    engine.simulateType(charCount = 8)
                    audioSynth.playTypeTick()
                },
                onAutoHackToggle = {
                    engine.toggleAutoHacking()
                    audioSynth.playNotificationBeep()
                },
                onClearTerminal = {
                    engine.clearTerminal()
                    audioSynth.playNotificationBeep()
                },
                onMuteToggle = {
                    isMuted = !isMuted
                },
                isMuted = isMuted,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        // 5. Sliding intrusion alert popups (Central modal screen overlay)
        AnimatedVisibility(
            visible = popupAlert != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(20.dp)
        ) {
            popupAlert?.let { alert ->
                val popupColor = when (alert.alertType) {
                    AlertType.SUCCESS -> currentAccent
                    AlertType.WARNING, AlertType.CRITICAL -> Color.Red
                    else -> currentPrimary
                }

                Box(
                    modifier = Modifier
                        .border(2.dp, popupColor, RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.95f))
                        .padding(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(280.dp)
                    ) {
                        // Pulsing red danger indicator
                        Icon(
                            imageVector = if (alert.alertType == AlertType.SUCCESS) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = "Alert Symbol",
                            tint = popupColor,
                            modifier = Modifier
                                .size(48.dp)
                                .padding(bottom = 8.dp)
                        )

                        Text(
                            text = if (alert.alertType == AlertType.SUCCESS) "ACCESS SUCCESSFUL" else "SECURITY PENETRATION OVERRIDE",
                            color = popupColor,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = alert.message,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = { engine.dismissAlert() },
                            colors = ButtonDefaults.buttonColors(containerColor = popupColor),
                            shape = RoundedCornerShape(2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "DISMISS PROMPT",
                                color = Color.Black,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 6. Tube glass retro scanline overlays in top layer
        CrtOverlay(theme = currentTheme)
    }
}

@Composable
fun TerminalTypistLogsView(
    terminalLogs: List<String>,
    currentTheme: HackerTheme,
    listState: androidx.compose.foundation.lazy.LazyListState,
    onScreenTap: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable { onScreenTap() }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            items(terminalLogs) { log ->
                Text(
                    text = log,
                    color = Color(currentTheme.primaryColor),
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun ProgressAndDiagnosticsBlock(
    theme: HackerTheme,
    progressFirewall: Float,
    progressDatabase: Float,
    progressMainframe: Float,
    progressPayload: Float,
    systemStats: SystemStats
) {
    val currentPrimary = Color(theme.primaryColor)
    val currentAccent = Color(theme.accentColor)

    Column(modifier = Modifier.fillMaxWidth()) {
        // Multi Animated progress metrics
        ProgressMetricsBar(label = "Bypassing Firewall", progress = progressFirewall / 100f, color = currentPrimary)
        ProgressMetricsBar(label = "Decrypting Database", progress = progressDatabase / 100f, color = currentPrimary)
        ProgressMetricsBar(label = "Accessing Mainframe", progress = progressMainframe / 100f, color = currentAccent)
        ProgressMetricsBar(label = "Uploading Payload", progress = progressPayload / 100f, color = currentAccent)

        Spacer(modifier = Modifier.height(10.dp))

        // System CPU/Memory metrics
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                Text(
                    text = "CPU DISCHARGE [${systemStats.cpuUsage}%]",
                    color = currentPrimary,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { systemStats.cpuUsage / 100f },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = currentPrimary,
                    trackColor = currentPrimary.copy(alpha = 0.15f),
                )
            }

            Column(modifier = Modifier.weight(1f).padding(start = 6.dp)) {
                Text(
                    text = "MEM MATRIX [${systemStats.memoryUsage}%]",
                    color = currentPrimary,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                LinearProgressIndicator(
                    progress = { systemStats.memoryUsage / 100f },
                    modifier = Modifier.fillMaxWidth().height(4.dp),
                    color = currentPrimary,
                    trackColor = currentPrimary.copy(alpha = 0.15f),
                )
            }
        }
    }
}

@Composable
fun ProgressMetricsBar(
    label: String,
    progress: Float,
    color: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label.uppercase(),
                color = color,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${(progress * 100).toInt()}%",
                color = color,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = color,
            trackColor = color.copy(alpha = 0.15f),
        )
    }
}
