package com.scamshield.app.data

import com.scamshield.app.detector.Highlight
import com.scamshield.app.detector.RiskLevel
import com.scamshield.app.detector.ScamType
import com.scamshield.app.detector.ScanResult
import org.json.JSONArray
import org.json.JSONObject

fun ScanResult.toEntity(text: String): ScanEntity {
    val array = JSONArray()
    highlights.forEach {
        array.put(
            JSONObject()
                .put("start", it.start)
                .put("end", it.end)
                .put("reason", it.reason)
                .put("category", it.category)
        )
    }
    return ScanEntity(
        text = text,
        score = score,
        level = level.name,
        engine = engine,
        highlightsJson = array.toString(),
        reasonsText = reasons.joinToString("\n"),
        scamType = scamType.name
    )
}

fun ScanEntity.toResult(): ScanResult {
    val array = JSONArray(highlightsJson)
    val list = (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        Highlight(o.getInt("start"), o.getInt("end"), o.getString("reason"), o.getString("category"))
    }
    val type = try {
        ScamType.valueOf(scamType)
    } catch (e: IllegalArgumentException) {
        ScamType.NONE
    }
    return ScanResult(
        score = score,
        level = RiskLevel.valueOf(level),
        highlights = list,
        reasons = if (reasonsText.isBlank()) emptyList() else reasonsText.split("\n"),
        engine = engine,
        scamType = type
    )
}