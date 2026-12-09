package com.scamshield.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.scamshield.app.data.ScanEntity
import com.scamshield.app.data.toResult
import com.scamshield.app.ui.RiskBadge
import com.scamshield.app.ui.ScamTypeCard
import com.scamshield.app.ui.highlightedText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    scans: List<ScanEntity>,
    onOpen: (Long) -> Unit,
    onClearAll: () -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
    val shown = scans.filter { it.text.contains(query, ignoreCase = true) }
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("History", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search saved scans") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        if (shown.isEmpty()) {
            Text(
                if (scans.isEmpty()) "No scans yet. Scan a message and it will appear here."
                else "No scans match your search."
            )
        }

        LazyColumn(Modifier.weight(1f)) {
            items(shown, key = { it.id }) { scan ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onOpen(scan.id) }
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(
                            "${scan.level} · ${scan.score}/100",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(scan.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(
                            dateFormat.format(Date(scan.createdAt)),
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (scan.note.isNotBlank()) {
                            Text("Note: ${scan.note}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            if (scans.isNotEmpty()) {
                OutlinedButton(onClick = { confirmClear = true }) { Text("Clear all") }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Delete all scans?") },
            text = { Text("This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { onClearAll(); confirmClear = false }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ScanDetailScreen(
    scan: ScanEntity?,
    onSaveNote: (String) -> Unit,
    onDelete: () -> Unit,
    onBack: () -> Unit
) {
    if (scan == null) {
        PlaceholderScreen("Scan not found", onBack)
        return
    }

    val result = remember(scan.id) { scan.toResult() }
    var note by remember(scan.id) { mutableStateOf(scan.note) }
    var saved by remember(scan.id) { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Scan details", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))
        RiskBadge(result.level, result.score)
        Spacer(Modifier.height(12.dp))
        ScamTypeCard(result.scamType)

        Spacer(Modifier.height(16.dp))
        Text("Message", style = MaterialTheme.typography.titleMedium)
        Text(highlightedText(scan.text, result.highlights))

        Spacer(Modifier.height(16.dp))
        Text("Why it looks suspicious", style = MaterialTheme.typography.titleMedium)
        if (result.reasons.isEmpty()) Text("No suspicious patterns found.")
        else result.reasons.forEach { Text("• $it") }

        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = note,
            onValueChange = {
                if (it.length <= 200) {
                    note = it
                    saved = false
                }
            },
            label = { Text("Your note (optional)") },
            supportingText = { Text("${note.length}/200") },
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onSaveNote(note.trim()); saved = true }) { Text("Save note") }
            if (saved) Text("Saved", modifier = Modifier.padding(top = 12.dp))
        }

        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onBack) { Text("Back") }
            OutlinedButton(onClick = { confirmDelete = true }) { Text("Delete") }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete this scan?") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}