# Calculator-inator – Projektwissen

Ergänzung zu `CLAUDE_PLAN.md`: technisches Wissen und Prüfergebnisse. Stand 14.12.2026 (per Lesezugriff erhoben, nichts gebaut oder getestet).

## Herkunft
- Fork von `prathameshmm02/Calculator-inator`, GPL-3.0. Gemeinsame Basis `cba0d5a` (09.05.2023, „Upgrade to AGP 8.x“), danach nur Doku-Commits.
- Original: letzte Version 1.3.0 (März 2023), seit Mai 2023 keine Code-Commits, Renovate-PRs offen, Repo laut Drittseite archiviert. Grund für das Ende nicht dokumentiert.
- `README.md` verweist noch auf Badges, Releases und F-Droid-Eintrag des Originals.

## Build und Toolchain (alt)
- App-ID `com.inator.calculator` (Debug `.debug`), `versionCode 7`, `versionName 1.3.0`.
- `compileSdk 33`, `targetSdk 33`, `minSdk 21`, Java/JVM 11 (Toolchain 11), ViewBinding an.
- Gradle-Wrapper 8.0, AGP 8.0.1, Kotlin 1.8.21, KSP 1.8.21-1.0.11, Plugin `com.github.ben-manes.versions` 0.46.0.
- Bibliotheken: AppCompat 1.6.1, core-ktx 1.10.0, ConstraintLayout 2.1.4, Material 1.9.0, Room 2.5.1 (KSP), Lifecycle 2.6.1, Coroutines 1.7.0, Retrofit 2.9.0 + converter-gson, Preference-ktx 1.2.0, mXparser 5.2.1.
- Release: R8 `minifyEnabled` + `shrinkResources`; Signatur nur, wenn `secure.properties` im Wurzelordner existiert (Schlüsselwerte nie auslesen oder ausgeben).
- CI `.github/workflows/android.yml`: bei Push/PR auf `main`, `ubuntu-latest`, `actions/checkout@v3`, `setup-java@v3` mit JDK 11 (temurin), `./gradlew build`. Verdacht: AGP 8.x verlangt JDK 17 → CI vermutlich rot (ungeprüft).
- Wurzelordner: `.github`, `app`, `fastlane`, `gradle`, `renovate.json`, `LICENSE`, `README.md`.

## Architektur
- Paket `com.inator.calculator`: `activities`, `adapters`, `extensions`, `fragments`, `helper`, `model`, `prefs`, `repository`, `util`, `viewmodel`, `views`, `widget`, dazu `App.kt`.
- `MainActivity`: ViewPager2 mit drei Fragmenten (Rechner, Umrechner, Währung) und Tab-Leiste; Verlauf über `HistoryViewModel`. Wischen nur, wenn `smallestScreenWidthDp > 400` oder Querformat.
- Manifest: nur Berechtigung `INTERNET`, `allowBackup=true`, `MainActivity` (exportiert, `singleTop`, Splash-Theme), `SettingsActivity`, Widget-Receiver `CalcWidget`.
- Widget `CalcWidget`: reine Text-/Button-RemoteViews ohne Bitmaps; PendingIntents mit `FLAG_IMMUTABLE`; Zustand in SharedPreferences `WidgetInput`.
- Einheitenumrechner (`ConverterRepository`): Faktoren aus String-Arrays in `res`, Temperatur separat gerechnet; keine Netzwerkabhängigkeit.

## Währungsumrechnung (`repository/Data.kt`)
- Retrofit-Basis `https://api.exchangerate.host/`, Aufruf `GET latest`; `CurrencyDeserializer` erwartet Felder `success`, `base`, `date`, `rates`. Kurse in SharedPreferences `Exchange-Rates`.
- `exchangerate.host` verlangt laut Drittquellen inzwischen einen Zugangsschlüssel (Fehler `missing_access_key`), Endpunkt heißt dort `/live`. Die App sendet keinen Schlüssel → Umrechnung vermutlich seit Jahren defekt. Nicht in der App getestet.
- Fehler: `response.body()!!` ohne Prüfung auf Erfolg/Null (Absturz bei Fehlerantwort). Kurse werden mit `yyyy-MM-dd` gespeichert, aber mit `yyyy-MM-DD` gelesen (`DD` = Tag im Jahr) → falsches Datum.

## Eignung für Android 17 (API 37)
- **Laufen unter Android 17:** wahrscheinlich ja (Ziel 33, nur „alle Apps“-Änderungen greifen). Nicht auf einem Gerät getestet.
- **Nur bei Ziel 37 (Android-Doku):** RemoteViews-Speicherlimit (Widget ohne Bitmaps, unkritisch); Reflection auf `static final` wirft Exception (keine gesehen); ECH für TLS (nur wenn Bibliothek und Server es können); Berechtigung für lokales Netzwerk (nicht genutzt); lock-freie `MessageQueue`; Certificate Transparency standardmäßig an.
- **Aufwand bei Ziel 37:** `compileSdk 37` und neuere Versionen von AGP, Gradle, Kotlin, KSP, Room, Material.
- **Edge-to-Edge (eigenes Wissen):** seit Ziel 35 erzwungen; `MainActivity` setzt keine Insets.
- **Nicht geprüft:** Layouts, Themes/Styles, `SettingsActivity`, Fragmente (UI), `fastlane`, restlicher Code, Verwendung der Zurück-Taste.

## Bekannte Fehler (unabhängig von Android 17)
- `CalcWidget.onReceive`, Aktion `BACKSPACE` bei leerer Eingabe: `input?.substring(0, input.length - 1)` ergibt `substring(0, -1)` und wirft vermutlich eine Exception.
- Währung: siehe oben (Absturz bei Fehlerantwort, Datumsformat).
