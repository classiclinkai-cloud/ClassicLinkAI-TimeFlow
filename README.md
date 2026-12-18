# ClassicLink AI TimeFlow

Android-App im Premium-Dark-Design (Navy/Gold), Kotlin und Jetpack Compose.

## Voraussetzungen
- Android Studio (aktuelle stabile Version)
- JDK 17
- Android SDK 35

## Öffnen und starten
1. ZIP entpacken.
2. Android Studio öffnen.
3. `ClassicLinkTimeFlow` als Projekt auswählen.
4. Gradle-Synchronisierung abwarten.
5. Emulator oder Android-Gerät mit USB-Debugging auswählen.
6. **Run** starten.

## Enthalten
- Timer mit Start, Pause und Reset
- Zeit-Presets: 5, 15, 25 und 45 Minuten
- Eigene Laufzeit von 1 bis 180 Minuten
- Fokusmodus-Schalter
- Animierte Sanduhr in Canvas
- Portrait-Ausrichtung
- Offline nutzbar, keine Anmeldung, keine externen Dienste

## Technischer Hinweis
Der Countdown verwendet eine absolute Endzeit und berechnet die Restzeit anhand der Systemuhr neu. Dadurch springt die Anzeige nach einer kurzen Unterbrechung der App korrekt weiter, solange der Prozess noch lebt. Diese erste Version enthält jedoch **keinen Foreground Service und keine Systembenachrichtigung**: Bei vollständig beendeter App oder längerer Hintergrundnutzung wird kein zuverlässiger Alarm garantiert. Für eine produktive Veröffentlichung sollte als nächster Schritt ein Foreground Service mit Benachrichtigung und optionalem AlarmManager ergänzt werden.

## Projektstruktur
```
ClassicLinkTimeFlow/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/de/classiclinkai/timeflow/MainActivity.kt
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── README.md
```
