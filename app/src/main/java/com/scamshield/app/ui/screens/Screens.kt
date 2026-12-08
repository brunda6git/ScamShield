package com.scamshield.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.scamshield.app.detector.ScanResult
import com.scamshield.app.ui.RiskBadge
import com.scamshield.app.ui.highlightedText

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

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Result", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        RiskBadge(result.level, result.score)

        Spacer(Modifier.height(16.dp))
        Text("Your message", style = MaterialTheme.typography.titleMedium)
        Text(highlightedText(text, result.highlights))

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