package com.scamshield.app.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.scamshield.app.data.OcrReader
import com.scamshield.app.detector.ScanResult
import com.scamshield.app.ui.RiskBadge
import com.scamshield.app.ui.highlightedText
import androidx.compose.runtime.saveable.rememberSaveable
import com.scamshield.app.ui.ScamTypeCard

@Composable
fun HomeScreen(
    onScan: (String) -> Unit,
    onHistory: () -> Unit,
    onLearn: () -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    var text by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var reading by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            reading = true
            OcrReader.read(
                context,
                uri,
                onResult = { found ->
                    reading = false
                    if (found.isBlank()) {
                        error = "No text found in that image"
                    } else {
                        text = found.trim()
                        error = null
                    }
                },
                onError = { message ->
                    reading = false
                    error = message
                }
            )
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("ScamShield", style = MaterialTheme.typography.headlineLarge)
        Text("Paste or share a suspicious message. Nothing leaves your phone.")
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
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val pasted = clipboard.primaryClip
                        ?.takeIf { it.itemCount > 0 }
                        ?.getItemAt(0)
                        ?.coerceToText(context)
                        ?.toString()
                    if (pasted.isNullOrBlank()) {
                        error = "Clipboard is empty"
                    } else {
                        text = pasted
                        error = null
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text("Paste") }

            OutlinedButton(
                onClick = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !reading,
                modifier = Modifier.weight(1f)
            ) { Text("Screenshot") }
        }

        if (reading) {
            Spacer(Modifier.height(8.dp))
            Text("Reading text from the image...")
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                when {
                    text.isBlank() -> error = "Please paste or type a message first"
                    text.length < 5 -> error = "Message is too short to check"
                    text.length > 2000 -> error = "Message is too long (maximum 2000 characters)"
                    else -> onScan(text)
                }
            },
            enabled = !reading,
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
        Spacer(Modifier.height(12.dp))
        ScamTypeCard(result.scamType)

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