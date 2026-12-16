# Calculator-inator – Projektwissen

Ergänzung zu `CLAUDE_PLAN.md`: technisches Wissen und Prüfergebnisse, ohne CI/Release (siehe `CLAUDE_CI.md`). Stand 15.12.2026.

## Herkunft
- Fork von `prathameshmm02/Calculator-inator`, GPL-3.0. Gemeinsame Basis `cba0d5a` (09.05.2023, „Upgrade to AGP 8.x“), danach nur Doku-Commits.
- Original: letzte Version 1.3.0 (März 2023), seit Mai 2023 keine Code-Commits, Renovate-PRs offen, Repo laut Drittseite archiviert. Grund für das Ende nicht dokumentiert.
- `README.md` verweist noch auf Badges, Releases und F-Droid-Eintrag des Originals (Schritt E1, noch offen).

## Build und Toolchain (alt)
- **App-ID (15.12.2026 geändert, Commit `0493d442`):** `com.inator.calculator` → `de.dasuku.calculator_inator` (Debug automatisch `.debug`-Suffix, siehe Entscheidung E2 in `CLAUDE_PLAN.md`). Das Quellcode-Package (`namespace` in `app/build.gradle`) bleibt bewusst `com.inator.calculator` – nur die nach außen sichtbare App-ID hat sich geändert, keine Kotlin-Dateien wurden verschoben. Android-App-IDs erlauben keine Bindestriche (nur Buchstaben/Ziffern/Unterstrich je Segment), deshalb Unterstrich statt des ursprünglich gewünschten `calculator-inator`.
- **Versionsbezeichnung (15.12.2026 umgestellt, Commits `bf29dcb`/`3b57342`, per Build #39 bestätigt):** `versionCode`/`versionName` sind nicht mehr statisch `7`/`1.3.0`. `app/build.gradle` liest stattdessen `ANDROID_VERSION_CODE`/`ANDROID_VERSION_NAME` aus der Umgebung; die CI setzt `ANDROID_VERSION_CODE` auf `github.run_number` und `ANDROID_VERSION_NAME` auf `Build <run_number> (<Datum Uhrzeit Europe/Berlin>)`. Lokale Builds ohne diese Variablen fallen auf `7`/`1.3.0-dev` zurück. Derselbe Text wird als Job-Output `version_name` auch für den Titel des GitHub-Release verwendet.
- `compileSdk 33`, `targetSdk 33`, `minSdk 21`, Java/JVM 11 (Toolchain 11), ViewBinding an.
- Gradle-Wrapper 8.0, AGP 8.0.1, Kotlin 1.8.21, KSP 1.8.21-1.0.11, Plugin `com.github.ben-manes.versions` 0.46.0.
- Bibliotheken: AppCompat 1.6.1, core-ktx 1.10.0, ConstraintLayout 2.1.4, Material 1.9.0, Room 2.5.1 (KSP), Lifecycle 2.6.1, Coroutines 1.7.0, Retrofit 2.9.0 + converter-gson, Preference-ktx 1.2.0, mXparser 5.2.1.
- Release: R8 `minifyEnabled` + `shrinkResources`.
- Wurzelordner: `.github`, `app`, `fastlane`, `gradle`, `renovate.json`, `LICENSE`, `README.md`.

## Architektur
- Paket `com.inator.calculator`: `activities`, `adapters`, `extensions`, `fragments`, `helper`, `model`, `prefs`, `repository`, `util`, `viewmodel`, `views`, `widget`, dazu `App.kt`. (Quellcode-Package unverändert, siehe App-ID oben.)
- `MainActivity`: ViewPager2 mit drei Fragmenten (Rechner, Umrechner, Währung) und Tab-Leiste; Verlauf über `HistoryViewModel`. Wischen nur, wenn `smallestScreenWidthDp > 400` oder Querformat.
- Manifest: nur Berechtigung `INTERNET`, `allowBackup=true`, `MainActivity` (exportiert, `singleTop`, Splash-Theme), `SettingsActivity`, Widget-Receiver `CalcWidget`.
- Widget `CalcWidget`: reine Text-/Button-RemoteViews ohne Bitmaps; PendingIntents mit `FLAG_IMMUTABLE`; Zustand in SharedPreferences `WidgetInput`.
- Einheitenumrechner (`ConverterRepository`): Faktoren aus String-Arrays in `res`, Temperatur separat gerechnet; keine Netzwerkabhängigkeit.
- Währungs-Dropdowns (`CurrencyFragment`, `views/SearchableSpinner.kt`, `adapters/SpinnerAdapter.kt`): eigene Such-Auswahl (Dialog mit Filter statt Standard-Dropdown), Layout der Einträge in `res/layout/item_spinner.xml` (Flagge + Text).

## Währungsumrechnung (`repository/Data.kt`)
- Die Singleton-Erzeugung von `Data` nutzt `@Volatile` und Double-Checked Locking innerhalb von `synchronized`; der gespeicherte Context ist `applicationContext` (Commit `b86ede15`). Das verhindert parallele Mehrfachinitialisierung und hält keine Activity-Referenz.
- `app/src/main/assets/initial_exchange_rates.json` ist der Fallback für Erststarts ohne lokalen Kurscache. `Data.getExchangeRatesFromPreferences()` lädt ihn nur, wenn `_base`/`_date` fehlen. Der manuelle Release-Workflow überschreibt diese Datei vor `assembleRelease` mit validierten aktuellen Daten von Frankfurter v1. Debug-Builds verwenden den eingecheckten Snapshot. Der API-Datensatz enthält `base`, `date` und ein `rates`-Objekt; `CurrencyDeserializer` verarbeitet dieses Format.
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
- `CalcWidget.onReceive`, Aktion `BACKSPACE` bei leerer Eingabe: Der frühere `substring(0, -1)`-Fehler wurde mit Commit `c214ccfa` behoben. Die Eingabe wird jetzt null-sicher mit `orEmpty().dropLast(1)` gekürzt.
- **Euro fehlt in der Währungsliste (gefunden beim Gerätetest 14.12.2026, noch nicht behoben):** `JsonPlaceholderApi.getCurrency()` ruft `latest` ohne `base`-Parameter auf, Frankfurter nimmt dann automatisch EUR als Basis. Die Basiswährung selbst taucht in `rates` nie auf, deshalb fehlt EUR immer in beiden Dropdowns. Vorgeschlagene Lösung (Freigabe steht noch aus): in `Data.kt`, `saveExchangeRates()`, die Basiswährung zusätzlich mit Kurs `1.0` abspeichern.
- **F1 – Position des zweiten Währungsfelds:** In `fragment_currency.xml` ist `currencySpinner2` mit `app:layout_constraintVertical_bias="0"` oben am verfügbaren Bereich verankert (Commit `3c035372`). Dadurch soll es nicht mehr mittig in den begrenzten Freiraum rutschen und mit dem Swap-Button überlappen. Gerätetest steht noch aus.


## PreferenceRepository
- Singleton-Initialisierung ist ebenfalls mit `@Volatile`, Double-Checked Locking und `applicationContext` abgesichert (Commit `b6364dd`). Neue Installationen erhalten EUR und USD als Standardwährungen, da Frankfurter v1 diese beiden Kurse liefert; die alten Defaults AED/AFN waren im aktuellen Frankfurter-Datensatz nicht enthalten.
- `CurrencyFragment.selectSavedCurrency()` prüft, ob gespeicherte Währungscodes noch im aktuellen Frankfurter-Datensatz vorhanden sind. Fehlende/alte Codes wie AED/AFN werden für die Spinner-Anzeige auf EUR bzw. USD zurückgeführt (Commit `f859270`).
- Dezimale Währungseingaben akzeptieren Komma und Punkt. `String.toDecimalValue()` normalisiert Komma intern auf Punkt; `Double.formatCurrencyAmount()` formatiert Ergebnisse mit der Gerätesprache (in Deutschland Komma). Dadurch werden Eingaben wie `12,34` und `12.34` sofort berechnet, während die Ausgabe lokal formatiert bleibt. Tests liegen in `CurrencyDecimalInputTest`.


## Wechselkurs-Aktualisierung (manuell)
- Es gibt keinerlei automatische Netzwerkabrufe. Aktualisierung ausschließlich über den klickbaren Fußzeilentext „Aktualisieren“.
- `Data.saveExchangeRates()` speichert bei erfolgreichem API-Abruf zusätzlich `_updated_at` (Unix-Millisekunden); Fehler verändern den Zeitstempel nicht. Der Asset-Fallback setzt keinen Abrufzeitpunkt. `_date` allein ist kein Nachweis einer Aktualisierung, da es auch aus dem mitgelieferten Offline-Asset stammt. Für die Fußzeile zählt ausschließlich `_updated_at`.
- Die Fußzeile zeigt Anbieter und Datum/Uhrzeit des letzten erfolgreichen manuellen Abrufs. Anbieter und Beschriftung sind statische XML-TextViews; ohne `_updated_at` zeigt der Datums-TextView „Noch nie aktualisiert“ in Rot. `_date` aus dem Offline-Asset darf nicht als Abrufzeitpunkt interpretiert werden. Farben werden zur Laufzeit direkt über Material-3 `colorError` bzw. `colorOnSurfaceVariant` gesetzt; keine Theme-Attributreferenz im XML. Ab 24 Stunden wird der Zeitstempel rot markiert, ohne Abruf auszulösen.
- Während des Abrufs werden „Läuft …“ und ein Fortschrittsbalken angezeigt; Erfolg/Fehler wird per Snackbar bestätigt. Der Erststart-Hinweis ist im XML vorinitialisiert und hängt nicht von einem Aufruf von `updateRateInfo()` ab.

## ConverterRepository
- `ConverterRepository` verwendet eine `@Volatile`-Singleton-Referenz mit Double-Checked Locking und speichert nur `applicationContext.resources`, keine Activity-Referenz. So wird die Initialisierung bei parallelen Zugriffen abgesichert.


## RecyclerView / Verlauf
- Der Verlauf-Adapter aktualisiert seine interne Liste mit `mapTo` ohne zusätzliche Zwischenliste. Ungenutzte Swipe-Verwaltung, Divider-Hilfsfunktion und TextView-Import wurden entfernt (Debug-Build #163 erfolgreich). In `SwipeItemTouchHelper` war die Bedingung in `getSwipeDirs()` umgekehrt: Verlaufseinträge waren dadurch nicht wischbar. Die Bedingung ist korrigiert; `onSwiped()` verwendet nun `bindingAdapterPosition` und ignoriert `NO_POSITION`.
- `HistoryAdapter.ContentViewHolder` verwendet `bindingAdapterPosition` statt des veralteten `adapterPosition` und ignoriert Klicks bei `RecyclerView.NO_POSITION` (Build #160 erfolgreich).
- `HistoryDao.getHistory()` sortiert die Einträge explizit mit `ORDER BY eid ASC`. Die automatisch steigende Primärschlüssel-ID bildet die Einfügereihenfolge ab und verhindert, dass die Datumsgruppierung von einer nicht garantierten SQLite-Reihenfolge abhängt (Debug-Build #161 erfolgreich).


## Room / Singleton-Initialisierung
- `AppDatabase.getDatabase()` verwendet `@Volatile` und Double-Checked Locking. Die zweite Prüfung von `INSTANCE` erfolgt innerhalb von `synchronized`, sodass parallele Erstzugriffe nicht nacheinander mehrere Room-Datenbankinstanzen erzeugen (Debug-Build #166 erfolgreich).
- `CalculatorInputViewModel` verwendet für neue Verlaufseinträge direkt ein `HistoryRepository` und startet den Insert im eigenen `viewModelScope` auf `Dispatchers.IO`. Es erzeugt kein zweites, manuell verwaltetes `HistoryViewModel` mehr. Dadurch bleibt die Coroutine-Lifecycle-Verantwortung beim tatsächlich durch den ViewModelProvider verwalteten ViewModel (Debug-Build #168 erfolgreich und vom Nutzer bestätigt).


## Verlauf – Swipe- und Löschverhalten
- Ein horizontaler Swipe nach links markiert den Eintrag als „Removed“ und startet eine automatische Löschfrist von fünf Sekunden. `UNDO` bricht die vorgemerkte Löschung ab. Läuft die Frist ab, wird der Datensatz über Room gelöscht. Wird das Historienfeld vorher eingeklappt, werden alle vorgemerkten Einträge sofort gelöscht.
- `HistoryAdapter.updateList()` bewahrt den temporären Markierungszustand anhand der History-ID über neue Room-Emissionen hinweg. Der Timer wird dadurch nicht unbeabsichtigt zurückgesetzt. Das vollständige Verhalten wurde mit Debug-Build #174 vom Nutzer auf dem Gerät erfolgreich getestet.

## Verlauf – Swipe-Verhalten
- `SwipeItemTouchHelper` erlaubt ausschließlich den implementierten horizontalen Swipe (`START`). Drag-and-drop war zuvor über `UP`/`DOWN` freigeschaltet, `onMove()` änderte aber die Adapterliste nicht. Nicht implementiertes Verschieben ist daher deaktiviert; `onMove()` meldet keine erfolgreiche Bewegung mehr.

## Activity-Menü
- `MainActivity.onCreateOptionsMenu()` gibt nach dem Inflaten des Menüs `true` zurück.
- `onOptionsItemSelected()` gibt für die beiden tatsächlich behandelten Menüaktionen explizit `true` zurück und delegiert unbekannte IDs an `super`. Damit wird die Menüaktion korrekt als verarbeitet markiert.

## Verlaufspanel / Zurück-Navigation
- `DraggablePanel` muss `isOpen` in `smoothPanelOpen()` und `smoothPanelClose()` selbst aktualisieren, damit Gesten und Zurück-Navigation denselben Zustand sehen. Ein Zurück-Callback darf sich nach dem ersten Schließen nicht dauerhaft mit `remove()` entfernen.
- Panel-Animationen werden zentral verwaltet; vor einer neuen Animation wird eine eventuell laufende abgebrochen, damit schnelle Folgeaktionen keine konkurrierenden Animator-Updates erzeugen.
- Back-Verhalten: offenes Verlaufspanel schließen; andernfalls offenes SlidingPane schließen; wenn beide geschlossen sind, Back an Activity/System delegieren.
- Gerätetest Build #165: Back klappte den Verlauf ohne sichtbare Animation ein; nach vorherigem Ausfahren per Wischgeste führte ein Griff-Tap das Panel sofort vollständig aus; ein weiteres Back beendete die App. Korrektur in Commit #167, Gerätetest vom Nutzer vollständig erfolgreich bestätigt.
