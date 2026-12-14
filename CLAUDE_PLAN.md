# Calculator-inator – Plan

**Zweck:** Gedächtnis für neue Chats. Plan, Fortschritt und aktueller Zustand an einem Ort. Technikwissen steht in `CLAUDE_WISSEN.md`.

## Ziel
App auf den neuesten Stand bringen und für Android 17 (API 37) fit machen. Fork von `prathameshmm02/Calculator-inator` (Basis `cba0d5a`, 09.05.2023, GPL-3.0); der Original-Entwickler hat seit Mai 2023 nichts mehr am Code geändert.

## Feste Rahmenbedingungen
- Repo `Chialya/Calculator-inator`, Branch `main`.
- Kleine Schritte: pro Schritt ein Commit und ein CI-Lauf. Jeder Schritt nur nach Freigabe des Nutzers; danach diese Datei aktualisieren.
- Chat kann nichts bauen oder testen: Erfolg erst melden, wenn der Nutzer den grünen CI-Lauf oder den Gerätetest bestätigt hat. CI-Fehler selbst lassen sich über den Branch `ci-logs` auslesen (siehe `CLAUDE.md`/`CLAUDE_WISSEN.md`) – **funktioniert aber nur, wenn der Fehler im Gradle-Build selbst auftritt; schlägt ein früherer Schritt fehl (z. B. Checkout), bleibt der Log-Eintrag stehen und muss der Nutzer per Screenshot liefern.**
- Versionsnummern von Bibliotheken vor dem jeweiligen Schritt per Suche prüfen, nicht aus dem Gedächtnis setzen.
- Kommunikation: Deutsch, knapp, Alltagssprache, einfach erklären. Dem Nutzer immer präzise sagen, wenn er selbst etwas tun soll. MD-Dateien kurz halten, Veraltetes ersetzen statt anhängen.

## Entscheidungen
- Kursdienst: **Frankfurter v1** (`api.frankfurter.dev/v1/latest`, ohne Schlüssel, kostenlos, Open Source; Referenzkurse, kein Live-Handel). Grundentscheidung 14.12.2026, am selben Tag präzisiert: **v1 statt v2** gewählt, weil v1 fast dasselbe Antwortformat wie bisher liefert (`{base, date, rates}`-Objekt) und daher kaum Codeänderungen braucht. v2 (`/v2/rates`) liefert stattdessen ein Array einzelner Datensätze (`{date, base, quote, rate}`) ohne `rates`-Objekt und hätte Modell und Deserializer größer umgebaut. v1 ist laut Frankfurter-Doku nicht abgeschaltet, nur „deprecated zugunsten v2, bleibt aber unbegrenzt verfügbar“. Vom Nutzer am 14.12.2026 noch einmal ausdrücklich bestätigt: kein API-Key, keine Registrierung nötig.
- Offline-Betrieb: Kurse werden lokal in SharedPreferences gespeichert und beim Start/Refresh weiterverwendet, auch wenn ein Abruf fehlschlägt – das gab es schon vor diesem Projekt, nicht neu gebaut.
- Quellenhinweis (14.12.2026 umgesetzt, siehe B4): kleiner Text unter dem Ergebnisfeld, normal „Rates: Frankfurter · updated \<Datum\>“, bei fehlgeschlagenem Abruf rot „No connection – showing last known rates from \<Datum\>“ (bzw. ohne Datum, falls noch nie Kurse geladen wurden). Zusätzlich existiert weiterhin der Link in Einstellungen → Über.
- Wunsch des Nutzers (14.12.2026, noch nicht umgesetzt): Kurse sollen möglichst schon beim Release-Build mitgeliefert werden, damit die App auch direkt nach der Installation ohne ersten Online-Abruf einen (wenn auch mit der Zeit veraltenden) Kurs anzeigen kann. Als Schritt **B6** aufgenommen.

## Aktueller Zustand (14.12.2026)
- CI-Lauf #19 vom Nutzer bestätigt grün für `1b290b0e` (A3), `0745ab14` (B5), `826d55b5` (B4 Teil 1).
- Danach vier weitere Commits zu B4 Teil 2 (`20ca51d3`/`c603525a`/`dbc6d57f`/`08eef2b0`) – Lauf dazu laut Nutzer zunächst fehlgeschlagen (#25), Ursache war unklar, da der `ci-logs`-Branch nicht aktualisiert wurde.
- **CI-Lauf #27 vom Nutzer bestätigt grün.** B4 (Teil 1+2) damit im CI bestätigt; Gerätetest zu B4 (Hinweistext, Offline-Warnung) und B5 (EUR in der Liste?) steht noch aus.
- **`ci-logs`-Mechanismus repariert (A4, Commit `d31fc79`):** Schritt „Build-Fehler auf ci-logs committen“ bricht jetzt nicht mehr ab, wenn `build.log` fehlt (Fehlschlag vor dem Gradle-Build) – schreibt dann einen Platzhaltertext statt abzubrechen, `git push` läuft in jedem Fall. CI-Lauf dazu (Push auf `main`) noch nicht vom Nutzer bestätigt.
- **Release-Signierschlüssel reintegriert (A5, Commit `3c2d411` im Workflow; `app/build.gradle` dazu bereits von anderer Instanz/Sitzung passend umgebaut, vor diesem Commit auf `main`):** CI entschlüsselt jetzt das Secret `DSK_SIGNING` (Base64-`.jks`, Alias `synocourier`, gemeinsamer Schlüssel mit [[shade]]/Synocourier) in einen temporären Keystore, prüft ihn per `keytool`, und `app/build.gradle` signiert damit den Release-Build über die Umgebungsvariablen `ANDROID_KEYSTORE_PATH`/`_PASSWORD`/`ANDROID_KEY_ALIAS`/`ANDROID_KEY_PASSWORD`. Lokaler Fallback über `secure.properties` bleibt erhalten. Release-APK wird zusätzlich zur Debug-APK als Artifact „release-apk“ hochgeladen. CI-Lauf dazu noch nicht vom Nutzer bestätigt.
- Ein bekannter, offener Punkt aus dem Gerätetest: F1 (optischer Fehler, Position-2-Anzeige rutscht unter Swap-Button) – auf Feature-Liste.
- Toolchain und Zielplattform sonst auf Stand Mai 2023 (SDK 33, Schritt C/D).

## Schritte
Status: ☐ offen · ◐ in Arbeit · ☑ erledigt

### A. Build wieder grün
- ☑ A1 Ersten CI-Lauf abgewartet: rot wie vermutet, Fehler „Android Gradle plugin requires Java 17 to run. You are currently using Java 11.“
- ☑ A2 Workflow repariert: `setup-java` auf JDK 17 gestellt. Build grün (Lauf #6, Commit `142903c`). `checkout`/`setup-java` bleiben vorerst `@v3` (Update auf aktuelle Actions-Version gehört in Schritt C, nicht einzeln vorgezogen).
- ☑ A3 CI lud keine installierbare APK hoch, nur Kompilier-Check. Schritt `actions/upload-artifact@v4` ergänzt (Debug-APK, Commit `1b290b0e`). CI grün (Lauf #19, Nutzer bestätigt).
- ◐ A4 `ci-logs`-Mechanismus repariert (Commit `d31fc79`, siehe „Aktueller Zustand“ oben). CI-Lauf noch nicht vom Nutzer bestätigt.
- ◐ A5 **Neu:** Release-Signierschlüssel (DSK, Secrets `DSK_SIGNING`/`ANDROID_KEYSTORE_PASSWORD`/`ANDROID_KEY_ALIAS`/`ANDROID_KEY_PASSWORD`) wieder eingebunden, genauso wie bei [[shade]]/Synocourier (Commit `3c2d411` im Workflow). CI-Lauf noch nicht vom Nutzer bestätigt.

### B. Währungsrechner reparieren (eigentlicher Funktionsfehler)
- ☑ B1 Kursdienst gewählt: Frankfurter v1 (siehe Entscheidungen).
- ☑ B2 Basis-URL in `Data.kt` auf `https://api.frankfurter.dev/v1/` umgestellt. CI grün (Commit `367e4fe`), vom Nutzer bestätigt.
- ☑ B3 Fehler behoben: Absturz bei Fehlerantwort, falsches Datumsformat. CI grün (Commit `45d2f60`, Lauf #11), per Gerätetest bestätigt (14.12.2026).
- ◐ B4 Quellenhinweis Teil 1 (`826d55b5`) + Teil 2 (`20ca51d3`/`c603525a`/`dbc6d57f`/`08eef2b0`) im Code umgesetzt. CI grün (Lauf #27, Nutzer bestätigt). Gerätetest steht noch aus.
- ◐ B5 EUR-Fix im Code umgesetzt (Commit `0745ab14`), CI grün (Lauf #19). Gerätetest steht noch aus.
- ☐ B6 **Neu (Wunsch des Nutzers):** Kurse sollen schon im Release-Build enthalten sein, nicht erst beim ersten Online-Abruf geladen werden. Grobidee: CI holt beim Bauen aktuelle Kurse und legt sie als Asset in der APK ab; App lädt diese Datei nur, wenn noch gar kein SharedPreferences-Cache existiert (erster Start). Mitgelieferte Kurse werden mit jedem Build älter – nur Startwert, kein Ersatz für den normalen Online-Abruf. Eigener, größerer Schritt, noch nicht begonnen.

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
| 14.12.2026 | Gerätetest: App stürzt nicht ab, Umrechnung funktioniert (1 USD → 1,43 CAD). Zwei neue Fehler gefunden: EUR fehlt (B5), Position-2-Anzeige rutscht (F1) | – | – | teilweise erfolgreich |
| 14.12.2026 | A3 CI lädt Debug-APK als Artifact hoch; B5 EUR-Fix; B4 Teil 1 Quellenlink korrigiert | `1b290b0e`/`0745ab14`/`826d55b5` | grün (Lauf #19, Nutzer bestätigt) | – |
| 14.12.2026 | B4 Teil 2: Hinweistext/Offline-Warnung unter dem Ergebnisfeld, zunächst als rot gemeldet (Lauf #25), nach weiterer Prüfung grün bestätigt | `20ca51d3`/`c603525a`/`dbc6d57f`/`08eef2b0` | grün (Lauf #27, Nutzer bestätigt) | – |
| 14.12.2026 | A4 ci-logs-Mechanismus repariert (greift jetzt auch bei Fehlschlag vor dem Gradle-Build) | `d31fc79` | noch nicht bestätigt | – |
| 14.12.2026 | A5 Release-Signierschlüssel (DSK) aus Secrets reintegriert, Release-APK wird jetzt signiert und als Artifact hochgeladen | `3c2d411` (Workflow), `app/build.gradle`-Seite bereits vorher auf `main` | noch nicht bestätigt | – |
