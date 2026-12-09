package com.scamshield.app.detector

internal enum class Cat {
    AUTHORITY, LEGAL, THREAT, URGENCY, SECRECY, CREDENTIAL, ASK, MONEY, GREED,
    PRIZE, CHANNEL, PARCEL, BILL, BANK, KYC, UPI, APK, LINK, CALLME, SAFE
}

internal data class Signal(
    val id: String,
    val cat: Cat,
    val weight: Int,
    val reason: String,
    val regex: Regex
)

internal data class Combo(
    val type: ScamType,
    val needAll: Set<Cat>,
    val needOne: Set<Cat>,
    val bonus: Int,
    val reason: String
)

internal data class Hit(
    val id: String,
    val cat: Cat,
    val weight: Int,
    val start: Int,
    val end: Int,
    val reason: String
)

// For English / Hinglish words: matches whole words only
private fun latin(vararg parts: String) =
    Regex("\\b(?:" + parts.joinToString("|") + ")(?!\\w)", RegexOption.IGNORE_CASE)

// For Hindi / Kannada and other scripts: plain matching
private fun plain(vararg parts: String) =
    Regex(parts.joinToString("|"), RegexOption.IGNORE_CASE)

internal object RuleData {

    val signals: List<Signal> = listOf(

        // ===== Who is pretending to contact you =====
        Signal("authority", Cat.AUTHORITY, 20,
            "Claims to be police, CBI, customs or another authority",
            latin("cbi", """enforcement\s+directorate""", "police", """cyber\s*crime""", "trai",
                "customs", "narcotics", "ncb", """income\s*tax""", """supreme\s+court""",
                """high\s+court""", "rbi", """reserve\s+bank""", """crime\s*branch""",
                "inspector", "officer", "interpol")),
        Signal("authority_native", Cat.AUTHORITY, 20,
            "Claims to be police, CBI, customs or another authority",
            plain("पुलिस", "सीबीआई", "कस्टम", "साइबर", "ಪೊಲೀಸ್", "ಸಿಬಿಐ", "ಕಸ್ಟಮ್ಸ್", "ಸೈಬರ್")),

        // ===== Crime and arrest talk =====
        Signal("digital_arrest", Cat.LEGAL, 45,
            "Mentions a digital arrest, which does not exist in Indian law",
            plain("""digital\s*arrest""", """डिजिटल\s*अरेस्ट""", """ಡಿಜಿಟಲ್\s*ಅರೆಸ್ಟ್""")),
        Signal("legal_words", Cat.LEGAL, 25,
            "Mentions arrest, warrants or criminal cases",
            latin("""arrest(?:ed)?""", "warrant", "fir", """case\s+(?:has\s+been\s+)?registered""",
                """money\s*laundering""", """illegal\s+(?:items?|goods|activity|transaction)""",
                "drugs?", """court\s+order""", """criminal\s+case""", """sim\s+(?:card\s+)?misuse""",
                """aadhaar\s+(?:is\s+)?misused""", """gir[a]?ft[a]{1,2}r\w*""")),
        Signal("legal_native", Cat.LEGAL, 25,
            "Mentions arrest, warrants or criminal cases",
            plain("गिरफ्तार", "वारंट", "ಬಂಧನ", "ಬಂಧಿಸ")),

        // ===== Threats =====
        Signal("threat", Cat.THREAT, 20,
            "Threatens to block, suspend or cut off something",
            latin("blocked", """block\s+ho\s+\w+""", """band\s+ho\s+\w+""", "suspended", "deactivated",
                "disconnected", "terminated", "frozen", "seized", """legal\s+action""", "penalty")),
        Signal("threat_native", Cat.THREAT, 20,
            "Threatens to block, suspend or cut off something",
            plain("ब्लॉक", """बंद\s+हो""", "ಬ್ಲಾಕ್")),

        // ===== Urgency =====
        Signal("urgency", Cat.URGENCY, 10,
            "Creates urgency to make you act without thinking",
            latin("""urgent\w*""", "immediately", """right\s+now""", "asap", "today", "tonight",
                """within\s+\d+\s*(?:hours?|hrs?)""", """last\s+(?:chance|day|warning|reminder)""",
                "abhi", "turant", "jaldi", "fauran", """aaj\s+hi""")),
        Signal("urgency_native", Cat.URGENCY, 10,
            "Creates urgency to make you act without thinking",
            plain("तुरंत", "अभी", "जल्दी", "ತಕ್ಷಣ", "ಈಗಲೇ", "ಇಂದೇ")),

        // ===== Secrecy and isolation =====
        Signal("secrecy", Cat.SECRECY, 25,
            "Tells you to keep it secret or stay on the call",
            latin("""(?:do\s*not|don.?t|never)\s+(?:tell|inform|disclose\s+this\s+to)\s+(?:anyone|anybody|your\s+family|family)""",
                """keep\s+(?:this\s+)?(?:confidential|secret)""",
                """(?:do\s*not|don.?t)\s+(?:disconnect|cut|end)\s+(?:the\s+)?(?:call|video\s*call)""",
                """stay\s+on\s+(?:the\s+)?(?:call|line|video)""",
                """kisi\s+ko\s+(?:mat|na)\s+bata\w*""", """call\s+(?:mat|na)\s+k[aā]t\w*""",
                """video\s*call\s+(?:par|pe|on)\s+rah\w*""")),
        Signal("secrecy_native", Cat.SECRECY, 25,
            "Tells you to keep it secret or stay on the call",
            plain("किसी को न बताएं", "किसी को मत बताना", "कॉल न काटें", "ಯಾರಿಗೂ ಹೇಳಬೇಡಿ", "ಕಾಲ್ ಕಟ್ ಮಾಡಬೇಡಿ")),

        // ===== Codes and personal details =====
        Signal("otp_mention", Cat.CREDENTIAL, 10,
            "Mentions an OTP or verification code",
            latin("""o[\s.\-_*]{0,2}t[\s.\-_*]{0,2}p""", """one\s*time\s*password""", """verification\s*code""")),
        Signal("otp_native", Cat.CREDENTIAL, 10,
            "Mentions an OTP or verification code",
            plain("ओटीपी", "ಒಟಿಪಿ")),
        Signal("sensitive_info", Cat.CREDENTIAL, 15,
            "Asks about sensitive details like PIN, CVV or Aadhaar",
            latin("""upi\s*pin""", """atm\s*pin""", "cvv", """card\s*number""", """net\s*banking\s+password""",
                "aadhaar", "aadhar", """pan\s+(?:card|number)""")),
        Signal("otp_ask", Cat.ASK, 30,
            "Asks you to hand over an OTP, PIN or password",
            latin("""(?:share|send|tell|give|forward|provide|read\s+out|bhej\w*|bata\w*|batao)\s+(?:me\s+|us\s+|your\s+|the\s+|this\s+|that\s+|ur\s+)?(?:otp|o\s?t\s?p|pin|cvv|password|upi\s*pin|card\s*number|aadhaar|aadhar)""",
                """(?:otp|pin|cvv|password)\s+(?:bhej\w*|batao|bata\w*|share\s+kar\w*|de[nd]\w*|dijiye)""")),

        // ===== Money demands =====
        Signal("money", Cat.MONEY, 15,
            "Asks you to pay or transfer money",
            latin("""transfer\s+(?:rs\.?|₹|inr|the|your|money|amount|funds)""",
                """(?:pay|send|deposit|invest)\s+(?:rs\.?|₹|inr)\s*\d[\d,]*""",
                """processing\s*fee""", """registration\s*fee""", """security\s*deposit""",
                """(?:clearance|customs|delivery|refund|release|verification)\s*(?:fee|charges?|amount)""",
                "refundable", """pay\s+(?:a\s+)?(?:small\s+)?(?:fee|amount|charges?)""",
                """paise\s+(?:bhej\w*|transfer\w*)""", """(?:deposit|invest)\s+(?:money|amount|funds)""")),
        Signal("money_native", Cat.MONEY, 15,
            "Asks you to pay or transfer money",
            plain("पैसे भेज", "पैसे ट्रांसफर", "ಹಣ ಕಳುಹಿಸ", "ಹಣ ವರ್ಗಾ", "ಹಣ ಪಾವತಿ")),

        // ===== Easy money, tasks and investments =====
        Signal("greed_strong", Cat.GREED, 25,
            "Promises easy or guaranteed earnings",
            latin("""earn\s+(?:up\s+to\s+)?(?:rs\.?\s*|₹\s*|inr\s*)?\d[\d,]*""",
                """earn\s+(?:money|daily|from\s+home|online)""",
                """(?:daily|per\s+day|everyday|weekly)\s+(?:income|earning|earnings|salary|payout|profit)""",
                """simple\s+tasks?""", """(?:like|subscribe|rate|review)\s+(?:youtube|videos?|hotels?|products?|google\s+maps)""",
                """guaranteed\s+(?:\d+%?\s+)?(?:returns?|profit|income)""",
                """double\s+(?:your\s+)?(?:money|investment)""", """sure\s*shot""", "usdt",
                """crypto\s*(?:trading|investment)""", """ghar\s+baithe\s+\w+""", "kamayein", "kamao")),
        Signal("greed_daily_rupees", Cat.GREED, 25,
            "Promises a fixed daily income",
            plain("""(?:rs\.?|₹|inr)\s*[\d,]+(?:\s*(?:-|to)\s*[\d,]+)?\s*(?:per\s+day|daily|a\s+day|/\s*day)""")),
        Signal("greed_medium", Cat.GREED, 20,
            "Mentions work-from-home, part-time or high-return offers",
            latin("""work\s+from\s+home""", """part[\s-]*time""", """investment\s+(?:plan|opportunity)""",
                """(?:high|huge|assured)\s+returns?""")),
        Signal("greed_native", Cat.GREED, 20,
            "Mentions work-from-home, part-time or high-return offers",
            plain("घर बैठे", "रोज़ कमाएं", "रोज कमाएं", "पार्ट टाइम", "ಮನೆಯಿಂದ ಕೆಲಸ", "ಪಾರ್ಟ್ ಟೈಮ್", "ಗಳಿಸಿ")),
        Signal("greed_weak", Cat.GREED, 10,
            "Mentions commission or earnings",
            latin("commission")),

        // ===== Prizes =====
        Signal("prize_strong", Cat.PRIZE, 25,
            "Claims you won a lottery, prize or reward",
            latin("lottery", """lucky\s+draw""", """you\s+(?:have\s+)?won""",
                """(?:you\s+are|you.re)\s+(?:the\s+)?(?:a\s+)?winner""", "kbc", "jackpot",
                """free\s+(?:gift|iphone|recharge)""", """gift\s*card""", "inaam")),
        Signal("prize_native", Cat.PRIZE, 25,
            "Claims you won a lottery, prize or reward",
            plain("लॉटरी", "इनाम", "ಲಾಟರಿ", "ಬಹುಮಾನ", "ಗೆದ್ದಿದ್ದೀರಿ")),
        Signal("prize_weak", Cat.PRIZE, 10,
            "Uses a congratulations or reward hook",
            latin("congratulations", "prize", """cashback\s+(?:of|worth)""", """reward\s+points?""", "winner")),

        // ===== Parcels and bills =====
        Signal("parcel", Cat.PARCEL, 15,
            "Talks about a parcel, courier or customs hold",
            latin("parcel", "courier", "shipment", "package", "consignment", "fedex", "dhl",
                """blue\s*dart""", """india\s+post""")),
        Signal("parcel_native", Cat.PARCEL, 15,
            "Talks about a parcel, courier or customs hold",
            plain("पार्सल", "ಪಾರ್ಸೆಲ್")),
        Signal("bill", Cat.BILL, 15,
            "Talks about an unpaid bill or a power or service cut",
            latin("electricity", """power\s+(?:cut|supply)""", "bescom", "bijli",
                """(?:bill|payment)\s+(?:is\s+)?(?:pending|overdue|unpaid)""",
                """gas\s+(?:bill|connection)""")),
        Signal("bill_native", Cat.BILL, 15,
            "Talks about an unpaid bill or a power or service cut",
            plain("बिजली", "ವಿದ್ಯುತ್")),

        // ===== Banks, KYC and UPI =====
        Signal("bank_named", Cat.BANK, 10,
            "Mentions a bank or payment app",
            latin("sbi", """state\s+bank""", "hdfc", "icici", "axis", "kotak", "pnb", "canara",
                """bank\s+of\s+baroda""", """union\s+bank""", "idfc", "indusind", "paytm", "phonepe",
                "gpay", """google\s*pay""", "bhim", """amazon\s+pay""", "npci", "epfo")),
        Signal("bank_generic", Cat.BANK, 5,
            "Mentions a bank account",
            latin("bank", "account", """a/c""")),
        Signal("bank_native", Cat.BANK, 5,
            "Mentions a bank account",
            plain("बैंक", "खाता", "ಬ್ಯಾಂಕ್", "ಖಾತೆ")),
        Signal("kyc", Cat.KYC, 20,
            "Mentions a KYC, PAN or Aadhaar update",
            latin("""k[\s.\-]?y[\s.\-]?c""", """pan\s+(?:card\s+)?(?:update|verification|link\w*)""",
                """aadhaar\s+(?:update|verification)""")),
        Signal("kyc_native", Cat.KYC, 20,
            "Mentions a KYC, PAN or Aadhaar update",
            plain("केवाईसी", "ಕೆವೈಸಿ")),
        Signal("upi_phrases", Cat.UPI, 25,
            "Talks about collect requests, QR codes or UPI approvals",
            latin("""collect\s+request""", """payment\s+request""", """money\s+request""",
                """scan\s+(?:the\s+|this\s+)?qr(?:\s*code)?""", """approve\s+(?:the\s+|this\s+)?(?:request|collect)""",
                """(?:enter|put|type)\s+(?:your\s+)?(?:upi\s+)?pin\s+to\s+(?:receive|get|claim)""",
                """receive\s+(?:money|payment|refund|cashback)""")),
        Signal("upi_vpa", Cat.UPI, 15,
            "Contains a UPI ID",
            plain("""[a-z0-9.\-_]{2,}@(?:ybl|okaxis|okhdfcbank|oksbi|okicici|paytm|ibl|axl|apl)(?![.\w])""")),

        // ===== Malicious apps =====
        Signal("apk_file", Cat.APK, 45,
            "Links to an .apk file, a common way to deliver malware",
            plain("""[\w\-./%]+\.apk(?!\w)""")),
        Signal("apk_word", Cat.APK, 35,
            "Asks you to install an app outside Google Play",
            latin("apk", """(?:install|download)\s+(?:this\s+|the\s+)?(?:pm[\s-]*kisan|rto|e-?challan|challan|kyc|sbi|bank|aadhaar|electricity|bill)\s*(?:app|apk)""")),

        // ===== Moving you to another app, or to a phone call =====
        Signal("telegram", Cat.CHANNEL, 20,
            "Pushes you to Telegram, where most of these scams run",
            latin("telegram", """t\.me""", """telegram\.me""")),
        Signal("join_group", Cat.CHANNEL, 15,
            "Pushes you to join a group or chat",
            latin("""wa\.me""", """whatsapp\s+(?:group|number|me)""",
                """join\s+(?:our\s+|the\s+|my\s+)?(?:[\w-]+\s+){0,3}?(?:group|channel)""",
                """contact\s+(?:me\s+)?(?:on|at|via)\s+(?:whatsapp|telegram)""", """dm\s+me""")),
        Signal("whatsapp", Cat.CHANNEL, 10,
            "Mentions WhatsApp",
            latin("whatsapp")),
        Signal("call_number", Cat.CALLME, 20,
            "Asks you to call or message a mobile number",
            plain("""(?:call|contact|whatsapp|dial|reach|संपर्क|कॉल|ಕರೆ)[^.\n]{0,30}?(?:\+?91[\s-]?)?[6-9]\d{4}[\s-]?\d{5}""")),

        // ===== Signs of a genuine message (these LOWER the score) =====
        Signal("safe_warning", Cat.SAFE, -35,
            "Genuine-style warning not to share codes",
            latin("""(?:do\s*not|don.?t|never)\s+share\s+(?:this\s+|your\s+|the\s+)?(?:otp|pin|password|cvv|code)(?:\s+with\s+anyone)?""",
                """never\s+ask\s+for\s+(?:your\s+)?(?:otp|pin|password)""", """bank\s+(?:will\s+)?never\s+ask""",
                """beware\s+of\s+fraud""", """if\s+(?:this\s+)?wasn.?t\s+you""")),
        Signal("safe_otp_delivery", Cat.SAFE, -25,
            "Looks like a normal OTP delivery message",
            plain("""\b\d{4,8}\b\s+is\s+(?:your|the)\s+(?:otp|one\s*time\s*password|verification\s*code|login\s*code)""",
                """(?:otp|code)\s+(?:is|for)\s+\d{4,8}\b"""))
    )

    // When several signal types appear together, the pattern is stronger than any single word.
    val combos: List<Combo> = listOf(
        Combo(ScamType.DIGITAL_ARREST, setOf(Cat.AUTHORITY, Cat.LEGAL),
            setOf(Cat.SECRECY, Cat.MONEY, Cat.PARCEL, Cat.CALLME), 45,
            "A fake officer, a crime story and pressure to pay or stay silent: the classic digital arrest pattern"),
        Combo(ScamType.DIGITAL_ARREST, setOf(Cat.LEGAL, Cat.SECRECY), emptySet(), 35,
            "A crime threat plus a demand for secrecy is typical of digital arrest scams"),
        Combo(ScamType.TASK_INVESTMENT, setOf(Cat.GREED), setOf(Cat.CHANNEL, Cat.MONEY, Cat.LINK), 35,
            "Easy money plus a group to join or money to pay: typical of task and investment scams"),
        Combo(ScamType.FAKE_KYC, setOf(Cat.KYC), setOf(Cat.THREAT, Cat.URGENCY, Cat.LINK, Cat.APK), 40,
            "A KYC update demand with a threat or link. Banks never do this over SMS"),
        Combo(ScamType.FAKE_KYC, setOf(Cat.BANK, Cat.THREAT), setOf(Cat.LINK, Cat.CALLME, Cat.CREDENTIAL, Cat.ASK, Cat.APK), 40,
            "A bank-style threat with a link, number or code request"),
        Combo(ScamType.UPI_SCAM, setOf(Cat.UPI), setOf(Cat.CREDENTIAL, Cat.ASK, Cat.MONEY), 35,
            "A UPI request combined with a PIN or payment demand"),
        Combo(ScamType.COURIER_CUSTOMS, setOf(Cat.PARCEL), setOf(Cat.MONEY, Cat.AUTHORITY, Cat.THREAT, Cat.LINK), 35,
            "A held parcel combined with fees, threats or a link"),
        Combo(ScamType.LOTTERY_PRIZE, setOf(Cat.PRIZE), setOf(Cat.MONEY, Cat.LINK, Cat.ASK, Cat.CALLME), 35,
            "A prize claim combined with a fee, link or number to contact"),
        Combo(ScamType.APK_MALWARE, setOf(Cat.APK), setOf(Cat.LINK, Cat.KYC, Cat.BANK, Cat.THREAT, Cat.URGENCY), 40,
            "An app file pushed with a link or bank-style pressure"),
        Combo(ScamType.APK_MALWARE, setOf(Cat.APK), emptySet(), 25,
            "Apps sent outside Google Play can read your SMS and steal money"),
        Combo(ScamType.BILL_DISCONNECTION, setOf(Cat.BILL, Cat.THREAT), setOf(Cat.CALLME, Cat.LINK, Cat.URGENCY), 35,
            "A bill or disconnection threat with urgency or a number to call"),
        Combo(ScamType.OTP_THEFT, setOf(Cat.ASK), setOf(Cat.URGENCY, Cat.THREAT, Cat.PRIZE, Cat.MONEY, Cat.LINK), 30,
            "A request for a code or PIN combined with pressure")
    )
}