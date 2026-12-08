package com.scamshield.app.detector

enum class EngineType(val label: String, val description: String) {
    RULES("Rules", "Checks known scam patterns like OTP requests, fake KYC and suspicious links."),
    ML("Machine learning", "A model trained on example messages that learns which words signal scams."),
    HYBRID("Hybrid", "Combines rules and machine learning for the most reliable result.")
}