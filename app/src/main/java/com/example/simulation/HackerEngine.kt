package com.example.simulation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

enum class HackerTheme(
    val id: String,
    val displayName: String,
    val primaryColor: Long,
    val secondaryColor: Long,
    val accentColor: Long,
    val backgroundColor: Long,
    val surfaceColor: Long
) {
    GREEN_TERMINAL(
        id = "green",
        displayName = "Green Terminal",
        primaryColor = 0xFF00FF33,
        secondaryColor = 0xFF00AA22,
        accentColor = 0xFF55FF88,
        backgroundColor = 0xFF000000,
        surfaceColor = 0xCC051107
    ),
    AMBER_CRT(
        id = "amber",
        displayName = "Amber CRT",
        primaryColor = 0xFFFF9900,
        secondaryColor = 0xFFCC6600,
        accentColor = 0xFFFFBB33,
        backgroundColor = 0xFF020100,
        surfaceColor = 0xCC140A00
    ),
    BLUE_CYBERPUNK(
        id = "blue",
        displayName = "Blue Cyberpunk",
        primaryColor = 0xFF00E5FF,
        secondaryColor = 0xFF9F00FF,
        accentColor = 0xFFFF007F,
        backgroundColor = 0xFF03020A,
        surfaceColor = 0xCC080B1A
    ),
    RED_ALERT(
        id = "red",
        displayName = "Red Alert",
        primaryColor = 0xFFFF0033,
        secondaryColor = 0xFF990011,
        accentColor = 0xFFFFEE00,
        backgroundColor = 0xFF050001,
        surfaceColor = 0xCC1C0305
    )
}

data class PopupAlert(
    val id: Long,
    val message: String,
    val alertType: AlertType,
    val timestamp: Long = System.currentTimeMillis()
)

enum class AlertType {
    SUCCESS,
    WARNING,
    SYSTEM,
    CRITICAL
}

data class NetworkNode(
    val id: String,
    val name: String,
    val latitudeFraction: Float, // fractional representation on canvas
    val longitudeFraction: Float,
    val status: NodeStatus,
    val activeConnectionId: String? = null
)

enum class NodeStatus {
    SECURE,
    ATTACKED,
    BYPASSED,
    OFFLINE
}

data class ConnectionPath(
    val fromNodeId: String,
    val toNodeId: String,
    val progress: Float, // 0.0 to 1.0 animation
    val label: String
)

class HackerEngine {
    
    // Custom full script that spits out lines of text like a movie hacker typing
    val codeCorpus = """
#include <iostream>
#include <sys/socket.h>
#include <netinet/in.h>
#include <arpa/inet.h>
#include <unistd.h>
#include <openssl/sha.h>
#include <openssl/aes.h>

#define MAINFRAME_IP "10.240.99.182"
#define PORT_BANNED 2048

class FirewallBypasser {
private:
    int socket_fd;
    struct sockaddr_in target_addr;
    unsigned char xor_key = 0x3F;

public:
    FirewallBypasser() {
        socket_fd = socket(AF_INET, SOCK_STREAM, 0);
        target_addr.sin_family = AF_INET;
        target_addr.sin_port = htons(8080);
        inet_pton(AF_INET, MAINFRAME_IP, &target_addr.sin_addr);
        std::cout << "[INIT] Establishing connection tunnel to mainframe..." << std::endl;
    }

    bool execute_handshake() {
        std::cout << "[-] Performing quantum decryption shake..." << std::endl;
        char payload[1024] = {0};
        for(int i = 0; i < 512; ++i) {
            payload[i] = (char)(rand() % 256 ^ xor_key);
        }
        
        std::cout << "[FS] System security log corrupted successfully." << std::endl;
        std::cout << "[SU] Setting EUID = 0 (root-elevation grants granted)" << std::endl;
        return true;
    }

    void bypass_dns_cache() {
        std::cout << "[ROUTE] Swapping local DNS routing flags..." << std::endl;
        const char* hosts[] = {"gateway.net", "db.mainframe.gov", "dns.auth.api"};
        for(auto host : hosts) {
            std::cout << "[OK] Poisoned routing cache entry: " << host << " -> 127.0.0.1" << std::endl;
        }
    }
};

int main() {
    FirewallBypasser bypassObject;
    if (bypassObject.execute_handshake()) {
        bypassObject.bypass_dns_cache();
        std::cout << "[SUCCESS] CORE MAINFRAME ENCRYPTED HANDSHAKE VERIFIED" << std::endl;
        std::cout << "[ALERT] OVERRIDE KEY GENERATED: 99x-A7a-PP2" << std::endl;
    }
    return 0;
}

// ----------------------------------------------------
// NODE BACKUP INSTRUCTION SET #88A2
// ----------------------------------------------------
void purge_syslogs() {
    char clean_cmd[] = "rm -rf /var/log/secure && touch /var/log/secure";
    volatile int bypass_mask = 0xDEADBEEF;
    asm("nop");
    printf("[DISPATCH] Auditable logging metrics safely overridden with dummy stream.\n");
}
""".trimIndent()

    private val _terminalOutputList = MutableStateFlow<List<String>>(
        listOf(
            "SYS_LOG: TERMINAL INTERFACE STABLE",
            "SYS_LOG: NETWORK SCAN INITIALIZED...",
            "SYS_LOG: THEMES COMPATIBLE [GREEN_PHOSPHOR, GOLD_AMBER, SHADOW_CYAN, HAZARD_RED]",
            "SYS_LOG: PRESS ANY KEY OR TAP SCREEN TO COMMENCE INTRUSTION MANUAL OVERRIDE."
        )
    )
    val terminalOutputList: StateFlow<List<String>> = _terminalOutputList.asStateFlow()

    private val _currentTheme = MutableStateFlow(HackerTheme.GREEN_TERMINAL)
    val currentTheme: StateFlow<HackerTheme> = _currentTheme.asStateFlow()

    // Interactive state parameters (0f to 100f)
    private val _progressBypassingFirewall = MutableStateFlow(12f)
    val progressBypassingFirewall: StateFlow<Float> = _progressBypassingFirewall.asStateFlow()

    private val _progressDecryptingDatabase = MutableStateFlow(5f)
    val progressDecryptingDatabase: StateFlow<Float> = _progressDecryptingDatabase.asStateFlow()

    private val _progressAccessingMainframe = MutableStateFlow(0f)
    val progressAccessingMainframe: StateFlow<Float> = _progressAccessingMainframe.asStateFlow()

    private val _progressUploadingPayload = MutableStateFlow(0f)
    val progressUploadingPayload: StateFlow<Float> = _progressUploadingPayload.asStateFlow()

    private val _threatLevel = MutableStateFlow(42f) // Out of 100
    val threatLevel: StateFlow<Float> = _threatLevel.asStateFlow()

    private val _popupAlert = MutableStateFlow<PopupAlert?>(null)
    val popupAlert: StateFlow<PopupAlert?> = _popupAlert.asStateFlow()

    private val _systemStats = MutableStateFlow(SystemStats())
    val systemStats: StateFlow<SystemStats> = _systemStats.asStateFlow()

    private val _autoHackingEnabled = MutableStateFlow(false)
    val autoHackingEnabled: StateFlow<Boolean> = _autoHackingEnabled.asStateFlow()

    // Map Nodes
    val mapNodes = listOf(
        NetworkNode("us_east", "US-EAST (Primary Gateway)", 0.35f, 0.30f, NodeStatus.ATTACKED),
        NetworkNode("eu_central", "EU-CENTRAL (Proxy Node)", 0.38f, 0.50f, NodeStatus.BYPASSED),
        NetworkNode("asia_east", "ASIA-EAST (Command Base)", 0.45f, 0.80f, NodeStatus.SECURE),
        NetworkNode("ru_co", "RU-SQUAD (Encryption Core)", 0.28f, 0.68f, NodeStatus.BYPASSED),
        NetworkNode("br_south", "BR_GATE (Relay Gateway)", 0.72f, 0.38f, NodeStatus.OFFLINE),
        NetworkNode("mainframe", "MAINFRAME CENTRAL (Secure)", 0.48f, 0.52f, NodeStatus.ATTACKED)
    )

    private val _activePaths = MutableStateFlow<List<ConnectionPath>>(emptyList())
    val activePaths: StateFlow<List<ConnectionPath>> = _activePaths.asStateFlow()

    // Pointer of what character in codeCorpus is typed next
    private var corpusPointer = 0
    private var popupCounter = 0L

    fun changeTheme(theme: HackerTheme) {
        _currentTheme.value = theme
    }

    fun toggleAutoHacking() {
        _autoHackingEnabled.value = !_autoHackingEnabled.value
    }

    fun triggerPopup(message: String, type: AlertType) {
        popupCounter++
        _popupAlert.value = PopupAlert(popupCounter, message, type)
    }

    fun dismissAlert() {
        _popupAlert.value = null
    }

    // Advance code simulation as feedback to tapping / typing / auto-running
    fun simulateType(charCount: Int = 12): Boolean {
        var didAdvanceStats = false
        val codeLength = codeCorpus.length
        val endPos = (corpusPointer + charCount) % codeLength
        val block = StringBuilder()
        
        // Loop around and grab text
        if (endPos < corpusPointer) {
            block.append(codeCorpus.substring(corpusPointer))
            block.append(codeCorpus.substring(0, endPos))
        } else {
            block.append(codeCorpus.substring(corpusPointer, endPos))
        }
        corpusPointer = endPos

        // Format code corpus text into clean readable terminal blocks
        val lines = block.toString().split('\n').filter { it.isNotEmpty() }
        if (lines.isNotEmpty()) {
            val list = _terminalOutputList.value.toMutableList()
            lines.forEach { line ->
                list.add(line)
            }
            // Retain up to last 150 lines
            if (list.size > 150) {
                _terminalOutputList.value = list.subList(list.size - 150, list.size)
            } else {
                _terminalOutputList.value = list
            }
            didAdvanceStats = true
        }

        // Auto progress standard metrics
        if (Random.nextFloat() < 0.35f) {
            advanceProgress()
        }

        // Random stats fluctuations
        val currentStats = _systemStats.value
        _systemStats.value = currentStats.copy(
            cpuUsage = (currentStats.cpuUsage + Random.nextInt(-4, 6)).coerceIn(10, 99),
            memoryUsage = (currentStats.memoryUsage + Random.nextInt(-2, 3)).coerceIn(15, 95),
            networksScanned = currentStats.networksScanned + if (Random.nextFloat() < 0.05f) 1 else 0,
            payloadSize = currentStats.payloadSize + if (Random.nextFloat() < 0.2f) Random.nextFloat() * 1.4f else 0f
        )

        return didAdvanceStats
    }

    private fun advanceProgress() {
        // Firewall Progress
        if (_progressBypassingFirewall.value < 100f) {
            val newVal = (_progressBypassingFirewall.value + Random.nextFloat() * 5.5f).coerceAtMost(100f)
            _progressBypassingFirewall.value = newVal
            if (newVal >= 100f) {
                triggerPopup("FIREWALL DEACTIVATED - BYPASS STATUS: CRITICAL SUCCESS", AlertType.SUCCESS)
                addTerminalLog("[BYPASS] WARNING: Firewall integrity drops to 0. Ports are wide open.")
            }
        } else if (_progressDecryptingDatabase.value < 100f) {
            val newVal = (_progressDecryptingDatabase.value + Random.nextFloat() * 4.2f).coerceAtMost(100f)
            _progressDecryptingDatabase.value = newVal
            if (newVal >= 100f) {
                triggerPopup("SECURE DATABASE DECRYPTED - EXTRACTING HEX BLOCKS", AlertType.SUCCESS)
                addTerminalLog("[DECRYPT] SHA-256 Collision mapped. Extracted 4,890 login credentials.")
            }
        } else if (_progressAccessingMainframe.value < 100f) {
            val newVal = (_progressAccessingMainframe.value + Random.nextFloat() * 3.5f).coerceAtMost(100f)
            _progressAccessingMainframe.value = newVal
            if (newVal >= 100f) {
                triggerPopup("ROOT ACCESS ESTABLISHED IN CENTRAL MAINFRAME", AlertType.SUCCESS)
                addTerminalLog("[ROOT] Shell connected (uid=0, level=MAXIMUM_SYSTEM_OVERLORD). Ready for payload.")
            }
        } else if (_progressUploadingPayload.value < 100f) {
            val newVal = (_progressUploadingPayload.value + Random.nextFloat() * 3.1f).coerceAtMost(100f)
            _progressUploadingPayload.value = newVal
            if (newVal >= 100f) {
                triggerPopup("PAYLOAD LAUNCHED - ENCRYPTION LOG LOCKS DETECTED", AlertType.CRITICAL)
                addTerminalLog("[MALWARE] Ransom injection confirmed. Total encryption locked down.")
            }
        } else {
            // Reset state randomly
            _progressBypassingFirewall.value = Random.nextInt(5, 25).toFloat()
            _progressDecryptingDatabase.value = 0f
            _progressAccessingMainframe.value = 0f
            _progressUploadingPayload.value = 0f
            addTerminalLog("[SYSTEM] Cycle renewal triggered to target partition Node #2081")
        }

        // Threat level follows progress
        val calculatedThreat = (
            _progressBypassingFirewall.value * 0.2f +
            _progressDecryptingDatabase.value * 0.25f +
            _progressAccessingMainframe.value * 0.25f +
            _progressUploadingPayload.value * 0.3f
        ).coerceIn(10f, 100f)
        _threatLevel.value = calculatedThreat

        // Modulate connection paths
        regenerateConnectionPaths()
    }

    private fun regenerateConnectionPaths() {
        val paths = mutableListOf<ConnectionPath>()
        val baseNode = mapNodes[Random.nextInt(mapNodes.size - 1)]
        val targetNode = "mainframe"
        if (Random.nextFloat() < 0.45f) {
            paths.add(
                ConnectionPath(
                    fromNodeId = baseNode.id,
                    toNodeId = targetNode,
                    progress = Random.nextFloat(),
                    label = "Tunneling PKT #${Random.nextInt(1000, 9999)}"
                )
            )
        }
        if (Random.nextFloat() < 0.25f) {
            val n1 = mapNodes[Random.nextInt(mapNodes.size)]
            val n2 = mapNodes[Random.nextInt(mapNodes.size)]
            if (n1.id != n2.id) {
                paths.add(
                    ConnectionPath(
                        fromNodeId = n1.id,
                        toNodeId = n2.id,
                        progress = Random.nextFloat(),
                        label = "Z-Relay Overpass"
                    )
                )
            }
        }
        _activePaths.value = paths
    }

    fun addTerminalLog(message: String) {
        val list = _terminalOutputList.value.toMutableList()
        list.add(message)
        _terminalOutputList.value = if (list.size > 150) list.subList(list.size - 150, list.size) else list
    }

    fun clearTerminal() {
        _terminalOutputList.value = listOf("[SYS] Buffer purged. Logging system operational.")
    }
}

data class SystemStats(
    val cpuUsage: Int = 45,
    val memoryUsage: Int = 62,
    val networksScanned: Int = 11,
    val payloadSize: Float = 12.4f,
    val encryptKeysCracked: Int = 1420
)
