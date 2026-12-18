# CI & Veröffentlichung

## Signatur
- Gemeinsamer DSK-Schlüssel (Alias `synocourier`, wie Shade/Synocourier) für Debug **und** Release, damit APKs übereinander installierbar sind.
- CI dekodiert Secret `DSK_SIGNING` (Base64-JKS), übergibt via `ANDROID_KEYSTORE_PATH/_PASSWORD`, `ANDROID_KEY_ALIAS/_PASSWORD`. Lokal: Fallback `secure.properties`.
- Secrets: `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`, `DSK_SIGNING`, `FDROID_REPO_TOKEN`. Nie auslesen/ausgeben.

## Workflow `.github/workflows/android.yml`
- Nur `workflow_dispatch` (kein push-Trigger), damit `run_number` = versionCode nur bei echten Builds steigt. Job `determine-mode`: Dropdown `debug`/`release`.
- Push auf main → separater Workflow `commit-check.yml` (eigene Laufnummer, baut nichts). Bei exakter eigener Zeile (grep `^\s*Build-Mode:\s*debug\s*$`) startet er `android.yml` per Dispatch mit `mode=debug`. Release nie per Commit.
- Debug: `assembleDebug` + Tests + Lint → Artifact `debug-apk`.
- Release: lädt Frankfurter-Kurse nach `app/src/release/assets/initial_exchange_rates.json`, dann `assembleRelease testDebugUnitTest lintRelease` → `release-apk` → Job `publish-release`.
- R8 (`app/proguard-rules.pro`): `-dontwarn lombok.Generated`; EvalEx komplett keep (liest Annotationen per Reflection, sonst Crash beim Rechnen im Release); Felder der Gson-Modelle keep. Lombok nie in die APK.
- Kein SDK-Cache: Installation ~8 s, Cache brachte keinen Gewinn.
- Gradle: Abhängigkeiten + Build-Cache über `setup-java` (`cache: gradle`); `org.gradle.caching=true`, `org.gradle.parallel=true`.

## Fehlerlogs lesen
- Bei Fehlschlag: letzte 200 Zeilen von `build.log` → `ci-last-error.log` auf Branch `ci-logs` (vor Branchwechsel `git reset --hard` + `git clean -fd`).
- Nur Gradle-Fehler landen dort; frühere Schritte → Nutzer schickt Screenshot. Unveränderte Datei ≠ Beleg für fertigen Lauf.
- Claude Code (mit `gh api`) kann Debug-Läufe auf beliebigen Branches starten – nur auf ausdrücklichen Wunsch des Nutzers – (`POST actions/workflows/android.yml/dispatches`, `inputs[mode]=debug`) und Logs lesen (`actions/jobs/{id}/logs`). Claude Chat kann das nicht → `ci-logs`. Issues deaktiviert.

## Veröffentlichung
- `publish-release`: GitHub-Release hier und in `Chialya/FDroid-Repository`, dann `repository_dispatch` `calculator-inator-apk-ready`.
- Metadaten: `FDroid-Repository/fdroid/metadata/de.dasuku.calculator_inator.yml` (nur Technik). Texte + Screenshots holt der FDroid-Workflow bei jedem Lauf aus `main` dieses Repos (`fastlane/metadata/android/`).
- Releases nur aus `main` bauen.
- `versionName`/Release-Titel: „Build ## (Datum Uhrzeit)“.
