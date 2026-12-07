package com.scamshield.app.detector

enum class RiskLevel { LOW, MEDIUM, HIGH }

data class Highlight(
    val start: Int,       // where the suspicious part begins in the text
    val end: Int,         // where it ends
    val reason: String,   // why it is suspicious
    val category: String  // type of trick, e.g. "OTP", "URGENCY", "LINK"
)

data class ScanResult(
    val score: Int,                 // 0 to 100
    val level: RiskLevel,
    val highlights: List<Highlight>,
    val reasons: List<String>,
    val engine: String              // "RULES", "ML" or "HYBRID"
)

interface ScamDetector {
    fun analyze(text: String): ScanResult
}