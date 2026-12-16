# Calculator-inator – CI & Veröffentlichung

Ergänzung zu `CLAUDE.md` (Index). Details zu Workflow, Signatur und Release-Weg. Regeln/Entscheidungen siehe `CLAUDE_REGELN.md`, Status siehe `CLAUDE_STATUS.md`.

## Signatur (`app/build.gradle`)
DSK-Schlüssel über Secrets, Alias `synocourier` – derselbe gemeinsame Schlüssel wie bei Shade und Synocourier. CI entschlüsselt `DSK_SIGNING` (Base64-`.jks`) in einen temporären Pfad, prüft ihn per `keytool` und übergibt ihn über die Umgebungsvariablen `ANDROID_KEYSTORE_PATH`/`ANDROID_KEYSTORE_PASSWORD`/`ANDROID_KEY_ALIAS`/`ANDROID_KEY_PASSWORD` an Gradle. `signingConfigs.release` signiert damit, sofern `ANDROID_KEYSTORE_PATH` gesetzt ist und die Datei existiert; sonst (lokaler Build) Fallback auf `secure.properties` im Wurzelordner, falls vorhanden. Secrets nie auslesen oder ausgeben. Repository-Secrets: `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`, `DSK_SIGNING`, `FDROID_REPO_TOKEN`. Hinweis: hier liegt `ANDROID_KEY_ALIAS` selbst als Secret vor, bei Shade/Synocourier steht der Alias fest im Workflow – technisch unterschiedlich umgesetzt, läuft aber auf denselben Alias/Schlüssel hinaus.
**Debug- und Release-Builds werden mit demselben dauerhaften DSK-Schlüssel signiert.** Der CI-Schritt „DSK-Signierschlüssel vorbereiten“ läuft deshalb in beiden Modi. Wichtig: Ohne diesen Schritt würde jeder GitHub-Runner einen eigenen temporären Android-Debug-Key verwenden; APKs verschiedener Läufe könnten dann nicht übereinander installiert werden.

## Wann CI wirklich nötig ist
- Ein Commit löst nicht automatisch einen Build aus. Der Debug-Trigger wird nur gesetzt, wenn ein konkreter Test-/Buildlauf einen relevanten Prüfwert liefert.
- Dokumentationsänderungen: kein Build.
- Codeänderungen: Debug-Build nur, wenn die vorhandenen Tests oder der Debug-Build die betroffene Änderung sinnvoll abdecken. Nicht jede Codeänderung rechtfertigt einen vollständigen Lauf.
- Build-/Workflow-Konfiguration: den gezielten passenden Prüfweg wählen; keinen zusätzlichen Debug-Lauf aus Gewohnheit starten.
- Release-spezifische Änderungen: nicht automatisch zusätzlich Debug bauen. Nach den erforderlichen Vorprüfungen den manuellen Release-Lauf verwenden, wenn genau dieser den relevanten Pfad prüft.
- Vor dem Commit prüfen, ob der Committext versehentlich die exakte Debug-Triggerzeile als eigene Zeile enthält. Diese Zeile nur verwenden, wenn der Debug-Lauf ausdrücklich beabsichtigt ist.

## CI (`.github/workflows/android.yml`)
- Push auf `main` oder manueller „Run workflow“-Lauf (`workflow_dispatch`), `ubuntu-latest`, `actions/checkout@v7`, `setup-java@v6`.
- Ein eigener, erster Job `determine-mode` (ohne Checkout) bestimmt pro Lauf genau einen von drei Modi, Job-Output `mode`:
  - `workflow_dispatch` → `mode` = Auswahl im Dropdown-Input `mode` (`debug` oder `release`).
  - `push` → `mode = debug`, wenn die Commit-Nachricht eine **eigene, exakte Zeile** `Build-Mode: debug` enthält (geprüft per `grep -Eqi '^[[:space:]]*Build-Mode:[[:space:]]*debug[[:space:]]*$'`, verankert auf eine ganze Zeile); sonst `mode = none`. `mode = release` ist über `push` **nie** erreichbar.
  - alles andere → `mode = none`.
- `build`-Job hat `if: needs.determine-mode.outputs.mode != 'none'`, läuft bei `mode=none` gar nicht erst an. `env.IS_RELEASE` = `mode == 'release'`.
- „Build with Gradle“ führt bei `IS_RELEASE=true` `./gradlew assembleRelease testDebugUnitTest lintRelease` aus: Release-APK und Release-Lint plus Unit-Tests über die vorhandene Debug-Testvariante. Der bisher aufgerufene Release-Testtask existiert in diesem Projekt nicht. Bei `false` laufen nur die Debug-Pendants – nie beide Build-Varianten im selben Lauf.
- Nur im Release-Modus lädt ein eigener Schritt vor Gradle `https://api.frankfurter.dev/v1/latest`, validiert `base`/`date`/`rates` und legt die Datei unter `app/src/release/assets/initial_exchange_rates.json` ab. Damit überschreibt der Release-Source-Set den gleichnamigen Main-Asset nur im Release-Artefakt; die eingecheckte Datei unter `app/src/main/assets/` bleibt unverändert und Debug-Builds bleiben offline. `Data.getExchangeRatesFromPreferences()` übernimmt das Asset nur bei leerem lokalem Kurscache.
- R8: EvalEx deklariert `org.projectlombok:lombok` upstream als `provided`; `@lombok.Generated` ist optionale Build-Metadatenklasse und keine App-Laufzeitabhängigkeit. `app/proguard-rules.pro` enthält deshalb ausschließlich `-dontwarn lombok.Generated`, damit R8 die fehlende optionale Annotation nicht als Release-Fehler behandelt. Keine Lombok-Bibliothek in die APK aufnehmen.
- `actions/upload-artifact@v7`: Debug-APK als Artifact „debug-apk“ (nur bei `IS_RELEASE=false`), signierte Release-APK als „release-apk“ (nur bei `IS_RELEASE=true`).
- `publish-release`-Job läuft nur, wenn `determine-mode` den Modus `release` festgestellt hat (ausschließlich manueller Workflow-Lauf, nie über Commit-Nachricht – siehe `CLAUDE_REGELN.md`, Lehre aus Build 50).
- **Lehre aus dem Zwischenfall (15.12.2026):** Da `determine-mode` die rohe Commit-Nachricht nach einer exakten Zeile durchsucht, darf eine Commit-Nachricht, die diesen Mechanismus selbst beschreibt, die Zeichenfolge `Build-Mode: debug` niemals als eigene, alleinstehende Zeile enthalten – sonst wertet der Workflow das als echten Auslöser. Im Fließtext eingebettet (z. B. in Anführungszeichen) ist unkritisch, da `grep` zeilenweise mit `^...$` verankert.
- Der Fehlerlog-Schritt kopiert den Fehlerausschnitt zuerst nach `$RUNNER_TEMP` und setzt anschließend mit `git reset --hard "$GITHUB_SHA"` sowie `git clean -fd` den Checkout zurück, bevor er auf `ci-logs` wechselt. So blockieren Release-generierte Dateien oder Änderungen an getrackten Dateien das Schreiben des Fehlerberichts nicht.
- **CI-Fehlerlogs auslesen (für neue Chats ohne Claude Code):** Die GitHub-Schnittstelle für Claude Chat kann keine Actions-Logs/Checks lesen. Der Workflow schreibt deshalb bei `if: failure()` die letzten 200 Zeilen von `build.log` zusätzlich in `ci-last-error.log` auf dem eigenen, von `on: push` ausgenommenen Branch `ci-logs` und committet/pusht das dorthin. Lesbar ohne Login über `get_file_contents` mit `ref: refs/heads/ci-logs`, Pfad `ci-last-error.log`. Wichtig: die Datei wird nur bei einem Fehlschlag überschrieben – ein unverändertes `ci-last-error.log` ist also ein Hinweis auf einen grünen Lauf, aber kein Beleg, dass der Lauf schon durch ist. Läuft `determine-mode` auf `mode=none`, startet der `build`-Job gar nicht erst, es gibt für diesen Lauf also kein `build.log`/`ci-last-error.log` – das ist dann kein Fehler, sondern der gewünschte Normalfall.
- Issues sind im Repo deaktiviert (410-Fehler) – kein Weg für Fehlerberichte.

## Veröffentlichung
- `publish-release`-Job veröffentlicht die signierte Release-APK als GitHub-Release in `Chialya/Calculator-inator` **und**, über das Secret `FDROID_REPO_TOKEN`, im gemeinsamen Repo `Chialya/FDroid-Repository` (wie bei Shade/Synocourier), und stößt dort per `repository_dispatch` (`event_type=calculator-inator-apk-ready`) die Aktualisierung des F-Droid-Index an.
- F-Droid-Metadaten liegen in `FDroid-Repository/fdroid/metadata/de.dasuku.calculator_inator.yml`.
- `CurrentVersion`/`CurrentVersionCode` wurden früher nie auf `main` zurückgeschrieben (Fix: Commit `d6b444d` in `FDroid-Repository`, betraf auch Shade/Synocourier, gemeinsamer Workflow deckt alle drei ab); Bestätigung steht beim jeweils nächsten echten Release jeder App noch aus.


## Wiederverwendung des Android-SDK
- GitHub-Runner bleiben fluechtig; installierte Pakete werden nach einem Job nicht behalten.
- Der Workflow cached deshalb die installierten SDK-Verzeichnisse (Plattformen, Build-Tools, Platform-Tools und Lizenzen) mit `actions/cache@v4`.
- Cache-Schluessel ist an Ubuntu, Android-37-Preview und Build-Tools 36 gebunden. Nur bei Cache-Miss werden SDK-Pakete und Lizenzen erneut geladen.
- Der vorhandene Gradle-Cache aus `setup-java@v6` bleibt unveraendert aktiv.
- Nach Aenderungen an SDK-Versionen/Komponenten den Cache-Schluessel erhoehen.

- Build #230 hat den neuen Android-SDK-Cache im Cache-Miss-Fall erfolgreich validiert und den Cache erstmalig gespeichert. Der naechste echte Build sollte die SDK-Pakete aus dem Cache wiederherstellen.
