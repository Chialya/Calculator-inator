# Calculator-inator – Plan

**Zweck:** Gedächtnis für neue Chats. Plan, Fortschritt und aktueller Zustand an einem Ort. Technikwissen steht in `CLAUDE_WISSEN.md`.

## Ziel
Prüfen und ggf. herstellen, dass die App für Android 17 (API 37) geeignet ist. Auftrag vom 14.12.2026 war zunächst nur die Analyse.

## Feste Rahmenbedingungen
- Repo `Chialya/Calculator-inator`.
- Änderungen nur nach Freigabe durch den Nutzer; nach jedem Schritt diese Datei aktualisieren.
- Kommunikation: Deutsch, knapp, Alltagssprache.
- MD-Dateien kurz und aktuell halten, Veraltetes ersetzen statt anhängen.

## Aktueller Zustand (14.12.2026)
- Analyse abgeschlossen (siehe `CLAUDE_WISSEN.md`): Zielplattform 33, Toolchain alt, vermutlich lauffähig unter Android 17, nicht für Ziel 37 vorbereitet.
- Es wurde nichts gebaut, getestet oder am Code geändert.

## Offene Punkte (Vorschläge, noch nicht freigegeben)
Status: ☐ offen · ◐ in Arbeit · ☑ erledigt
- ☐ P1 Prüfung abschließen: Layouts, Themes, `CurrencyFragment`/Netzwerk, `.github`-Workflows, `fastlane`.
- ☐ P2 Toolchain aktualisieren (AGP, Gradle, Kotlin, KSP, Room, Material) und bauen; Android-17-Emulator-Test.
- ☐ P3 `compileSdk`/`targetSdk` schrittweise erhöhen, Edge-to-Edge mit Window-Insets umsetzen.
- ☐ P4 Widget-Fehler: `BACKSPACE` bei leerer Eingabe absichern.

## Fortschritt
| Datum | Punkt | Commit | Build | Gerätetest |
|---|---|---|---|---|
| 14.12.2026 | Analyse Android 17, Dateien angelegt | – | – | – |
