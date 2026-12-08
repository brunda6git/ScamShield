package com.scamshield.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.scamshield.app.detector.EngineType

private data class ScamType(
    val title: String,
    val how: String,
    val example: String,
    val tip: String
)

private val scamTypes = listOf(
    ScamType(
        "Fake KYC / bank block",
        "Pretends to be your bank and says your account will be blocked unless you update KYC right now.",
        "Dear customer, aapka account block ho jayega. KYC update karne ke liye abhi click karein: http://kyc-update-now.example",
        "Banks never ask you to update KYC through a link in an SMS. Visit the branch or the official app."
    ),
    ScamType(
        "OTP theft",
        "Asks you to share an OTP or PIN, claiming it is for a refund, delivery or verification.",
        "Your refund is ready. Share the OTP you just received to get your money.",
        "An OTP is only for you. No genuine company ever asks you to tell it to them."
    ),
    ScamType(
        "UPI refund or collect request",
        "Sends a payment request and says you must approve it to receive money.",
        "Aapka cashback aaya hai. Receive karne ke liye UPI PIN daalein.",
        "You never enter a UPI PIN to receive money. A PIN is only for sending."
    ),
    ScamType(
        "Lottery and prize",
        "Says you won a lottery, KBC prize or gift and asks for a fee to claim it.",
        "Congratulations! You won Rs 25,00,000. Pay Rs 5,000 processing fee to claim.",
        "You can't win a contest you never entered. Never pay to receive a prize."
    ),
    ScamType(
        "Courier and customs",
        "Claims your parcel is held or contains something illegal, then pressures you to pay or talk to an officer.",
        "Your parcel is stuck at customs. Pay Rs 2,000 now at http://track-parcel.example or it will be returned.",
        "Check parcel status only on the courier's official app or website."
    ),
    ScamType(
        "Fake job offers",
        "Offers easy work-from-home money, then asks for a registration or training fee.",
        "Earn Rs 5000 daily from home! Pay Rs 500 to register. Limited seats.",
        "Real employers do not charge you to hire you."
    ),
    ScamType(
        "Electricity or bill disconnection",
        "Threatens that your power or SIM will be cut tonight unless you call a number or pay.",
        "Your electricity will be disconnected tonight 9:30 PM. Call 98XXXXXXXX immediately.",
        "Check your bill on the official provider's app. Never call numbers from the message."
    )
)

@Composable
fun LearnScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Learn about scams", style = MaterialTheme.typography.headlineMedium)
        Text("Tap a card to see how the trick works.")
        Spacer(Modifier.height(8.dp))

        LazyColumn(Modifier.weight(1f)) {
            items(scamTypes, key = { it.title }) { scam ->
                var open by remember { mutableStateOf(false) }
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { open = !open }
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(scam.title, style = MaterialTheme.typography.titleMedium)
                        if (open) {
                            Spacer(Modifier.height(8.dp))
                            Text(scam.how)
                            Spacer(Modifier.height(8.dp))
                            Text("Example", style = MaterialTheme.typography.labelLarge)
                            Text("\"${scam.example}\"")
                            Spacer(Modifier.height(8.dp))
                            Text("How to stay safe", style = MaterialTheme.typography.labelLarge)
                            Text(scam.tip)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            "Lost money to a scam? Call 1930 (National Cyber Crime Helpline) or report at cybercrime.gov.in as soon as possible.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(8.dp))
        OutlinedButton(onClick = onBack) { Text("Back") }
    }
}

@Composable
fun SettingsScreen(
    engine: EngineType,
    alertsEnabled: Boolean,
    onEngineChange: (EngineType) -> Unit,
    onAlertsChange: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))
        Text("Detection engine", style = MaterialTheme.typography.titleMedium)
        EngineType.entries.forEach { option ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = option == engine,
                        onClick = { onEngineChange(option) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = option == engine, onClick = null)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(option.label, style = MaterialTheme.typography.titleSmall)
                    Text(option.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("High-risk alerts", style = MaterialTheme.typography.titleMedium)
                Text("Show a notification when a scanned message is high risk.", style = MaterialTheme.typography.bodySmall)
            }
            Switch(checked = alertsEnabled, onCheckedChange = onAlertsChange)
        }

        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth()) {
            Text("Clear scan history")
        }

        Spacer(Modifier.height(24.dp))
        Text("About", style = MaterialTheme.typography.titleMedium)
        Text("ScamShield 1.0. Everything is checked on your phone. No message is ever uploaded.")

        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onBack) { Text("Back") }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all scans?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { onClearHistory(); confirmClear = false }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}