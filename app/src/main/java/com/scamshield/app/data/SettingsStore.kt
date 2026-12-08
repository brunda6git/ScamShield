package com.scamshield.app.data

import android.content.Context
import com.scamshield.app.detector.EngineType

class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("scamshield_settings", Context.MODE_PRIVATE)

    var engine: EngineType
        get() = try {
            EngineType.valueOf(prefs.getString("engine", EngineType.HYBRID.name) ?: EngineType.HYBRID.name)
        } catch (e: IllegalArgumentException) {
            EngineType.HYBRID
        }
        set(value) {
            prefs.edit().putString("engine", value.name).apply()
        }

    var alertsEnabled: Boolean
        get() = prefs.getBoolean("alerts", true)
        set(value) {
            prefs.edit().putBoolean("alerts", value).apply()
        }

    var onboardingDone: Boolean
        get() = prefs.getBoolean("onboarding_done", false)
        set(value) {
            prefs.edit().putBoolean("onboarding_done", value).apply()
        }
}