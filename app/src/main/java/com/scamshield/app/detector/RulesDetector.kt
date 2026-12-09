package com.scamshield.app.detector

class RulesDetector : ScamDetector {

    override fun analyze(text: String): ScanResult {
        if (text.isBlank()) {
            return ScanResult(0, RiskLevel.LOW, emptyList(), emptyList(), "RULES")
        }

        // 1. Find every signal in the text
        val hits = mutableListOf<Hit>()
        for (signal in RuleData.signals) {
            for (m in signal.regex.findAll(text)) {
                hits.add(Hit(signal.id, signal.cat, signal.weight, m.range.first, m.range.last + 1, signal.reason))
            }
        }
        hits.addAll(LinkAnalyzer.analyze(text))

        // 2. Count only the strongest hit per category, so repeating a word adds nothing
        val positive = hits.filter { it.weight > 0 }
        val strongest = positive.groupBy { it.cat }.mapValues { entry -> entry.value.maxBy { it.weight } }
        val present = strongest.keys

        // 3. Find the strongest scam pattern made of several signal types together
        val combo = RuleData.combos
            .filter { c -> present.containsAll(c.needAll) && (c.needOne.isEmpty() || c.needOne.any { it in present }) }
            .maxByOrNull { it.bonus }

        // 4. Signs of a genuine message lower the score
        val safeAdjust = hits.filter { it.weight < 0 }
            .groupBy { it.id }
            .values
            .sumOf { group -> group.minOf { it.weight } }
            .coerceAtLeast(-60)

        val raw = strongest.values.sumOf { it.weight } + (combo?.bonus ?: 0) + safeAdjust
        val score = raw.coerceIn(0, 100)
        val level = when {
            score >= 60 -> RiskLevel.HIGH
            score >= 30 -> RiskLevel.MEDIUM
            else -> RiskLevel.LOW
        }
        val type = when {
            level == RiskLevel.LOW -> ScamType.NONE
            combo != null -> combo.type
            else -> ScamType.OTHER_SUSPICIOUS
        }

        // 5. Highlights: the exact words, without overlaps
        val highlights = mutableListOf<Highlight>()
        var lastEnd = 0
        positive.filter { it.weight >= 10 }
            .sortedWith(compareBy<Hit>({ it.start }, { -(it.end - it.start) }, { -it.weight }))
            .forEach { h ->
                if (h.start >= lastEnd) {
                    highlights.add(Highlight(h.start, h.end, h.reason, h.cat.name))
                    lastEnd = h.end
                }
            }

        // 6. Reasons, strongest first
        val reasons = mutableListOf<String>()
        if (level != RiskLevel.LOW) combo?.let { reasons.add(it.reason) }
        strongest.values
            .filter { it.cat != Cat.LINK && it.weight >= 10 }
            .sortedByDescending { it.weight }
            .forEach { reasons.add(it.reason) }
        positive.filter { it.cat == Cat.LINK }
            .sortedByDescending { it.weight }
            .forEach { reasons.add(it.reason) }

        return ScanResult(
            score = score,
            level = level,
            highlights = highlights,
            reasons = reasons.distinct().take(8),
            engine = "RULES",
            scamType = type
        )
    }
}