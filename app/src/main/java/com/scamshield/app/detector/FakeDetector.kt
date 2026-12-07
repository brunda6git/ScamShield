package com.scamshield.app.detector

// Temporary detector so the app can be built before the real one exists.
// Varsha's real detectors will replace this.
class FakeDetector : ScamDetector {

    private val tricks = mapOf(
        "otp" to "Asks for an OTP",
        "kyc" to "Fake KYC warning",
        "urgent" to "Creates urgency",
        "http" to "Contains a link",
        "lottery" to "Fake prize"
    )

    override fun analyze(text: String): ScanResult {
        val lower = text.lowercase()
        val highlights = mutableListOf<Highlight>()

        for ((word, reason) in tricks) {
            var index = lower.indexOf(word)
            while (index >= 0) {
                highlights.add(Highlight(index, index + word.length, reason, word.uppercase()))
                index = lower.indexOf(word, index + word.length)
            }
        }
        highlights.sortBy { it.start }

        val score = (highlights.size * 30).coerceAtMost(100)
        val level = when {
            score >= 60 -> RiskLevel.HIGH
            score >= 30 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }

        return ScanResult(
            score = score,
            level = level,
            highlights = highlights,
            reasons = highlights.map { it.reason }.distinct(),
            engine = "FAKE"
        )
    }
}