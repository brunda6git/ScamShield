# ScamShield

An on-device, explainable scam message detector for code-mixed Indian languages
(English, Hindi, Hinglish). Paste, share or screenshot a suspicious message and
get a Low / Medium / High risk score with the exact words and tricks highlighted.
Nothing is ever uploaded.

## Features
- Three detection engines: Rules, Machine Learning, Hybrid (switch in Settings)
- Explainable results: highlighted words and a "why" list
- Input from paste, the Android share menu, or a screenshot (offline OCR)
- Scan history with search, notes and delete (Room database)
- High-risk notification alerts
- Learn screen on common Indian scams, with the 1930 cyber crime helpline

## Tech
Kotlin, Jetpack Compose, MVVM, Room, ML Kit on-device text recognition.

## Project structure
- `app/` Android app
- `ml/` dataset and model training (Python)
- `docs/` research paper, test report and screenshots

## Team
- Brunda: app, UI, database, device features
- Varsha: detection engines, dataset, evaluation

## Privacy
All analysis happens on the device. The app does not request internet access.

## Running the app
1. Clone the repo and open it in Android Studio.
2. Wait for Gradle sync, then press Run on an emulator or phone (Android 8.0+).