# Calculator-inator – Projektwissen

Ergänzung zu `CLAUDE_PLAN.md`: technisches Wissen und Prüfergebnisse. Stand 15.12.2026.

## Herkunft
- Fork von `prathameshmm02/Calculator-inator`, GPL-3.0. Gemeinsame Basis `cba0d5a` (09.05.2023, „Upgrade to AGP 8.x“), danach nur Doku-Commits.
- Original: letzte Version 1.3.0 (März 2023), seit Mai 2023 keine Code-Commits, Renovate-PRs offen, Repo laut Drittseite archiviert. Grund für das Ende nicht dokumentiert.
- `README.md` verweist noch auf Badges, Releases und F-Droid-Eintrag des Originals (Schritt E1, noch offen).

## Build und Toolchain (alt)
- App-ID `com.inator.calculator` (Debug `.debug`), bleibt so (Entscheidung E2, siehe `CLAUDE_PLAN.md`).
- **Versionsbezeichnung (15.12.2026 umgestellt, Commits `bf29dcb`/`3b57342`):** `versionCode`/`versionName` sind nicht mehr statisch `7`/`1.3.0` (das war identisch zum unveränderten Original). `app/build.gradle` liest stattdessen `ANDROID_VERSION_CODE`/`ANDROID_VERSION_NAME` aus der Umgebung; die CI setzt `ANDROID_VERSION_CODE` auf `github.run_number` und `ANDROID_VERSION_NAME` auf `Build <run_number> (<Datum Uhrzeit Europe/Berlin>)`. Lokale Builds ohne diese Variablen fallen auf `7`/`1.3.0-dev` zurück. Derselbe Text wird als Job-Output `version_name` auch für den Titel des GitHub-Release verwendet (siehe Veröffentlichung unten), damit App und Release gleich heißen.
- `compileSdk 33`, `targetSdk 33`, `minSdk 21`, Java/JVM 11 (Toolchain 11), ViewBinding an.
- Gradle-Wrapper 8.0, AGP 8.0.1, Kotlin 1.8.21, KSP 1.8.21-1.0.11, Plugin `com.github.ben-manes.versions` 0.46.0.
- Bibliotheken: AppCompat 1.6.1, core-ktx 1.10.0, ConstraintLayout 2.1.4, Material 1.9.0, Room 2.5.1 (KSP), Lifecycle 2.6.1, Coroutines 1.7.0, Retrofit 2.9.0 + converter-gson, Preference-ktx 1.2.0, mXparser 5.2.1.
- Release: R8 `minifyEnabled` + `shrinkResources`.
- **Signatur (14.12.2026 reintegriert, `app/build.gradle`: Commit `db9af694`, Workflow: Commit `3c2d411`):** DSK-Schlüssel über Secrets, Alias `synocourier` – derselbe gemeinsame Schlüssel wie bei [[shade]] und Synocourier. CI entschlüsselt `DSK_SIGNING` (Base64-`.jks`) in einen temporären Pfad, prüft ihn per `keytool` und übergibt ihn über die Umgebungsvariablen `ANDROID_KEYSTORE_PATH`/`ANDROID_KEYSTORE_PASSWORD`/`ANDROID_KEY_ALIAS`/`ANDROID_KEY_PASSWORD` an Gradle. In `app/build.gradle` signiert `signingConfigs.release` damit, sofern `ANDROID_KEYSTORE_PATH` gesetzt ist und die Datei existiert; sonst (lokaler Build) Fallback auf `secure.properties` im Wurzelordner, falls vorhanden. Secrets nie auslesen oder ausgeben. Repository-Secrets: `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`, `DSK_SIGNING`, `FDROID_REPO_TOKEN`. Hinweis: hier liegt `ANDROID_KEY_ALIAS` selbst als Secret vor, bei [[shade]]/Synocourier steht der Alias fest im Workflow – laut Nutzer (15.12.2026) technisch unterschiedlich umgesetzt, läuft aber auf denselben Alias/Schlüssel hinaus. Keine Vereinheitlichung nötig.
- Wurzelordner: `.github`, `app`, `fastlane`, `gradle`, `renovate.json`, `LICENSE`, `README.md`.

## Veröffentlichung (A6, 14./15.12.2026)
- CI-Workflow hat einen zweiten Job `publish-release` (Commit `259e5e6`), der nur läuft bei `workflow_dispatch` (Haken „release“) oder wenn die Commit-Message `[publish-release]` enthält – nicht bei jedem normalen Push.
- Veröffentlicht die signierte Release-APK als GitHub-Release in `Chialya/Calculator-inator` **und**, über das Secret `FDROID_REPO_TOKEN`, im gemeinsamen Repo `Chialya/FDroid-Repository` (wie bei [[shade]]/Synocourier), und stößt dort per `repository_dispatch` (`event_type=calculator-inator-apk-ready`) die Aktualisierung des F-Droid-Index an.
- F-Droid-Metadaten liegen in `FDroid-Repository/fdroid/metadata/com.inator.calculator.yml`. **Korrektur 15.12.2026 (Commit `2cb76a7` in `FDroid-Repository`):** Feld `IssueTracker` zeigte auf `.../Calculator-inator/issues`, obwohl Issues in diesem Repo deaktiviert sind (410-Fehler, siehe unten) – entfernt, kein Ersatzlink vorhanden.
- **Build 35 (14.12.2026) war ein bewusster Testrelease** des Nutzers, um die Anbindung an die alternative Paketquelle zu prüfen, kein regulärer Release. Veröffentlicht mit der damals noch statischen Versionsbezeichnung `versionCode 7`/`versionName 1.3.0`; seit 15.12.2026 durch die dynamische Versionsbezeichnung ersetzt (siehe oben).
- App-ID (`com.inator.calculator`) und Release-Weg sind damit entschieden (E2/E3), siehe `CLAUDE_PLAN.md`.

## CI (`.github/workflows/android.yml`)
- Push/PR auf `main`, `ubuntu-latest`, `actions/checkout@v3`, `setup-java@v3`, `./gradlew build`.
- **Fix 14.12.2026 (A1/A2 erledigt):** Erster Lauf (JDK 11) schlug wie erwartet fehl: „Android Gradle plugin requires Java 17 to run. You are currently using Java 11.“ Behoben durch `java-version: '17'` in `setup-java`. Lauf #6 (Commit `142903c`) danach grün. `checkout`/`setup-java` sind weiterhin auf `@v3` (veraltet, Warnung), Umstellung auf aktuelle Versionen noch offen (gehört in Schritt C).
- **A3 (erledigt, Commit `1b290b0e`):** CI lud bisher keine installierbare Datei hoch (nur Kompilier-Check). Schritt `actions/upload-artifact@v4` ergänzt, lädt Debug-APK (`app/build/outputs/apk/debug/*.apk`) als Artifact „debug-apk“ hoch.
- **A5 (erledigt, Commit `3c2d411`):** Zusätzlich lädt CI jetzt die signierte Release-APK (`app/build/outputs/apk/release/*.apk`) als Artifact „release-apk“ hoch (siehe Signatur oben).
- **CI-Fehlerlogs auslesen (für neue Chats ohne Claude Code):** Die GitHub-Schnittstelle für Claude Chat kann keine Actions-Logs/Checks lesen. Der Workflow schreibt deshalb bei `if: failure()` die letzten 200 Zeilen von `build.log` zusätzlich in `ci-last-error.log` auf dem eigenen, von `on: push` ausgenommenen Branch `ci-logs` (verhindert Endlosschleife) und committet/pusht das dorthin (`permissions: contents: write`). Lesbar ohne Login über `get_file_contents` mit `ref: refs/heads/ci-logs`, Pfad `ci-last-error.log`. Wichtig: die Datei wird nur bei einem Fehlschlag überschrieben – ein unverändertes `ci-last-error.log` ist also ein Hinweis auf einen grünen Lauf, aber kein Beleg dafür, dass der Lauf überhaupt schon durch ist.
- **A4 (erledigt, Commit `d31fc79`):** Der Schritt „Build-Fehler auf ci-logs committen“ brach bisher ab, wenn `build.log` fehlte (Fehlschlag vor dem Gradle-Build) – wegen der von GitHub Actions standardmäßig gesetzten Shell-Option `-e` (errexit) lief dann auch `git push` nie. Behoben durch `set +e` am Anfang des Schritts und eine Existenzprüfung von `build.log`.
- **A6:** siehe Abschnitt „Veröffentlichung“ oben.
- Issues sind im Repo deaktiviert (ausprobiert, 410-Fehler) – kein Weg für Fehlerberichte.

## Architektur
- Paket `com.inator.calculator`: `activities`, `adapters`, `extensions`, `fragments`, `helper`, `model`, `prefs`, `repository`, `util`, `viewmodel`, `views`, `widget`, dazu `App.kt`.
- `MainActivity`: ViewPager2 mit drei Fragmenten (Rechner, Umrechner, Währung) und Tab-Leiste; Verlauf über `HistoryViewModel`. Wischen nur, wenn `smallestScreenWidthDp > 400` oder Querformat.
- Manifest: nur Berechtigung `INTERNET`, `allowBackup=true`, `MainActivity` (exportiert, `singleTop`, Splash-Theme), `SettingsActivity`, Widget-Receiver `CalcWidget`.
- Widget `CalcWidget`: reine Text-/Button-RemoteViews ohne Bitmaps; PendingIntents mit `FLAG_IMMUTABLE`; Zustand in SharedPreferences `WidgetInput`.
- Einheitenumrechner (`ConverterRepository`): Faktoren aus String-Arrays in `res`, Temperatur separat gerechnet; keine Netzwerkabhängigkeit.
- Währungs-Dropdowns (`CurrencyFragment`, `views/SearchableSpinner.kt`, `adapters/SpinnerAdapter.kt`): eigene Such-Auswahl (Dialog mit Filter statt Standard-Dropdown), Layout der Einträge in `res/layout/item_spinner.xml` (Flagge + Text).

## Währungsumrechnung (`repository/Data.kt`)
- **Stand 14.12.2026 (B2+B3 erledigt per CI/Gerät bestätigt, Lauf #11, Commit `45d2f60`):** Retrofit-Basis umgestellt auf `https://api.frankfurter.dev/v1/` (Frankfurter, kein Schlüssel nötig), Aufruf weiterhin `GET latest`. Antwortformat `{amount, base, date, rates}` entspricht bis auf das fehlende Feld `success` dem alten Schema. `CurrencyDeserializer` liest `success` nur noch, wenn im JSON vorhanden (Default `true`). Kurse weiterhin in SharedPreferences `Exchange-Rates`.
- Frankfurter v2 (`/v2/rates`) wurde geprüft und verworfen: liefert ein Array einzelner Datensätze statt eines `rates`-Objekts, hätte Modell und Deserializer deutlich größer umgebaut. v1 gilt laut Frankfurter-Doku als „deprecated zugunsten v2“, bleibt aber unbegrenzt verfügbar.
- **B3 (behoben, auf Gerät bestätigt):** `response.body()!!` ersetzt durch Prüfung auf `response.isSuccessful` und Body ungleich `null`; bei Fehler jetzt `doOnComplete(false)` statt Absturz. Lesen des gespeicherten Datums von `yyyy-MM-DD` auf `yyyy-MM-dd` korrigiert. App stürzt nicht mehr ab, Umrechnung funktioniert (Gerätetest 14.12.2026: 1 USD → 1,43 CAD).
- **Noch offen (B4 Gerätetest):** Quellenhinweis/Offline-Warnung im Code umgesetzt, aber noch nicht am Gerät bestätigt.

## Eignung für Android 17 (API 37)
- **Laufen unter Android 17:** wahrscheinlich ja (Ziel 33, nur „alle Apps“-Änderungen greifen). Nicht auf einem Gerät getestet.
- **Nur bei Ziel 37 (Android-Doku):** RemoteViews-Speicherlimit (Widget ohne Bitmaps, unkritisch); Reflection auf `static final` wirft Exception (keine gesehen); ECH für TLS (nur wenn Bibliothek und Server es können); Berechtigung für lokales Netzwerk (nicht genutzt); lock-freie `MessageQueue`; Certificate Transparency standardmäßig an.
- **Aufwand bei Ziel 37:** `compileSdk 37` und neuere Versionen von AGP, Gradle, Kotlin, KSP, Room, Material.
- **Edge-to-Edge (eigenes Wissen):** seit Ziel 35 erzwungen; `MainActivity` setzt keine Insets.
- **Nicht geprüft:** Layouts, Themes/Styles, `SettingsActivity`, Fragmente (UI), `fastlane`, restlicher Code, Verwendung der Zurück-Taste.

## Bekannte Fehler
- `CalcWidget.onReceive`, Aktion `BACKSPACE` bei leerer Eingabe: `input?.substring(0, input.length - 1)` ergibt `substring(0, -1)` und wirft vermutlich eine Exception. Noch offen, gehört in Schritt D4.
- **Euro fehlt in der Währungsliste (gefunden beim Gerätetest 14.12.2026, noch nicht behoben):** `JsonPlaceholderApi.getCurrency()` ruft `latest` ohne `base`-Parameter auf, Frankfurter nimmt dann automatisch EUR als Basis. Die Basiswährung selbst taucht in `rates` nie auf, deshalb fehlt EUR immer in beiden Dropdowns. Vorgeschlagene Lösung (Freigabe steht noch aus): in `Data.kt`, `saveExchangeRates()`, die Basiswährung zusätzlich mit Kurs `1.0` abspeichern.
- **Anzeige von `currencySpinner2` rutscht teils unter den Swap-Button (gefunden beim Gerätetest 14.12.2026, auf Feature-Liste verschoben, nicht behoben):** In `fragment_currency.xml` hat `currencySpinner2` `wrap_content`-Höhe und ist oben (an `change`/Swap-FAB) wie unten (an `textInputLayout`) verankert; ConstraintLayout zentriert die Ansicht dann standardmäßig im verfügbaren Freiraum statt sie fest zu positionieren. Der Swap-Button ist im XML *nach* `currencySpinner2` deklariert und zeichnet sich bei Überlappung darüber. Möglicher Fix: `app:layout_constraintVertical_bias="0"` auf `currencySpinner2`. Rein kosmetisch, kein Absturz.
