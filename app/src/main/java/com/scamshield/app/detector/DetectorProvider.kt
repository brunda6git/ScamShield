package com.scamshield.app.detector

// Picks the detector for the engine chosen in Settings.
// TODO (Varsha): replace FakeDetector() with the real RulesDetector, MlDetector and HybridDetector.
fun detectorFor(engine: EngineType): ScamDetector = when (engine) {
    EngineType.RULES -> FakeDetector()
    EngineType.ML -> FakeDetector()
    EngineType.HYBRID -> FakeDetector()
}