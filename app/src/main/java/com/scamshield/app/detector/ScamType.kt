package com.scamshield.app.detector

enum class ScamType(val label: String, val advice: String) {
    NONE(
        "No scam pattern found",
        "Stay careful anyway. If you are unsure, do not click links or share any codes."
    ),
    DIGITAL_ARREST(
        "Digital arrest scam",
        "No police officer, CBI or court arrests anyone over a call or video call, and none asks for money to verify you. Disconnect, do not transfer anything, and call 1930."
    ),
    TASK_INVESTMENT(
        "Part-time task or investment scam",
        "Real jobs never ask you to deposit money to earn. These scams pay small amounts first, then ask for bigger deposits. Leave the Telegram or WhatsApp group and do not pay."
    ),
    FAKE_KYC(
        "Fake KYC or bank alert",
        "Banks never ask you to update KYC through a link or app sent by SMS. Do not click. Open your bank's official app or visit the branch."
    ),
    UPI_SCAM(
        "UPI collect or refund scam",
        "You never enter a UPI PIN to receive money. A PIN or an approval is only used to send money. Decline the request."
    ),
    COURIER_CUSTOMS(
        "Courier or customs scam",
        "Do not pay fees or call numbers from the message. Check the parcel only on the courier's official app or website."
    ),
    LOTTERY_PRIZE(
        "Lottery or prize scam",
        "You cannot win a contest you did not enter, and real prizes never need a fee. Ignore and delete."
    ),
    APK_MALWARE(
        "Malicious app (APK) scam",
        "Do not install apps sent through links or chats. Install apps only from Google Play. Such apps can read your SMS and empty your account."
    ),
    BILL_DISCONNECTION(
        "Bill or service disconnection scam",
        "Check your bill only in the official app or website. Never call the number in the message."
    ),
    OTP_THEFT(
        "OTP or PIN theft",
        "Never share an OTP, PIN or password with anyone, even someone who says they are from your bank."
    ),
    OTHER_SUSPICIOUS(
        "Suspicious message",
        "Several warning signs were found. Do not click links or reply, and verify through an official channel."
    )
}