# Projektwissen

## Architektur
- Paket `com.inator.calculator`, App-ID `de.dasuku.calculator_inator` (Debug: `.debug`). Unterstrich, da Bindestrich unzulässig.
- `MainActivity` mit ViewPager2: Rechner, Maßeinheiten, Währungen. Settings = eigene `SettingsActivity`.
- JDK 21 für Gradle/CI/Robolectric 4.18.1; Java-Ziel 17.

## Währungen
- Frankfurter v1 (`api.frankfurter.dev/v1/latest`), kein Schlüssel. v1 trotz „deprecated“, da Format fast unverändert.
- Abruf nur manuell; Kurse in SharedPreferences, offline weiter nutzbar. Nur `_updated_at` belegt erfolgreichen Abruf (Asset-Datum zählt nicht).
- Asset `initial_exchange_rates.json` nur bei leerem Cache; Release lädt aktuelle Kurse in den Release-Source-Set, Debug bleibt offline.

## Design
- Zwei Modi, Form identisch, nur Farben verschieden. Standard nach Installation: Design Legacy, Theme Systemstandard (nur in M3 sichtbar).
- **Grundsatz:** Form zentral in `styles.xml`/`dimens.xml`, Farben nur über Theme-Attribute (`?colorPrimary`, `?colorOnSurface` …). Legacy = eigenes Theme `Theme.Calculator.Legacy` in `values/themes.xml`. Keine festen Farben im Kotlin-Code (Ausnahme: Seite 1, s. u.).
- **Material 3:** nur Dynamic Color (`Base.Theme.Calculator`, parent `Theme.Material3.DynamicColors.DayNight`), Light/Dark über `values-night`. Keine statischen Paletten mehr.
- Eigene Theme-Attribute (`attrs.xml`) für Stellen, an denen Legacy feste Werte behält: `historyTextColor`, `historyHighlightColor`, `calcSpinnerStyle`. Wischen zum Löschen: `historySwipeColor`/`historySwipeIconColor` = Error/OnError in beiden Designs, mit Mülleimer. M3-Wert = Theme-Farbe, Legacy-Wert = alter Festwert.
- Widget und Splash folgen immer M3 (Profilfarben), unabhängig vom App-Design.
- **Legacy:** erzwingt Dark Mode; Farben: Fläche `#1b1b1e`, Text `#fefefe`, Primary/Outline `#acc7ff`, OnPrimary `#17427f`.
- Seite 2/3: Eingabefelder `Widget.Calculator.TextInputLayout.OutlinedBox` (Ecken `field_corner_radius` 16 dp, Fokus 3 dp). Chips `Widget.Material3.Chip.Assist.Inator` (aktiv: Primary/OnPrimary, sonst OnSurface, Rand Outline). Einheiten-Auswahl `item_unit_spinner` = Höhe/Schrift wie `item_spinner`.
- Seite 1 (Rechner) + Tab-Leiste: Legacy-Farben noch im Kotlin-Code (`CalculatorFragment`, `MainActivity`); auf Nutzerwunsch vorerst unverändert. Unterer Tastenblock `#44474f`, erweiterte Operationen `#acc7ff`/`#17427f`. Hochformat-Trennlinie 56,65 %.
- Kursdatum grün `#43A047` (alle Modi einheitlich) / rot veraltet.
- Schrift: Poppins lokal (`res/font/poppins.ttf`), Lizenz `licenses/Poppins-OFL.txt` + Kopie in `assets/licenses/`. Kein Fontprovider.
- Standardwerte: Maßeinheiten `0.0` (XML; ViewModel-Ausgaben ohne Startwert); Währung `0,00`/`0.00` je nach Locale.
- Pixel 7 nutzt im Querformat `layout-sw400dp-land` – Layout-IDs in allen Varianten gleich halten.

## Lange Zahlen
- `util/NumberDisplay.kt`: Ergebnisse gemäß Einstellung `display_precision` (Kurz = 2 Nachkommastellen, Normal = 10 sig. Stellen, Standard; Maximal = 68). Reihenfolge: Periode 2× mit Überstrich → Rundung → × 10ⁿ. Periode nur erkannt, wenn das Ergebnis die volle EvalEx-Genauigkeit (68) ausschöpft; Umrechner (Double) daher nur Rundung/× 10ⁿ.
- Rechner: nach „=“ steht die gekürzte Anzeige in der Eingabe; das ViewModel merkt sich den exakten Wert und rechnet damit weiter. `toExpression` versteht „×10ⁿ“. Langes Drücken kopiert den exakten Wert.
- `util/TextFit.kt` `LineFitter`: Schrift in Stufen für 1/2/3 Zeilen, kleiner nicht, danach vertikal scrollen. Rechner: Feldhöhe aus Layout; Umrechner/Währung: Bezug = 1 Zeile in voller Größe.

## Crash-Protokoll
- `CrashLogHandler` (in `App.onCreate`): ein Bericht via MediaStore.Downloads nach `Downloads/Calculator-inator`, max. 12.000 Zeichen (Zeit, Version, Gerät, API, Stacktrace). Keine Nutzerdaten. Danach Original-Handler.

## Tests
- Room: In-Memory-DB je Test. `HistoryDao.insert` liefert `Unit`, ID nicht im Entity → aus Abfrage lesen.

## Lizenz/F-Droid
- Flaggen und Vektorgrafiken aus GPL-3.0-Upstream.
- `dependenciesInfo` in APK/AAB ausgeschaltet (F-Droid-Pflicht).
- Offizielles F-Droid-Hauptrepo: braucht Versionsnummern im Repo (`versionCode`/`versionName` fest in `app/build.gradle` + Git-Tag), nicht aus CI-Umgebungsvariablen; dazu Build-Rezept in fdroiddata.
