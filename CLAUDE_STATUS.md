# Status

## Ziel
Technisch modernisieren (Kotlin, Android 16/17), funktional/optisch nah am Original bleiben. Keine unnötigen Umbauten. App-ID, Signatur, F-Droid-Weg bleiben.

## Erledigt (Kurzfassung, Details in `git log`)
- Android-17-Kompatibilität, Edge-to-edge; Gerätetest Pixel 7 (Rechner, Umrechner, Währung, Verlauf, Settings) ok.
- Bibliotheken aktuell (AppCompat 1.8.0, Core 1.19.1, Room 2.8.5, Lifecycle 2.11.1). Bleiben: Coroutines 1.10.2 (Kotlin 2.2.10), Material 1.13.0.
- Lizenzprüfung Laufzeitbaum: alles FOSS (Apache-2.0), keine GMS/Firebase/Tracking.
- Tests: EvalEx-Regression, Room-DAO (Robolectric), Offline-Kurscache, Winkel-Umrechnung.
- Design Material 3 / Legacy app-weit (Spezifikation `CLAUDE_WISSEN.md`).

## Offen
- Design Seite 2/3 zentralisiert, M3 überall auf Profilfarben (Verlauf, Dropdown, Widget, Splash): Debug-Build + Gerätetest in allen 3 Modi ausstehend.
- Seite 1: nur prüfen, ob Form in allen 3 Modi gleich ist; Legacy dort nicht verändern.
- Release-Pfad: manueller Release-Test nach R8-Fix (`-dontwarn lombok.Generated`) steht aus.
- Cache-Hit prüfen: Android-SDK-Cache (Pfad war leer, korrigiert, Schlüssel v2) und Build-Tools-Cache (F-Droid-Repo).
- F-Droid: Rückschreiben von `CurrentVersion` erst beim nächsten echten Release bestätigt.
- Wunsch: Kurse beim Release mitliefern ist umgesetzt (Release-Source-Set); End-to-End-Test steht aus.
