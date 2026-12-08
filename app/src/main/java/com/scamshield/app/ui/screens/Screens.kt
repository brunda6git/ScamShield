package com.scamshield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scamshield.app.detector.RiskLevel
import com.scamshield.app.detector.ScanResult

@Composable
fun HomeScreen(
    onScan: (String) -> Unit,
    onHistory: () -> Unit,
    onLearn: () -> Unit,
    onSettings: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("ScamShield", style = MaterialTheme.typography.headlineLarge)
        Text("Paste a suspicious message. Nothing leaves your phone.")
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                error = null
            },
            label = { Text("Suspicious message") },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        )
        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                if (text.isBlank()) {
                    error = "Please paste or type a message first"
                } else if (text.length < 5) {
                    error = "Message is too short to check"
                } else {
                    onScan(text)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Scan") }

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onHistory, modifier = Modifier.fillMaxWidth()) { Text("History") }
        OutlinedButton(onClick = onLearn, modifier = Modifier.fillMaxWidth()) { Text("Learn about scams") }
        OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth()) { Text("Settings") }
    }
}

@Composable
fun ResultScreen(text: String, result: ScanResult?, onBack: () -> Unit) {
    if (result == null) {
        PlaceholderScreen("No result yet", onBack)
        return
    }

    val badgeColor = when (result.level) {
        RiskLevel.HIGH -> Color(0xFFD32F2F)
        RiskLevel.MEDIUM -> Color(0xFFF57C00)
        RiskLevel.LOW -> Color(0xFF388E3C)
    }

    val highlighted = buildAnnotatedString {
        append(text)
        result.highlights.forEach {
            if (it.start >= 0 && it.end <= text.length && it.start < it.end) {
                addStyle(
                    SpanStyle(
                        background = Color(0xFFFFEB3B),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    ),
                    it.start,
                    it.end
                )
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Result", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        Surface(color = badgeColor, shape = MaterialTheme.shapes.medium) {
            Text(
                "${result.level} RISK  (${result.score}/100)",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(16.dp))
        Text("Your message", style = MaterialTheme.typography.titleMedium)
        Text(highlighted)

        Spacer(Modifier.height(16.dp))
        Text("Why it looks suspicious", style = MaterialTheme.typography.titleMedium)
        if (result.reasons.isEmpty()) {
            Text("No suspicious patterns found.")
        } else {
            result.reasons.forEach { Text("• $it") }
        }

        Spacer(Modifier.height(24.dp))
        Button(onClick = onBack) { Text("Back") }
    }
}

@Composable
fun PlaceholderScreen(title: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Coming soon")
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onBack) { Text("Back") }
    }
}