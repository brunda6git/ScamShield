package com.scamshield.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private data class OnboardingPage(val title: String, val body: String)

private val onboardingPages = listOf(
    OnboardingPage(
        "Check any suspicious message",
        "Paste a message, share it from any app, or pick a screenshot. ScamShield tells you if it is Low, Medium or High risk."
    ),
    OnboardingPage(
        "See exactly why",
        "The tricky words and patterns are highlighted, so you learn to spot scams yourself, in English, Hindi and Hinglish."
    ),
    OnboardingPage(
        "Private by design",
        "Everything is checked on your phone. No message, link or screenshot is ever uploaded."
    )
)

@Composable
fun OnboardingScreen(onFinish: () -> Unit) {
    var page by remember { mutableStateOf(0) }
    val isLast = page == onboardingPages.lastIndex

    // Asks for notification permission (needed on Android 13 and above), then continues
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { onFinish() }

    Column(
        Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onFinish, modifier = Modifier.align(Alignment.End)) {
            Text("Skip")
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                onboardingPages[page].title,
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Text(
                onboardingPages[page].body,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                onboardingPages.indices.joinToString("  ") { if (it == page) "●" else "○" }
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (!isLast) {
                        page++
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        onFinish()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isLast) "Get started" else "Next") }
        }
    }
}