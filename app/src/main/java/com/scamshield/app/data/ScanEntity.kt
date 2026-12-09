package com.scamshield.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scans")
data class ScanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val score: Int,
    val level: String,
    val engine: String,
    val highlightsJson: String,
    val reasonsText: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val scamType: String = "NONE"
)