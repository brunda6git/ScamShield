package com.scamshield.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scamshield.app.detector.Highlight
import com.scamshield.app.detector.RiskLevel
import com.scamshield.app.detector.ScamType

@Composable
fun RiskBadge(level: RiskLevel, score: Int) {
    val color = when (level) {
        RiskLevel.HIGH -> Color(0xFFD32F2F)
        RiskLevel.MEDIUM -> Color(0xFFF57C00)
        RiskLevel.LOW -> Color(0xFF388E3C)
    }
    Surface(color = color, shape = MaterialTheme.shapes.medium) {
        Text(
            "$level RISK  ($score/100)",
            color = Color.White,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun ScamTypeCard(type: ScamType) {
    if (type == ScamType.NONE) return
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(type.label, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(type.advice)
        }
    }
}

fun highlightedText(text: String, highlights: List<Highlight>): AnnotatedString =
    buildAnnotatedString {
        append(text)
        highlights.forEach {
            if (it.start >= 0 && it.end <= text.length && it.start < it.end) {
                addStyle(
                    SpanStyle(
                        background = Color(0xFFFFEB3B),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    ),
                    it.start,
                    it.end
                )
            }
        }
    }