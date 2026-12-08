package com.scamshield.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.scamshield.app.detector.FakeDetector
import com.scamshield.app.detector.ScamDetector
import com.scamshield.app.detector.ScanResult

class ScanViewModel : ViewModel() {

    // Later we swap this for Varsha's real detector
    private val detector: ScamDetector = FakeDetector()

    var lastText by mutableStateOf("")
        private set

    var lastResult by mutableStateOf<ScanResult?>(null)
        private set

    fun scan(text: String) {
        lastText = text
        lastResult = detector.analyze(text)
    }
}