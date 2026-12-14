# Calculator-inator – Plan

**Zweck:** Gedächtnis für neue Chats. Plan, Fortschritt und aktueller Zustand an einem Ort. Technikwissen steht in `CLAUDE_WISSEN.md`.

## Ziel
App auf den neuesten Stand bringen und für Android 17 (API 37) fit machen. Fork von `prathameshmm02/Calculator-inator` (Basis `cba0d5a`, 09.05.2023, GPL-3.0); der Original-Entwickler hat seit Mai 2023 nichts mehr am Code geändert.

## Feste Rahmenbedingungen
- Repo `Chialya/Calculator-inator`, Branch `main`.
- Kleine Schritte: pro Schritt ein Commit und ein CI-Lauf. Jeder Schritt nur nach Freigabe des Nutzers; danach diese Datei aktualisieren.
- Chat kann nichts bauen oder testen: Erfolg erst melden, wenn der Nutzer den grünen CI-Lauf oder den Gerätetest bestätigt hat.
- Versionsnummern von Bibliotheken vor dem jeweiligen Schritt per Suche prüfen, nicht aus dem Gedächtnis setzen.
- Kommunikation: Deutsch, knapp, Alltagssprache, einfach erklären. Dem Nutzer immer präzise sagen, wenn er selbst etwas tun soll. MD-Dateien kurz halten, Veraltetes ersetzen statt anhängen.

## Entscheidungen
- Kursdienst: **Frankfurter** (`api.frankfurter.dev`, ohne Schlüssel, kostenlos, Open Source; Referenzkurse, kein Live-Handel). Entschieden 14.12.2026. Optional später `open.er-api.com` als zweite Quelle (Bedingungen vorher prüfen). Kurse bleiben lokal gespeichert (Offline-Betrieb). Neben dem Ergebnis ein Hinweis „Kurse: Frankfurter“ (erwünscht, nicht Pflicht).

## Aktueller Zustand (14.12.2026)
- Analyse abgeschlossen, nichts am App-Code geändert (siehe `CLAUDE_WISSEN.md`).
- Zwei Hauptprobleme: (1) Währungsumrechnung hängt an `exchangerate.host`, das inzwischen einen Zugangsschlüssel verlangt → vermutlich kaputt. (2) Toolchain und Zielplattform auf Stand Mai 2023 (SDK 33).
- Verdacht: Der CI-Workflow nutzt JDK 11, AGP 8.x braucht JDK 17 → CI vermutlich seit dem AGP-8-Commit rot.
- CI: Workflows sind im Fork aktiviert (Nutzer). Bis zu diesem Commit gab es noch nie einen Lauf, weil seit der Aktivierung nichts gepusht wurde. Der Commit, der diese Zeile einträgt, startet den ersten Lauf mit dem unveränderten Workflow (JDK 11) – er zeigt, ob der Verdacht stimmt.

## Schritte
Status: ☐ offen · ◐ in Arbeit · ☑ erledigt

### A. Build wieder grün
- ◐ A1 Ersten CI-Lauf abwarten (wird durch den Commit dieser Plan-Änderung gestartet) und Ergebnis ansehen: grün oder rot, bei Rot die Fehlermeldung aus dem Schritt „Build with Gradle“.
- ☐ A2 Nur den Workflow reparieren: JDK 17, `checkout`/`setup-java` auf aktuelle Version, Java-Toolchain im `app/build.gradle` auf 17. Ziel: Build grün mit unverändertem Code.

### B. Währungsrechner reparieren (eigentlicher Funktionsfehler)
- ☑ B1 Kursdienst gewählt: Frankfurter (siehe Entscheidungen).
- ☐ B2 Aktuelles Antwortformat von Frankfurter (v2 `/v2/rates` mit Basiswährung) ansehen, dann Schnittstelle und Antwortmodell (`JsonPlaceholderApi`, `CurrencyDeserializer`, `Currency`, Basis-URL in `Data.kt`) umstellen.
- ☐ B3 Fehler beheben: `response.body()!!` ohne Prüfung (Absturz bei Fehlerantwort); Datumsformat beim Lesen `yyyy-MM-DD` statt `yyyy-MM-dd`.
- ☐ B4 Offline-Verhalten und Fehlermeldung prüfen; Quellenhinweis anzeigen; Gerätetest.

### C. Toolchain schrittweise (je Schritt ein Build)
- ☐ C1 Gradle-Wrapper + Android-Gradle-Plugin auf aktuelle stabile Version.
- ☐ C2 Kotlin + KSP (müssen zusammenpassen).
- ☐ C3 AndroidX: core, appcompat, lifecycle, preference, constraintlayout.
- ☐ C4 Room (Datenbank für den Verlauf); Verlauf nach Update testen.
- ☐ C5 Material, Coroutines, Retrofit/Gson, mXparser.

### D. Android 17
- ☐ D1 `compileSdk` auf 37 (Warnungen/Lint-Fehler beheben), `targetSdk` noch unverändert.
- ☐ D2 `targetSdk` auf 37.
- ☐ D3 Edge-to-Edge: Window-Insets in `MainActivity` und `SettingsActivity`; Layouts prüfen.
- ☐ D4 Manifest und Widget: `allowBackup`/Backup-Regeln, Zurück-Geste prüfen, Widget-Fehler `BACKSPACE` bei leerer Eingabe.
- ☐ D5 Test auf Android-17-Emulator oder Gerät (Nutzer).

### E. Fork-Identität und Veröffentlichung (Nutzerentscheide)
- ☐ E1 `README.md`: Links/Badges auf das eigene Repo, Hinweis „Fork von …“, Lizenz bleibt GPL-3.0.
- ☐ E2 App-ID: `com.inator.calculator` beibehalten oder ändern (bei eigener Signatur lassen sich Installationen des Originals nicht überschreiben).
- ☐ E3 `fastlane`-Metadaten und Release-Weg (z. B. gemeinsame F-Droid-Paketquelle) festlegen.

## Fortschritt
| Datum | Punkt | Commit | Build | Gerätetest |
|---|---|---|---|---|
| 14.12.2026 | Analyse Android 17, Dateien angelegt, Plan erstellt | – | – | – |
| 14.12.2026 | B1 Kursdienst Frankfurter gewählt | – | – | – |
| 14.12.2026 | A1 gestartet: erster CI-Lauf wird durch diesen Commit ausgelöst | – | läuft | – |
