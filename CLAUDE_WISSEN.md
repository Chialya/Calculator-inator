# Calculator-inator – Projektwissen

Ergänzung zu `CLAUDE_PLAN.md`: technisches Wissen und Prüfergebnisse. Stand 14.12.2026 (Erstaufnahme per Lesezugriff, nichts gebaut oder getestet).

## Build und Toolchain (alt)
- App-ID `com.inator.calculator` (Debug `.debug`), `versionCode 7`, `versionName 1.3.0`.
- `compileSdk 33`, `targetSdk 33`, `minSdk 21`, Java/JVM 11, ViewBinding an.
- Top-Level `build.gradle` (Groovy): AGP 8.0.1, Kotlin 1.8.21, KSP 1.8.21-1.0.11, Plugin `com.github.ben-manes.versions` 0.46.0.
- Bibliotheken: AppCompat 1.6.1, core-ktx 1.10.0, ConstraintLayout 2.1.4, Material 1.9.0, Room 2.5.1 (KSP), Lifecycle 2.6.1, Coroutines 1.7.0, Retrofit 2.9.0 + converter-gson, Preference-ktx 1.2.0, mXparser 5.2.1 (Rechenparser).
- Release: R8 `minifyEnabled` + `shrinkResources`; Signatur nur, wenn `secure.properties` im Wurzelordner existiert (Schlüsselwerte nie auslesen oder ausgeben).
- Wurzelordner: `.github`, `app`, `fastlane`, `gradle`, `renovate.json`, `LICENSE`, `README.md`.

## Architektur
- Paket `com.inator.calculator`: `activities`, `adapters`, `extensions`, `fragments`, `helper`, `model`, `prefs`, `repository`, `util`, `viewmodel`, `views`, `widget`, dazu `App.kt`.
- `MainActivity`: ViewPager2 mit drei Fragmenten (Rechner, Umrechner, Währung) und Tab-Leiste; Verlauf über `HistoryViewModel`. Wischen nur, wenn `smallestScreenWidthDp > 400` oder Querformat.
- Manifest: nur Berechtigung `INTERNET`, `allowBackup=true`, `MainActivity` (exportiert, `singleTop`, Splash-Theme), `SettingsActivity`, Widget-Receiver `CalcWidget`.
- Widget `CalcWidget`: reine Text-/Button-RemoteViews ohne Bitmaps; PendingIntents mit `FLAG_IMMUTABLE`; Zustand in SharedPreferences `WidgetInput`.

## Eignung für Android 17 (API 37) – Ergebnis 14.12.2026
- **Laufen unter Android 17:** wahrscheinlich ja. Mit `targetSdk 33` gelten nur die Änderungen für alle Apps, nicht die für Ziel 37. Nicht auf einem Gerät getestet.
- **Änderungen nur für Ziel 37 (aus der Android-Doku):** RemoteViews-Speicherlimit (Widget hat keine Bitmaps, unkritisch); Reflection auf `static final`-Felder wirft Exception (in den gelesenen Dateien keine Reflection gesehen); ECH für TLS (wirkt nur, wenn Bibliothek und Server es unterstützen); neue Berechtigung für lokales Netzwerk (App nutzt sie vermutlich nicht); lock-freie `MessageQueue`; Certificate Transparency standardmäßig an.
- **Aufwand bei Ziel 37:** `compileSdk 37` und passende neuere Versionen von AGP, Gradle, Kotlin, KSP, Room und Material nötig.
- **Edge-to-Edge (eigenes Wissen, nicht aus der Suche):** Seit Ziel 35 erzwungen. `MainActivity` setzt keine Insets, Toolbar und Tab-Leiste würden vermutlich unter die Systemleisten laufen.
- **Nicht geprüft:** Layouts, Themes/Styles, `CurrencyFragment`/Retrofit-Basis-URL und Netzwerkkonfiguration, `.github`-Workflows, `fastlane`, restlicher Code.

## Bekannte Fehler (unabhängig von Android 17)
- `CalcWidget.onReceive`, Aktion `BACKSPACE` bei leerer Eingabe: `input?.substring(0, input.length - 1)` ergibt `substring(0, -1)` und wirft vermutlich eine Exception.
