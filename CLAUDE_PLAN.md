# Calculator-inator – Plan

**Zweck:** Gedächtnis für neue Chats. Plan, Fortschritt und aktueller Zustand an einem Ort. Technikwissen steht in `CLAUDE_WISSEN.md`.

## Ziel
App auf den neuesten Stand bringen und für Android 17 (API 37) fit machen. Fork von `prathameshmm02/Calculator-inator` (Basis `cba0d5a`, 09.05.2023, GPL-3.0); der Original-Entwickler hat seit Mai 2023 nichts mehr am Code geändert.

## Feste Rahmenbedingungen
- Repo `Chialya/Calculator-inator`, Branch `main`. Veröffentlichung zusätzlich über `Chialya/FDroid-Repository` (Branch `main` = Workflows/Metadaten, Branch `gh-pages` = ausgelieferter Index/Repo-Inhalt).
- Kleine Schritte: pro Schritt ein Commit und ein CI-Lauf. Jeder Schritt nur nach Freigabe des Nutzers; danach diese Datei aktualisieren.
- Chat kann nichts bauen oder testen: Erfolg erst melden, wenn der Nutzer den grünen CI-Lauf oder den Gerätetest bestätigt hat. CI-Fehler selbst lassen sich über den Branch `ci-logs` auslesen (siehe `CLAUDE.md`/`CLAUDE_WISSEN.md`) – funktioniert aber nur, wenn der Fehler im Gradle-Build selbst auftritt; schlägt ein früherer Schritt fehl, muss der Nutzer die Fehlermeldung per Screenshot liefern. Für einen reinen Push-Commit (kein PR) gibt es zudem kein Werkzeug, das den Actions-Laufstatus direkt abfragt – Releases/`ci-logs` sind der einzige indirekte Weg, sonst muss der Nutzer den Actions-Tab selbst prüfen.
- Versionsnummern von Bibliotheken vor dem jeweiligen Schritt per Suche prüfen, nicht aus dem Gedächtnis setzen.
- Kommunikation: Deutsch, knapp, Alltagssprache, einfach erklären. Dem Nutzer immer präzise sagen, wenn er selbst etwas tun soll. MD-Dateien kurz halten, Veraltetes ersetzen statt anhängen.
- **Wichtig (15.12.2026):** Zwischen Chat-Sitzungen können auch andere Claude-Instanzen (z. B. Claude Code) oder der Nutzer selbst direkt am Repo arbeiten, ohne diese Datei zu aktualisieren. Bei Zweifeln am aktuellen Stand: Commit-Historie und die tatsächlichen Dateien im Repo prüfen, nicht blind auf diese Datei verlassen.
- **Wichtig (15.12.2026):** Entscheidungen in dieser Datei (z. B. E2 App-ID) sind nicht in Stein gemeißelt – der Nutzer hat die App-ID einen Tag nach der ersten Entscheidung noch einmal geändert. Bei Unsicherheit lieber kurz nachfragen statt eine hier dokumentierte Entscheidung als endgültig zu behandeln.
- **Wichtig (15.12.2026):** Eine Änderung an diesem Repo kann Folgewirkungen in `Chialya/FDroid-Repository` haben (fest verdrahtete Paket-IDs/Metadatendateinamen im dortigen `publish-fdroid.yml`, veröffentlichte APKs auf `gh-pages`). Bei App-ID-, Namens- oder Versionsänderungen immer auch dieses Repo mitprüfen, nicht nur Calculator-inator selbst.
- **Werkzeug-Hinweis (15.12.2026, aktualisiert):** Es gibt kein Werkzeug im Chat, um einen `workflow_dispatch`-Lauf direkt auszulösen. Das ist seit der CI-Umstellung (siehe A9) auch kein Nachteil mehr: Ein Release ist bewusst **ausschließlich** über den manuellen „Run workflow“-Lauf im Actions-Tab (Dropdown „release“) auslösbar, nie über eine Commit-Nachricht – der Nutzer muss das also selbst im Actions-Tab anstoßen. Ein Debug-Build lässt sich dagegen per Commit auslösen, aber nur über eine **eigene, exakte Zeile** `Build-Mode: debug` in der Commit-Nachricht (kein Teiltreffer im Fließtext, siehe nächster Punkt).
- **Wichtig – aus Fehler gelernt (15.12.2026):** Eine Commit-Nachricht, die diesen Trigger-Mechanismus selbst *erklärt* (z. B. in einer Commit-Beschreibung über den Workflow), darf die Zeichenfolge `Build-Mode: debug` **niemals als eigene, alleinstehende Zeile** enthalten – sonst wird sie selbst als Auslöser gewertet. Genau das ist am 15.12.2026 mit dem alten `[publish-release]`-Textmuster passiert: ein erklärender Commit hat sich selbst ausgelöst und ungewollt einen Release veröffentlicht (Build 50, siehe „Aktueller Zustand“). Die Marke muss im Fließtext immer in Anführungszeichen oder umschrieben werden, nie als eigene Zeile, außer ein Debug-Build soll tatsächlich ausgelöst werden.
- **Stehender Auftrag (15.12.2026, Nutzer):** Eindeutig als Fehler erkannte Probleme (Tippfehler, tote Links, Werte die nachweislich nicht stimmen, totes/wirkungsloses Code) werden generell direkt bereinigt, auch wenn sie außerhalb des gerade besprochenen Repos liegen (z. B. [[shade]]/Synocourier) und auch ohne expliziten Einzelauftrag – solange es sich um ein klar erkennbares, eindeutiges Versehen handelt und nicht um eine Geschmacks- oder Architekturfrage. Bei Unsicherheit, ob etwas wirklich eindeutig falsch ist (statt nur ungewöhnlich oder Geschmackssache), trotzdem erst nachfragen.

## Entscheidungen
- Kursdienst: **Frankfurter v1** (`api.frankfurter.dev/v1/latest`, ohne Schlüssel, kostenlos, Open Source; Referenzkurse, kein Live-Handel). Grundentscheidung 14.12.2026, am selben Tag präzisiert: **v1 statt v2** gewählt, weil v1 fast dasselbe Antwortformat wie bisher liefert (`{base, date, rates}`-Objekt) und daher kaum Codeänderungen braucht. v1 ist laut Frankfurter-Doku nicht abgeschaltet, nur „deprecated zugunsten v2, bleibt aber unbegrenzt verfügbar“.
- Offline-Betrieb: Kurse werden lokal in SharedPreferences gespeichert und beim Start/Refresh weiterverwendet, auch wenn ein Abruf fehlschlägt – das gab es schon vor diesem Projekt, nicht neu gebaut.
- Quellenhinweis (14.12.2026 umgesetzt, siehe B4): kleiner Text unter dem Ergebnisfeld, normal „Rates: Frankfurter · updated \<Datum\>“, bei fehlgeschlagenem Abruf rot „No connection – showing last known rates from \<Datum\>“. Zusätzlich existiert weiterhin der Link in Einstellungen → Über.
- Wunsch des Nutzers (14.12.2026, noch nicht umgesetzt): Kurse sollen möglichst schon beim Release-Build mitgeliefert werden. Als Schritt **B6** aufgenommen.
- **App-ID (15.12.2026 geändert, E2):** `com.inator.calculator` → **`de.dasuku.calculator_inator`** (Debug-Variante automatisch `de.dasuku.calculator_inator.debug`). Der Nutzer wollte ursprünglich `de.dasuku.calculator-inator` mit Bindestrich, das ist aber als Android-App-ID ungültig (nur Buchstaben/Ziffern/Unterstrich je Segment erlaubt); auf Nachfrage Unterstrich statt Bindestrich gewählt. Namensraum passend zu [[shade]]/Synocourier (`de.dasuku.*`). Das Quellcode-Package (`namespace` in `app/build.gradle`) bleibt bewusst `com.inator.calculator`, um nicht alle Kotlin-Dateien in neue Ordner verschieben zu müssen – nur die nach außen sichtbare App-ID hat sich geändert.
- **Release-Weg (15.12.2026 entschieden, E3):** Veröffentlichung über GitHub Release in diesem Repo **und** im gemeinsamen Repo `Chialya/FDroid-Repository` (wie bei [[shade]]/Synocourier), inkl. automatischem Anstoß der F-Droid-Indexierung. Ausgelöst nur bewusst, nie automatisch bei jedem Push (siehe A6/A9).
- **Versionsbezeichnung (15.12.2026 entschieden, per Build #39 bestätigt):** `versionName`/Release-Titel zeigen „Build ## (Datum Uhrzeit)“ statt einer statischen Nummer, die mit dem Original-Projekt identisch wäre.
- **CI-Effizienz (15.12.2026 entschieden):** Die signierte Release-Variante wird nicht mehr bei jedem Push mitgebaut, sondern nur noch bei tatsächlicher Veröffentlichungsabsicht. Seit A9 gilt zusätzlich: Debug- und Release-Build schließen sich in jedem Lauf gegenseitig aus (entweder/oder, nie beides).
- **CI-Trigger (15.12.2026 entschieden, A9):** Normaler Push/Datei-Upload löst standardmäßig **gar keinen** Build mehr aus, unabhängig davon, welche oder wie viele Dateien geändert wurden (abgelöst: die anfängliche `paths-ignore`-Heuristik auf `**/*.md`). Stattdessen zwei exklusive, explizite Schalter: Debug-Build per eigener Commit-Zeile `Build-Mode: debug`; Release ausschließlich per manuellem „Run workflow“-Lauf. Grund für „Release nur manuell“: ein Commit, der den vorherigen Text-Trigger `[publish-release]` im Fließtext erklärte, hat sich damit selbst ausgelöst (siehe „Aktueller Zustand“) – Text-Matching in Commit-Nachrichten für etwas so Folgenreiches wie eine Veröffentlichung gilt seither als zu riskant.

## Aktueller Zustand (15.12.2026)
- **CI-Trigger grundlegend überarbeitet (A9, Commits `0a6624a` → `cb72599` → `f68030e`):** Siehe Entscheidungen oben. Dabei versehentlich **Build 50 veröffentlicht**: Der Commit `cb72599` erklärte den damaligen Mechanismus in seiner eigenen Commit-Nachricht und enthielt dabei wortwörtlich `[publish-release]` – das hat den Release-Trigger selbst ausgelöst, obwohl kein Release gewollt war. **Offen, Nutzer muss das manuell erledigen:** Tag/Release `calculator-inator-build-50` sowohl in `Calculator-inator` als auch in `FDroid-Repository` löschen (kein Lösch-Werkzeug im Chat verfügbar); unklar, ob/wie sich der dadurch angestoßene F-Droid-Index-Lauf noch zurücknehmen lässt. Mit `f68030e` ist der Mechanismus jetzt so gebaut, dass Release nie mehr über eine Commit-Nachricht auslösbar ist und die Debug-Marke eine eigene, exakte Zeile sein muss statt eines Teiltreffers im Fließtext.
- **Testrelease erfolgreich durchlaufen – vom Nutzer bestätigt:** Build 45 (GitHub-Release „Calculator-inator – Build 45 (15.12.2026 11:49)“, Tag `calculator-inator-build-45`) ist bei F-Droid sichtbar. Per direktem Blick in den ausgelieferten `index-v2.json` auf `gh-pages` verifiziert: zeigt korrekt `versionName "Build 45 (...)"`, `versionCode 45`, Paket `de.dasuku.calculator_inator`. Damit sind A7 (Release nur bei Veröffentlichungsabsicht) und A8 (F-Droid-Repository auf neue App-ID nachgezogen) gemeinsam im scharfen Test bestätigt. (Der genaue Build-Mechanismus aus A7 wurde durch A9 danach noch einmal überarbeitet, siehe oben – inhaltlich bleibt „Release nur bei Bedarf“ aber bestehen.)
- **F2 behoben (noch nicht per echtem Release getestet, Commit `d6b444d` in `FDroid-Repository`):** `CurrentVersion`/`CurrentVersionCode` in `fdroid/metadata/de.dasuku.calculator_inator.yml` blieben nach jedem Lauf auf den alten Platzhaltern (`1.3.0`/`7`) stehen, weil der Workflow-Schritt die Datei nur in seiner lokalen Checkout-Kopie änderte und nie zurück nach `main` committete. War rein kosmetisch (der ausgelieferte Index wird direkt aus der APK gebaut). Neuer Schritt „Aktualisierte Metadaten auf main committen“ pusht die Änderung jetzt direkt nach `main`, gilt wegen des gemeinsamen Workflows automatisch auch für [[shade]]/Synocourier. Bestätigt sich erst beim jeweils nächsten echten Release jeder App.
- **Geprüft und bestätigt (15.12.2026):** Derselbe Platzhalter-Fehler bestand auch bei [[shade]] (`CurrentVersion: 1`/`CurrentVersionCode: 1`, tatsächlich ausgeliefert `versionCode 235`) und bei Synocourier (`CurrentVersion: 1.3.0`/`CurrentVersionCode: 319`, tatsächlich ausgeliefert `versionCode 321`, zusätzlich inkonsistent zur echten `versionName "3"`). Keine gesonderte Änderung nötig, siehe F2 oben – der Fix für Calculator-inator deckt alle drei Apps ab.
- **Nebenfund behoben (15.12.2026, Commit `f2cecc6` in `FDroid-Repository`, auf Nutzerauftrag „eindeutige Fehler generell bereinigen“):** In `fdroid/metadata/de.dasuku.synocourier.yml` stand `AutoName: SynoCourier` statt `Name: SynoCourier` (Tippfehler). Hatte den Namen im Index nicht verhindert (`fdroidserver` nutzte offenbar einen Fallback), aber eindeutig falsch – korrigiert.
- **App-ID geändert (siehe Entscheidungen, E2):** `app/build.gradle` (Commit `0493d442`) und `FDroid-Repository/fdroid/metadata/de.dasuku.calculator_inator.yml` (Metadatendatei umbenannt, Commits `0cd5883`/`cfde569`) sind entsprechend angepasst und per Testrelease bestätigt.
- **A8 F-Droid-Repository auf App-ID-Wechsel nachgezogen (Commits `34f9ffd`, `d2a4f4b`, beide in `FDroid-Repository`), per Testrelease bestätigt:** erwartete Paket-ID/Metadatendatei in `publish-fdroid.yml` korrigiert, verwaiste Test-APK der alten App-ID entfernt.
- Gerätetest zu B4 (Hinweistext, Offline-Warnung) und B5 (EUR in der Liste) steht weiterhin aus.
- Bekannter offener Punkt: F1 (kosmetischer Fehler, Position-2-Anzeige rutscht unter Swap-Button).
- `ANDROID_KEY_ALIAS` wird hier als eigenes Secret übergeben statt wie bei [[shade]]/Synocourier fest im Workflow zu stehen – kommt laut Nutzer aufs selbe hinaus, keine Änderung nötig.
- **Zu beachten:** Toolchain/Zielplattform sind weiterhin auf Stand Mai 2023 (SDK 33); Schritt C (Toolchain) und D (Android 17) wurden noch nicht begonnen. Build 35 (14.12.2026) war ein bewusster Testrelease unter der alten App-ID/Versionsbezeichnung, kein regulärer Release; Build 45 (15.12.2026) ebenso ein bewusster Testrelease, diesmal unter der neuen App-ID; Build 50 (15.12.2026) war der oben beschriebene unbeabsichtigte Release.

## Schritte
Status: ☐ offen · ◐ in Arbeit · ☑ erledigt

### A. Build wieder grün
- ☑ A1 Ersten CI-Lauf abgewartet: rot wie vermutet, Fehler „Android Gradle plugin requires Java 17 to run. You are currently using Java 11.“
- ☑ A2 Workflow repariert: `setup-java` auf JDK 17 gestellt. Build grün (Lauf #6, Commit `142903c`).
- ☑ A3 `actions/upload-artifact@v4` ergänzt (Debug-APK, Commit `1b290b0e`). CI grün (Lauf #19, Nutzer bestätigt).
- ☑ A4 `ci-logs`-Mechanismus repariert (Commit `d31fc79`). CI grün (Build #30, Nutzer bestätigt).
- ☑ A5 Release-Signierschlüssel (DSK, Secrets `DSK_SIGNING`/`ANDROID_KEYSTORE_PASSWORD`/`ANDROID_KEY_ALIAS`/`ANDROID_KEY_PASSWORD`) eingebunden, genauso wie bei [[shade]]/Synocourier (`app/build.gradle`: Commit `db9af694`; Workflow: Commit `3c2d411`). CI grün (Build #30, Nutzer bestätigt).
- ☑ A6 **Veröffentlichungsweg** eingerichtet (Commit `259e5e6`): Job `publish-release`, GitHub Release + `Chialya/FDroid-Repository` + F-Droid-Index-Dispatch. Versionsbezeichnung dazu am 15.12.2026 korrigiert (Commits `bf29dcb`/`3b57342`), CI grün (Build #39, Nutzer bestätigt).
- ☑ A7 Release-Variante nur noch bei Veröffentlichungsabsicht bauen (Commit `27412a6`). Per Testrelease Build 45 bestätigt (15.12.2026, Nutzer). **Abgelöst von A9** (gleiche Grundidee, aber neuer, robusterer Mechanismus).
- ☑ A8 `FDroid-Repository` auf den App-ID-Wechsel nachgezogen (Commits `34f9ffd`/`d2a4f4b`). Per Testrelease Build 45 bestätigt (15.12.2026, Nutzer): App erscheint bei F-Droid unter neuer App-ID.
- ◐ A9 CI-Trigger auf explizite, exklusive Schalter umgestellt: kein Build bei normalem Push/Upload; Debug nur per eigener Commit-Zeile `Build-Mode: debug`; Release nur per manuellem „Run workflow“-Lauf; Debug/Release schließen sich im selben Lauf aus (Commits `0a6624a`→`cb72599`→`f68030e`). Technisch umgesetzt und per Code-Review plausibel, aber **noch nicht durch einen echten CI-Lauf bestätigt** (nächster normaler Push sollte gar nichts auslösen; nächster Debug-Test braucht eine Commit-Nachricht mit eigener Zeile `Build-Mode: debug`). Außerdem steht noch das manuelle Aufräumen des versehentlichen Builds 50 aus (siehe „Aktueller Zustand“).

### B. Währungsrechner reparieren (eigentlicher Funktionsfehler)
- ☑ B1 Kursdienst gewählt: Frankfurter v1 (siehe Entscheidungen).
- ☑ B2 Basis-URL in `Data.kt` auf `https://api.frankfurter.dev/v1/` umgestellt. CI grün (Commit `367e4fe`), vom Nutzer bestätigt.
- ☑ B3 Fehler behoben: Absturz bei Fehlerantwort, falsches Datumsformat. CI grün (Commit `45d2f60`, Lauf #11), per Gerätetest bestätigt.
- ◐ B4 Quellenhinweis Teil 1 (`826d55b5`) + Teil 2 (`20ca51d3`/`c603525a`/`dbc6d57f`/`08eef2b0`) im Code umgesetzt. CI grün (Lauf #27, Nutzer bestätigt). Gerätetest steht noch aus.
- ◐ B5 EUR-Fix im Code umgesetzt (Commit `0745ab14`), CI grün (Lauf #19). Gerätetest steht noch aus.
- ☐ B6 **Neu (Wunsch des Nutzers):** Kurse sollen schon im Release-Build enthalten sein. Grobidee: CI holt beim Bauen aktuelle Kurse und legt sie als Asset in der APK ab; App lädt diese Datei nur beim allerersten Start. Noch nicht begonnen.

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

### E. Fork-Identität und Veröffentlichung
- ☐ E1 `README.md`: Links/Badges auf das eigene Repo, Hinweis „Fork von …“, Lizenz bleibt GPL-3.0. Noch offen.
- ☑ E2 App-ID: `de.dasuku.calculator_inator` (siehe Entscheidungen, 15.12.2026; per Testrelease Build 45 bestätigt).
- ☑ E3 Release-Weg: `Chialya/FDroid-Repository`, siehe A6/A8 (15.12.2026; per Testrelease Build 45 bestätigt).

### F. Feature-/Fehler-Liste (kein akuter Handlungsbedarf, nur gesammelt)
- ☐ F1 Optischer Fehler im Währungsrechner: Anzeige von `currencySpinner2` (Position 2) rutscht nach Auswahl über den Such-Dialog teils unter den Swap-Button. Details und Fix-Idee in `CLAUDE_WISSEN.md`, Abschnitt „Bekannte Fehler“.
- ◐ F2 `CurrentVersion`/`CurrentVersionCode` in F-Droid-Metadatendateien wurden vom `publish-fdroid.yml`-Workflow nie auf `main` zurückgeschrieben (betraf Calculator-inator, [[shade]] und Synocourier gleichermaßen, gemeinsamer Workflow). Fix umgesetzt (Commit `d6b444d` in `FDroid-Repository`), Bestätigung erst beim jeweils nächsten echten Release jeder App. Siehe „Aktueller Zustand“.

## Fortschritt
| Datum | Punkt | Commit | Build | Gerätetest |
|---|---|---|---|---|
| 14.12.2026 | Analyse Android 17, Dateien angelegt, Plan erstellt | – | – | – |
| 14.12.2026 | B1 Kursdienst Frankfurter gewählt | – | – | – |
| 14.12.2026 | A1 erster CI-Lauf: rot, JDK-Fehler wie vermutet | `47b2250` | rot | – |
| 14.12.2026 | A2 Workflow auf JDK 17 umgestellt, zusätzlich `ci-logs`-Branch für Fehlerlogs eingerichtet | `142903c` | grün | – |
| 14.12.2026 | B2 Währungsrechner auf Frankfurter v1 umgestellt | `367e4fe` | grün (Nutzer bestätigt) | – |
| 14.12.2026 | B3 Zwei Codefehler behoben (Absturz bei Fehlerantwort, Datumsformat) | `45d2f60` | grün (Nutzer bestätigt, Lauf #11) | – |
| 14.12.2026 | Gerätetest: App stürzt nicht ab, Umrechnung funktioniert. Zwei neue Fehler gefunden: EUR fehlt (B5), Position-2-Anzeige rutscht (F1) | – | – | teilweise erfolgreich |
| 14.12.2026 | A3 CI lädt Debug-APK als Artifact hoch; B5 EUR-Fix; B4 Teil 1 Quellenlink korrigiert | `1b290b0e`/`0745ab14`/`826d55b5` | grün (Lauf #19, Nutzer bestätigt) | – |
| 14.12.2026 | B4 Teil 2: Hinweistext/Offline-Warnung unter dem Ergebnisfeld | `20ca51d3`/`c603525a`/`dbc6d57f`/`08eef2b0` | grün (Lauf #27, Nutzer bestätigt) | – |
| 14.12.2026 | A4 ci-logs-Mechanismus repariert | `d31fc79` | grün (Build #30, Nutzer bestätigt) | – |
| 14.12.2026 | A5 Release-Signierschlüssel (DSK) eingebunden: `app/build.gradle` liest Keystore aus CI-Secrets | `db9af694` (build.gradle), `3c2d411` (Workflow) | grün (Build #30, Nutzer bestätigt) | – |
| 14.12.2026 | A6 Veröffentlichungsweg eingerichtet: `publish-release`-Job (GitHub Release + FDroid-Repository + Index-Dispatch) | `259e5e6` | – | – |
| 14.12.2026 | Testweise ausgelöst: Build 35 veröffentlicht (bewusster Test der FDroid-Anbindung, laut Nutzer) | – | grün | – |
| 15.12.2026 | Toten `IssueTracker`-Link in F-Droid-Metadaten entfernt (im Repo `FDroid-Repository`) | `2cb76a7` (in `FDroid-Repository`) | – | – |
| 15.12.2026 | Versionsbezeichnung auf „Build ## (Datum Uhrzeit)“ umgestellt (App + Release-Titel) | `bf29dcb` (build.gradle), `3b57342` (Workflow) | grün (Build #39, Nutzer bestätigt) | – |
| 15.12.2026 | App-ID geändert auf `de.dasuku.calculator_inator` (build.gradle + F-Droid-Metadatendatei umbenannt) | `0493d442` (build.gradle), `0cd5883`/`cfde569` (FDroid-Repository) | grün (Build #45, Nutzer bestätigt) | – |
| 15.12.2026 | A7 Release-Variante nur noch bei Veröffentlichungsabsicht bauen (IS_RELEASE) | `27412a6` | grün (Build #45, Nutzer bestätigt) | – |
| 15.12.2026 | A8 `FDroid-Repository`-Workflow und ausgeliefertes Repo auf neue App-ID nachgezogen | `34f9ffd`/`d2a4f4b` (beide in `FDroid-Repository`) | grün (Build #45, Nutzer bestätigt) | – |
| 15.12.2026 | Testrelease ausgelöst und erfolgreich: Build 45 bei F-Droid sichtbar, neue App-ID + Release-nur-bei-Bedarf + F-Droid-Index gemeinsam bestätigt | `a9ec04c` (Trigger) → GitHub-Release `calculator-inator-build-45` | grün (Nutzer bestätigt) | – |
| 15.12.2026 | F2 behoben: Metadaten-Update wird jetzt nach `main` zurückgeschrieben (in `FDroid-Repository`); geprüft, dass derselbe Fehler auch Shade/Synocourier betraf (gemeinsamer Workflow deckt beide mit ab) | `d6b444d` (in `FDroid-Repository`) | noch nicht getestet | – |
| 15.12.2026 | Tippfehler `AutoName` → `Name` in Synocourier-Metadaten behoben (auf Nutzerauftrag „eindeutige Fehler generell bereinigen“) | `f2cecc6` (in `FDroid-Repository`) | – | – |
| 15.12.2026 | A9 Versuch 1: `paths-ignore` auf `**/*.md` (kein Build bei reinen Markdown-Pushes) | `0a6624a` | grün (lief durch, da eigener Commit selbst .yml änderte) | – |
| 15.12.2026 | A9 Versuch 2: explizite Modi `debug`/`release`/`none` per Commit-Text bzw. Dropdown – **Nebenwirkung:** Commit-Nachricht erklärte `[publish-release]` im Fließtext und löste dadurch selbst einen Release aus | `cb72599` | **ungewollt veröffentlicht als Build 50** – Nutzer muss Tag/Release in beiden Repos noch löschen | – |
| 15.12.2026 | A9 Versuch 3 (aktueller Stand): Release nur noch per manuellem Workflow-Lauf, Debug nur per eigener exakter Commit-Zeile `Build-Mode: debug` | `f68030e` | noch nicht per echtem CI-Lauf bestätigt | – |
