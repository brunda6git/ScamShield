package com.scamshield.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scamshield.app.data.AppDatabase
import com.scamshield.app.data.ScanEntity
import com.scamshield.app.data.SettingsStore
import com.scamshield.app.data.toEntity
import com.scamshield.app.detector.EngineType
import com.scamshield.app.detector.RiskLevel
import com.scamshield.app.detector.ScanResult
import com.scamshield.app.detector.detectorFor
import com.scamshield.app.notifications.Notifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScanViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = AppDatabase.get(app).scanDao()
    private val settings = SettingsStore(app)

    var engine by mutableStateOf(settings.engine)
        private set

    var alertsEnabled by mutableStateOf(settings.alertsEnabled)
        private set

    var onboardingDone by mutableStateOf(settings.onboardingDone)
        private set

    var lastText by mutableStateOf("")
        private set

    var lastResult by mutableStateOf<ScanResult?>(null)
        private set

    val history = dao.getAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList<ScanEntity>())

    fun scan(text: String) {
        val result = detectorFor(engine).analyze(text)
        lastText = text
        lastResult = result
        viewModelScope.launch { dao.insert(result.toEntity(text)) }

        if (alertsEnabled && result.level == RiskLevel.HIGH) {
            Notifier.showHighRisk(getApplication(), result.score)
        }
    }

    fun scanById(id: Long): Flow<ScanEntity?> = dao.getById(id)

    fun updateNote(id: Long, note: String) {
        viewModelScope.launch { dao.updateNote(id, note) }
    }

    fun delete(id: Long) {
        viewModelScope.launch { dao.delete(id) }
    }

    fun clearAll() {
        viewModelScope.launch { dao.deleteAll() }
    }

    fun changeEngine(value: EngineType) {
        engine = value
        settings.engine = value
    }

    fun setAlerts(value: Boolean) {
        alertsEnabled = value
        settings.alertsEnabled = value
    }

    fun finishOnboarding() {
        onboardingDone = true
        settings.onboardingDone = true
    }
}