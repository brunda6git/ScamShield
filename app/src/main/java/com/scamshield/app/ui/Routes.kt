package com.scamshield.app.ui

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val RESULT = "result"
    const val HISTORY = "history"
    const val DETAIL = "detail/{id}"
    const val LEARN = "learn"
    const val SETTINGS = "settings"

    fun detail(id: Long) = "detail/$id"
}