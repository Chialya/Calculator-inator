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
- Zwei Modi, Form identisch, nur Farben verschieden. Theme-Auswahl (Light/Dark) nur in Material 3.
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

## Crash-Protokoll
- `CrashLogHandler` (in `App.onCreate`): ein Bericht via MediaStore.Downloads nach `Downloads/Calculator-inator`, max. 12.000 Zeichen (Zeit, Version, Gerät, API, Stacktrace). Keine Nutzerdaten. Danach Original-Handler.

## Tests
- Room: In-Memory-DB je Test. `HistoryDao.insert` liefert `Unit`, ID nicht im Entity → aus Abfrage lesen.

## Lizenz/F-Droid
- Flaggen und Vektorgrafiken aus GPL-3.0-Upstream.
- `dependenciesInfo` in APK/AAB ausgeschaltet (F-Droid-Pflicht).
- Offizielles F-Droid-Hauptrepo: braucht Versionsnummern im Repo (`versionCode`/`versionName` fest in `app/build.gradle` + Git-Tag), nicht aus CI-Umgebungsvariablen; dazu Build-Rezept in fdroiddata.
