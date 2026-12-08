package com.scamshield.app.detector

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// These tests run against EVERY engine, so they keep working when the real
// Rules, ML and Hybrid detectors replace FakeDetector.
class ScamDetectorContractTest {

    private val scamMessage =
        "Your KYC is pending. Share OTP urgent at http://bank-update.com or account blocked"
    private val hinglishScam = "Aapka account block ho jayega, abhi OTP bhejein"
    private val safeMessage = "Hello, are we meeting at 5 pm for lunch?"

    private fun allDetectors() = EngineType.entries.map { it to detectorFor(it) }

    @Test
    fun scoreIsAlwaysBetween0And100() {
        for ((engine, detector) in allDetectors()) {
            val result = detector.analyze(scamMessage)
            assertTrue("$engine score out of range: ${result.score}", result.score in 0..100)
        }
    }

    @Test
    fun highlightsStayInsideTheText() {
        for ((engine, detector) in allDetectors()) {
            val result = detector.analyze(scamMessage)
            for (h in result.highlights) {
                assertTrue("$engine bad highlight $h",
                    h.start >= 0 && h.end <= scamMessage.length && h.start < h.end)
            }
        }
    }

    @Test
    fun englishScamIsNotLowRisk() {
        for ((engine, detector) in allDetectors()) {
            assertNotEquals("$engine missed the scam", RiskLevel.LOW, detector.analyze(scamMessage).level)
        }
    }

    @Test
    fun hinglishScamIsNotLowRisk() {
        for ((engine, detector) in allDetectors()) {
            assertNotEquals("$engine missed the Hinglish scam", RiskLevel.LOW, detector.analyze(hinglishScam).level)
        }
    }

    @Test
    fun safeMessageIsLowRisk() {
        for ((engine, detector) in allDetectors()) {
            assertEquals("$engine false alarm", RiskLevel.LOW, detector.analyze(safeMessage).level)
        }
    }

    @Test
    fun emptyTextDoesNotCrash() {
        for ((_, detector) in allDetectors()) {
            detector.analyze("")
        }
    }
}