package com.scamshield.app.detector

internal object LinkAnalyzer {

    private val urlRegex = Regex("""(?:https?://|www\.)[^\s<>"']+""", RegexOption.IGNORE_CASE)
    private val shortRegex = Regex(
        """\b(?:bit\.ly|tinyurl\.com|t\.co|cutt\.ly|rb\.gy|is\.gd|shorturl\.at|ow\.ly|t\.me|wa\.me|telegram\.me)/[^\s<>"']*""",
        RegexOption.IGNORE_CASE
    )
    private val ipRegex = Regex("""^\d{1,3}(\.\d{1,3}){3}$""")

    private val shorteners = setOf(
        "bit.ly", "tinyurl.com", "t.co", "cutt.ly", "rb.gy", "is.gd", "shorturl.at", "ow.ly"
    )

    private val suspiciousEndings = listOf(
        ".xyz", ".top", ".click", ".icu", ".vip", ".cyou", ".buzz", ".live", ".site", ".online",
        ".shop", ".cfd", ".sbs", ".work", ".link", ".monster", ".rest", ".gq", ".tk", ".ml", ".cf"
    )

    private val baitWords = listOf(
        "kyc", "verify", "verification", "refund", "claim", "reward", "update", "secure",
        "login", "unlock", "bonus", "offer"
    )

    // brand name -> its real websites
    private val brands: Map<String, List<String>> = mapOf(
        "sbi" to listOf("sbi.co.in", "onlinesbi.sbi", "sbi.bank.in", "sbicard.com", "sbilife.co.in"),
        "hdfc" to listOf("hdfcbank.com", "hdfc.com", "hdfclife.com"),
        "icici" to listOf("icicibank.com", "icicilombard.com", "iciciprulife.com"),
        "axis" to listOf("axisbank.com"),
        "paytm" to listOf("paytm.com"),
        "phonepe" to listOf("phonepe.com"),
        "amazon" to listOf("amazon.in", "amazon.com", "amazon.co.in", "amazonaws.com"),
        "flipkart" to listOf("flipkart.com"),
        "jio" to listOf("jio.com", "jiopay.com"),
        "airtel" to listOf("airtel.in", "airtel.com"),
        "kotak" to listOf("kotak.com"),
        "pnb" to listOf("pnbindia.in"),
        "bescom" to listOf("bescom.co.in", "bescom.org"),
        "irctc" to listOf("irctc.co.in")
    )

    private fun hostOf(url: String): String {
        var s = url.lowercase()
        s = s.substringAfter("://", s)
        s = s.substringBefore('/').substringBefore('?').substringBefore('#')
        s = s.substringAfterLast('@')
        s = s.substringBefore(':')
        return s.removePrefix("www.")
    }

    private fun isTrusted(host: String) =
        host.endsWith(".gov.in") || host.endsWith(".nic.in") || host == "gov.in"

    private fun lookalikeOf(host: String): String? {
        val labels = host.split('.', '-')
        for ((token, official) in brands) {
            val appears = if (token.length <= 4) token in labels else host.contains(token)
            if (!appears) continue
            val isOfficial = official.any { host == it || host.endsWith(".$it") }
            if (!isOfficial) return token.uppercase()
        }
        return null
    }

    fun analyze(text: String): List<Hit> {
        val hits = mutableListOf<Hit>()
        val usedRanges = mutableListOf<IntRange>()

        fun handle(start: Int, raw: String) {
            val end = start + raw.length
            val host = hostOf(raw)
            if (host.isEmpty() || isTrusted(host)) return

            hits.add(Hit("link", Cat.LINK, 10, start, end, "Contains a link, so check where it really leads"))
            if (ipRegex.matches(host)) {
                hits.add(Hit("link", Cat.LINK, 25, start, end, "The link uses a raw IP address instead of a website name"))
            }
            if (host in shorteners) {
                hits.add(Hit("link", Cat.LINK, 15, start, end, "A shortened link hides the real website"))
            }
            lookalikeOf(host)?.let { brand ->
                hits.add(Hit("link", Cat.LINK, 30, start, end, "The link imitates $brand but is not its real website"))
            }
            if (suspiciousEndings.any { host.endsWith(it) }) {
                hits.add(Hit("link", Cat.LINK, 15, start, end, "The link ends in an unusual web address type"))
            }
            if (host.count { it == '-' } >= 2) {
                hits.add(Hit("link", Cat.LINK, 10, start, end, "The web address is stuffed with hyphens"))
            }
            if (host.contains("xn--")) {
                hits.add(Hit("link", Cat.LINK, 20, start, end, "The web address uses look-alike characters"))
            }
            if (baitWords.any { host.contains(it) }) {
                hits.add(Hit("link", Cat.LINK, 15, start, end, "The web address contains bait words like kyc, verify or refund"))
            }
        }

        for (m in urlRegex.findAll(text)) {
            val raw = m.value.trimEnd('.', ',', ';', ':', '!', '?', ')', ']')
            if (raw.isEmpty()) continue
            usedRanges.add(m.range.first until m.range.first + raw.length)
            handle(m.range.first, raw)
        }
        for (m in shortRegex.findAll(text)) {
            val raw = m.value.trimEnd('.', ',', ';', ':', '!', '?', ')', ']')
            if (raw.isEmpty()) continue
            val overlaps = usedRanges.any { m.range.first in it }
            if (!overlaps) handle(m.range.first, raw)
        }
        return hits
    }
}