package com.scamshield.app.detector

enum class RiskLevel { LOW, MEDIUM, HIGH }

data class Highlight(
    val start: Int,
    val end: Int,
    val reason: String,
    val category: String
)

data class ScanResult(
    val score: Int,
    val level: RiskLevel,
    val highlights: List<Highlight>,
    val reasons: List<String>,
    val engine: String,
    val scamType: ScamType = ScamType.NONE
)

interface ScamDetector {
    fun analyze(text: String): ScanResult
}