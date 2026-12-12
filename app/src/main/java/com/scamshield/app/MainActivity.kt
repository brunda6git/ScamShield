
package com.scamshield.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scamshield.app.detector.*
import kotlinx.coroutines.launch

private val LightColors = lightColorScheme(
    primary = Color(0xFF087F70),
    onPrimary = Color.White,
    secondary = Color(0xFF7666B5),
    background = Color(0xFFF3F5FA),
    surface = Color.White,
    onBackground = Color(0xFF17233B),
    onSurface = Color(0xFF17233B)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    onPrimary = Color(0xFF062D2B),
    secondary = Color(0xFFB9A8FF),
    background = Color(0xFF0B1220),
    surface = Color(0xFF172438),
    onBackground = Color(0xFFF8FAFC),
    onSurface = Color(0xFFF8FAFC)
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val detector = HybridDetector(
            RuleBasedDetector(),
            MlDetector(this)
        )

        val preferences = ThemePreferences(this)

        setContent {
            val savedTheme by preferences.theme.collectAsState(
                initial = AppTheme.LIGHT
            )

            val isDark = when (savedTheme) {
                AppTheme.LIGHT -> false
                AppTheme.DARK -> true
                AppTheme.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
            }

            MaterialTheme(
                colorScheme = if (isDark) DarkColors else LightColors
            ) {
                val scope = rememberCoroutineScope()

                ScamShieldApp(
                    detector = detector,
                    selectedTheme = savedTheme,
                    onThemeChange = { theme ->
                        scope.launch {
                            preferences.saveTheme(theme)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ScamShieldApp(
    detector: HybridDetector,
    selectedTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit
) {
    var screen by remember { mutableStateOf("Home") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                listOf("Home", "Scan", "Learn", "Settings").forEach { item ->
                    NavigationBarItem(
                        selected = screen == item,
                        onClick = { screen = item },
                        icon = {
                            Text(
                                when (item) {
                                    "Home" -> "⌂"
                                    "Scan" -> "⌕"
                                    "Learn" -> "▤"
                                    else -> "⚙"
                                }
                            )
                        },
                        label = { Text(item) }
                    )
                }
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (screen) {
                "Home" -> HomeScreen(
                    onScan = { screen = "Scan" },
                    onLearn = { screen = "Learn" }
                )

                "Scan" -> ScanScreen(detector)

                "Learn" -> LearnScreen()

                "Settings" -> SettingsScreen(
                    selectedTheme = selectedTheme,
                    onThemeChange = onThemeChange
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    onScan: () -> Unit,
    onLearn: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Text(
                    "SCAMSHIELD",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "YOUR DIGITAL SAFETY COMPANION",
                    style = MaterialTheme.typography.labelSmall
                )
            }

            Text("🛡️", style = MaterialTheme.typography.headlineLarge)
        }

        Spacer(Modifier.height(8.dp))

        Text(
            "WELCOME BACK 👋",
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelLarge
        )

        Text(
            "Your safety,\nour priority.",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Stay alert. Detect scams. Browse safely.",
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("🔍", style = MaterialTheme.typography.headlineLarge)

                Text(
                    "Check before you trust.",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                Text(
                    "Analyse suspicious messages using smart offline detection.",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                )

                Button(
                    onClick = onScan,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Start Scanning →")
                }
            }
        }

        Text(
            "YOUR PROTECTION TOOLS",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard(
                "💬",
                "Message Scan",
                "Detect suspicious texts",
                Modifier.weight(1f),
                onScan
            )

            FeatureCard(
                "🧠",
                "Smart Detection",
                "Rules + ML + Hybrid",
                Modifier.weight(1f),
                onScan
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard(
                "📚",
                "Scam Awareness",
                "Learn how to stay safe",
                Modifier.weight(1f),
                onLearn
            )

            FeatureCard(
                "🔒",
                "Offline Privacy",
                "On-device analysis",
                Modifier.weight(1f),
                onLearn
            )
        }

        Text(
            "Think before you click. Protect your digital life.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun FeatureCard(
    emoji: String,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(emoji, style = MaterialTheme.typography.headlineMedium)

            Text(
                title,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall
            )

            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
            )
        }
    }
}

@Composable
fun ScanScreen(detector: HybridDetector) {
    var message by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<ScanResult?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Message Security Check",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Paste a suspicious SMS, WhatsApp message or other text below."
        )

        OutlinedTextField(
            value = message,
            onValueChange = {
                message = it
                result = null
            },
            modifier = Modifier.fillMaxWidth(),
            minLines = 5,
            shape = RoundedCornerShape(18.dp),
            label = { Text("Paste your message here") }
        )

        Button(
            onClick = {
                result = detector.analyze(message)
            },
            enabled = message.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Analyse Message")
        }

        OutlinedButton(
            onClick = {
                message = ""
                result = null
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Clear Message")
        }

        result?.let { scan ->
            HorizontalDivider()

            Text(
                "Analysis Result",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "${scan.score}/100",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text("Risk Level: ${scan.level}")
                    Text("Detection Engine: ${scan.engine}")

                    Text(
                        "Detection Reasons",
                        fontWeight = FontWeight.Bold
                    )

                    if (scan.reasons.isEmpty()) {
                        Text("No specific rule-based reasons were returned.")
                    } else {
                        scan.reasons.forEach {
                            Text("• $it")
                        }
                    }

                    if (scan.highlights.isNotEmpty()) {
                        Text(
                            "Suspicious Text Highlights",
                            fontWeight = FontWeight.Bold
                        )

                        scan.highlights.forEach {
                            val start = it.start.coerceIn(0, message.length)
                            val end = it.end.coerceIn(start, message.length)

                            Text(
                                "• ${message.substring(start, end)} — ${it.reason}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LearnScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Scam Awareness",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text("Learn to recognise common digital scams.")

        ScamInfoCard(
            "🔐 OTP Scams",
            "Never share your OTP with anyone, even if they claim to be bank officials."
        )

        ScamInfoCard(
            "🏦 KYC Scams",
            "Verify KYC requests through your bank's official website or app."
        )

        ScamInfoCard(
            "🎁 Lottery Scams",
            "Be cautious of unexpected prize claims or requests for processing fees."
        )

        ScamInfoCard(
            "🔗 Phishing Links",
            "Avoid clicking unknown links. Check website addresses carefully."
        )

        ScamInfoCard(
            "💳 UPI Scams",
            "Never enter your UPI PIN to receive money."
        )

        ScamInfoCard(
            "📦 Delivery Scams",
            "Verify unexpected delivery messages through the official courier service."
        )
    }
}

@Composable
fun ScamInfoCard(title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(
                description,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun SettingsScreen(
    selectedTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            "Personalise your ScamShield experience."
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Appearance",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Text("Choose how ScamShield looks on your device.")

                AppTheme.entries.forEach { theme ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selectedTheme == theme)
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedTheme == theme,
                            onClick = { onThemeChange(theme) }
                        )

                        Column {
                            Text(
                                when (theme) {
                                    AppTheme.LIGHT -> "☀️  Light Mode"
                                    AppTheme.DARK -> "🌙  Dark Mode"
                                    AppTheme.SYSTEM -> "📱  System Default"
                                },
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                when (theme) {
                                    AppTheme.LIGHT -> "Clean and bright appearance"
                                    AppTheme.DARK -> "Comfortable dark appearance"
                                    AppTheme.SYSTEM -> "Follow your phone settings"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    "Privacy & Security",
                    fontWeight = FontWeight.Bold
                )
                Text("ScamShield is designed for on-device message analysis.")
                Text("Your messages are not uploaded by this screen.")
            }
        }

        Text(
            "SCAMSHIELD • Digital Safety Companion",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
