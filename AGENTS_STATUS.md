# Status

## Ziel
Technisch modernisieren (Kotlin, Android 16/17), funktional/optisch nah am Original bleiben. Keine unnötigen Umbauten. App-ID, Signatur, F-Droid-Weg bleiben.

## Erledigt (Kurzfassung, Details in `git log`)
- Android-17-Kompatibilität, Edge-to-edge; Gerätetest Pixel 7 (Rechner, Umrechner, Währung, Verlauf, Settings) ok.
- Bibliotheken aktuell (AppCompat 1.8.0, Core 1.19.1, Room 2.8.5, Lifecycle 2.11.1). Bleiben: Coroutines 1.10.2 (Kotlin 2.2.10), Material 1.13.0.
- Lizenzprüfung Laufzeitbaum: alles FOSS (Apache-2.0), keine GMS/Firebase/Tracking.
- Tests: EvalEx-Regression, Room-DAO (Robolectric), Offline-Kurscache, Winkel-Umrechnung.
- Design Material 3 / Legacy app-weit (Spezifikation `AGENTS_WISSEN.md`), lange Zahlen, Einfüge-Fix: Debug auf Gerät getestet.
- Screenshots/Beschreibung in `fastlane/metadata/android/` (Quelle für README und F-Droid; F-Droid-Repo übernimmt sie beim Release aus `main`).
- README: Deutsch (`README.md`) als Standard, Englisch (`README.en.md`), App-Logo vor dem Titel, keine CI-Plakette. App-Oberfläche hat kein Deutsch (Hinweis in `README.md`).

## Offen
- Seite 1: Legacy-Design nicht verändern.
- Release #304 crashte (EvalEx-Annotationen durch R8 entfernt); keep-Regeln ergänzt, nächster Release aus `main` testen.
- Cache-Hit prüfen: Build-Tools-Cache (F-Droid-Repo).
- F-Droid: Rückschreiben von `CurrentVersion` erst beim nächsten echten Release bestätigt.
- Wunsch: Kurse beim Release mitliefern ist umgesetzt (Release-Source-Set); End-to-End-Test steht aus.
