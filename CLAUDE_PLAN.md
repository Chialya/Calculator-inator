# Calculator-inator – Plan

**Zweck:** Gedächtnis für neue Chats. Plan, Fortschritt und aktueller Zustand an einem Ort. Technikwissen steht in `CLAUDE_WISSEN.md`.

## Ziel
App auf den neuesten Stand bringen und für Android 17 (API 37) fit machen. Fork von `prathameshmm02/Calculator-inator` (Basis `cba0d5a`, 09.05.2023, GPL-3.0); der Original-Entwickler hat seit Mai 2023 nichts mehr am Code geändert.

## Feste Rahmenbedingungen
- Repo `Chialya/Calculator-inator`, Branch `main`.
- Kleine Schritte: pro Schritt ein Commit und ein CI-Lauf. Jeder Schritt nur nach Freigabe des Nutzers; danach diese Datei aktualisieren.
- Chat kann nichts bauen oder testen: Erfolg erst melden, wenn der Nutzer den grünen CI-Lauf oder den Gerätetest bestätigt hat. CI-Fehler selbst lassen sich über den Branch `ci-logs` auslesen (siehe `CLAUDE.md`/`CLAUDE_WISSEN.md`).
- Versionsnummern von Bibliotheken vor dem jeweiligen Schritt per Suche prüfen, nicht aus dem Gedächtnis setzen.
- Kommunikation: Deutsch, knapp, Alltagssprache, einfach erklären. Dem Nutzer immer präzise sagen, wenn er selbst etwas tun soll. MD-Dateien kurz halten, Veraltetes ersetzen statt anhängen.

## Entscheidungen
- Kursdienst: **Frankfurter v1** (`api.frankfurter.dev/v1/latest`, ohne Schlüssel, kostenlos, Open Source; Referenzkurse, kein Live-Handel). Grundentscheidung 14.12.2026, am selben Tag präzisiert: **v1 statt v2** gewählt, weil v1 fast dasselbe Antwortformat wie bisher liefert (`{base, date, rates}`-Objekt) und daher kaum Codeänderungen braucht. v2 (`/v2/rates`) liefert stattdessen ein Array einzelner Datensätze (`{date, base, quote, rate}`) ohne `rates`-Objekt und hätte Modell und Deserializer größer umgebaut. v1 ist laut Frankfurter-Doku nicht abgeschaltet, nur „deprecated zugunsten v2, bleibt aber unbegrenzt verfügbar“. Kurse bleiben lokal gespeichert (Offline-Betrieb). Neben dem Ergebnis ein Hinweis „Kurse: Frankfurter“ (erwünscht, nicht Pflicht).

## Aktueller Zustand (14.12.2026)
- CI ist grün (zuletzt Commit `45d2f60`, Lauf #11): JDK 11→17 behoben (Schritt A), Währungsrechner läuft gegen Frankfurter v1 statt `exchangerate.host` (Schritt B2), B3-Fehler behoben. CI lädt seit Commit `1b290b0e` die Debug-APK als Artifact hoch (Schritt A3).
- **Gerätetest B3/B4 durchgeführt (14.12.2026):** App startet, stürzt nicht ab, Umrechnung funktioniert (1 USD → 1,43 CAD). Dabei zwei neue Fehler gefunden (siehe unten und `CLAUDE_WISSEN.md`, Abschnitt „Bekannte Fehler“):
  - **EUR fehlt in der Währungsliste** – funktionaler Fehler (Ursache: fehlender `base`-Parameter beim API-Aufruf). Fix vorgeschlagen, **Freigabe steht noch aus** (B5, siehe unten).
  - **Anzeige von Position 2 rutscht teils unter den Swap-Button** – rein optischer Fehler. Auf Wunsch des Nutzers nicht sofort behoben, sondern auf die Feature-/Fehler-Liste gesetzt (siehe Schritt F unten).
- Noch offen: B4-Rest (Quellenhinweis „Kurse: Frankfurter“, Offline-/Fehlerfall-UI). Toolchain und Zielplattform sonst auf Stand Mai 2023 (SDK 33, Schritt C/D).
- Am App-Code wurden bisher nur die Dateien aus B2/B3 geändert, dazu CI-Workflow (JDK, APK-Artifact) und die drei `CLAUDE_*.md`-Dateien. B5 (EUR-Fix) ist nur vorgeschlagen, noch nicht im Code umgesetzt.

## Schritte
Status: ☐ offen · ◐ in Arbeit · ☑ erledigt

### A. Build wieder grün
- ☑ A1 Ersten CI-Lauf abgewartet: rot wie vermutet, Fehler „Android Gradle plugin requires Java 17 to run. You are currently using Java 11.“
- ☑ A2 Workflow repariert: `setup-java` auf JDK 17 gestellt. Build grün (Lauf #6, Commit `142903c`). `checkout`/`setup-java` bleiben vorerst `@v3` (Update auf aktuelle Actions-Version gehört in Schritt C, nicht einzeln vorgezogen).
- ☑ A3 CI lud keine installierbare APK hoch, nur Kompilier-Check. Schritt `actions/upload-artifact@v4` ergänzt (Debug-APK, Commit `1b290b0e`).

### B. Währungsrechner reparieren (eigentlicher Funktionsfehler)
- ☑ B1 Kursdienst gewählt: Frankfurter v1 (siehe Entscheidungen).
- ☑ B2 Basis-URL in `Data.kt` auf `https://api.frankfurter.dev/v1/` umgestellt. CI grün (Commit `367e4fe`), vom Nutzer bestätigt.
- ☑ B3 Fehler behoben: Absturz bei Fehlerantwort, falsches Datumsformat. CI grün (Commit `45d2f60`, Lauf #11), **per Gerätetest bestätigt** (14.12.2026): App stürzt nicht ab, Umrechnung liefert ein Ergebnis.
- ◐ B4 Offline-Verhalten und Fehlermeldung prüfen; Quellenhinweis anzeigen. Gerätetest bereits erfolgt (Grundfunktion ok), Rest offen.
- ☐ B5 **Neu, Freigabe ausstehend:** EUR fehlt in der Liste, weil der API-Aufruf keine Basiswährung angibt und Frankfurter dann EUR als Basis setzt (Basiswährung erscheint nie in `rates`). Vorschlag: Basiswährung in `Data.kt`/`saveExchangeRates()` zusätzlich mit Kurs `1.0` abspeichern. Details siehe `CLAUDE_WISSEN.md`.

### C. Toolchain schrittweise (je Schritt ein Build)
- ☐ C1 Gradle-Wrapper + Android-Gradle-Plugin auf aktuelle stabile Version. Dabei auch `actions/checkout` und `actions/setup-java` im CI-Workflow auf aktuelle Version heben (derzeit `@v3`).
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

### F. Feature-/Fehler-Liste (kein akuter Handlungsbedarf, nur gesammelt)
- ☐ F1 Optischer Fehler im Währungsrechner: Anzeige von `currencySpinner2` (Position 2) rutscht nach Auswahl über den Such-Dialog teils unter den Swap-Button. Gefunden beim Gerätetest 14.12.2026, rein kosmetisch (kein Absturz). Details und Fix-Idee in `CLAUDE_WISSEN.md`, Abschnitt „Bekannte Fehler“.

## Fortschritt
| Datum | Punkt | Commit | Build | Gerätetest |
|---|---|---|---|---|
| 14.12.2026 | Analyse Android 17, Dateien angelegt, Plan erstellt | – | – | – |
| 14.12.2026 | B1 Kursdienst Frankfurter gewählt | – | – | – |
| 14.12.2026 | A1 erster CI-Lauf: rot, JDK-Fehler wie vermutet | `47b2250` | rot | – |
| 14.12.2026 | A2 Workflow auf JDK 17 umgestellt, zusätzlich `ci-logs`-Branch für Fehlerlogs eingerichtet | `142903c` | grün | – |
| 14.12.2026 | B2 Währungsrechner auf Frankfurter v1 umgestellt (Entscheidung v2→v1 präzisiert) | `367e4fe` | grün (Nutzer bestätigt) | – |
| 14.12.2026 | B3 Zwei Codefehler behoben (Absturz bei Fehlerantwort, Datumsformat) | `45d2f60` | grün (Nutzer bestätigt, Lauf #11) | – |
| 14.12.2026 | A3 CI lädt Debug-APK als Artifact hoch (Nutzer konnte nach B3 keine APK herunterladen) | `1b290b0e` | offen | – |
| 14.12.2026 | Gerätetest: App stürzt nicht ab, Umrechnung funktioniert (1 USD → 1,43 CAD). Zwei neue Fehler gefunden: EUR fehlt in Liste (B5, Freigabe ausstehend), Position-2-Anzeige rutscht unter Swap-Button (F1, Feature-Liste) | – | – | teilweise erfolgreich |
