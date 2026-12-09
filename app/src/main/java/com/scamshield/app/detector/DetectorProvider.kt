package com.scamshield.app.detector

// Picks the detector for the engine chosen in Settings.
// TODO: replace the ML and HYBRID lines once the ML model is trained and exported.
fun detectorFor(engine: EngineType): ScamDetector = when (engine) {
    EngineType.RULES -> RulesDetector()
    EngineType.ML -> RulesDetector()
    EngineType.HYBRID -> RulesDetector()
}