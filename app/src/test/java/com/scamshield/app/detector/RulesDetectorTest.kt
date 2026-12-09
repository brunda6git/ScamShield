package com.scamshield.app.detector

import org.junit.Assert.assertEquals
import org.junit.Test

class RulesDetectorTest {

    private val detector = RulesDetector()

    private fun check(message: String, level: RiskLevel, type: ScamType? = null) {
        val r = detector.analyze(message)
        assertEquals("Wrong level (score ${r.score}) for: $message", level, r.level)
        if (type != null) assertEquals("Wrong type for: $message", type, r.scamType)
    }

    @Test
    fun digitalArrestEnglish() = check(
        "This is CBI officer. A parcel in your name contains illegal drugs. You are under digital arrest. " +
                "Do not disconnect the call and do not tell anyone. Transfer Rs 50000 for verification.",
        RiskLevel.HIGH, ScamType.DIGITAL_ARREST
    )

    @Test
    fun digitalArrestHinglish() = check(
        "Aapke naam par ek parcel mila hai jisme drugs hain. Mumbai police aapko giraftar karegi. " +
                "Kisi ko mat batana aur video call par rahiye. Verification ke liye paise transfer karein.",
        RiskLevel.HIGH, ScamType.DIGITAL_ARREST
    )

    @Test
    fun partTimeTask() = check(
        "Part time job offer! Earn Rs 3000 to 5000 daily by simple tasks like liking YouTube videos. " +
                "No investment needed. Join our Telegram group now: t.me/earnfast",
        RiskLevel.HIGH, ScamType.TASK_INVESTMENT
    )

    @Test
    fun investmentGroup() = check(
        "Join our VIP stock group on WhatsApp. Guaranteed 30% returns in 7 days. Invest Rs 10000 today",
        RiskLevel.HIGH, ScamType.TASK_INVESTMENT
    )

    @Test
    fun fakeKyc() = check(
        "Dear SBI customer, your KYC is expired and your account will be blocked today. " +
                "Update now: http://sbi-kyc-update.xyz",
        RiskLevel.HIGH, ScamType.FAKE_KYC
    )

    @Test
    fun upiCollect() = check(
        "You have received a collect request of Rs 4999. Enter your UPI PIN to receive the money.",
        RiskLevel.HIGH, ScamType.UPI_SCAM
    )

    @Test
    fun courierCustoms() = check(
        "Your parcel is held at customs. Pay Rs 2000 clearance fee at http://track-parcel-india.top or it will be returned.",
        RiskLevel.HIGH, ScamType.COURIER_CUSTOMS
    )

    @Test
    fun lottery() = check(
        "Congratulations! You won Rs 25,00,000 in the KBC lucky draw. Call 9876543210 to claim your prize.",
        RiskLevel.HIGH, ScamType.LOTTERY_PRIZE
    )

    @Test
    fun apkMalware() = check(
        "PM Kisan yojana: download the app from http://pmkisan-yojana.top/pmkisan.apk and install to get Rs 6000",
        RiskLevel.HIGH, ScamType.APK_MALWARE
    )

    @Test
    fun billDisconnection() = check(
        "Dear customer, your electricity bill is pending. Power will be disconnected tonight at 9:30 PM. " +
                "Call 9812345678 immediately.",
        RiskLevel.HIGH, ScamType.BILL_DISCONNECTION
    )

    @Test
    fun otpTheft() = check(
        "Sir I am calling from bank. Please share OTP immediately to stop fraud",
        RiskLevel.HIGH, ScamType.OTP_THEFT
    )

    @Test
    fun hindiKyc() = check(
        "आपका बैंक खाता ब्लॉक हो जाएगा। तुरंत KYC अपडेट करें।",
        RiskLevel.HIGH, ScamType.FAKE_KYC
    )

    @Test
    fun kannadaKyc() = check(
        "ನಿಮ್ಮ ಬ್ಯಾಂಕ್ ಖಾತೆ ಬ್ಲಾಕ್ ಆಗುತ್ತದೆ. ತಕ್ಷಣ KYC ಅಪ್ಡೇಟ್ ಮಾಡಿ",
        RiskLevel.HIGH, ScamType.FAKE_KYC
    )

    // ---- Genuine messages must NOT be flagged ----

    @Test
    fun genuineBankOtp() = check(
        "123456 is your OTP for transaction of Rs 2500 at Amazon. Do not share this OTP with anyone. -HDFC Bank",
        RiskLevel.LOW
    )

    @Test
    fun normalChat() = check("Hello, are we meeting at 5 pm for lunch?", RiskLevel.LOW)

    @Test
    fun normalLink() = check("Check this video https://www.youtube.com/watch?v=abc", RiskLevel.LOW)
}