# Calculator-inator – Ziel, Status und Modernisierungsplan

## Ziel
Die App wird technisch modernisiert und bleibt funktional/optisch möglichst nah am bisherigen Calculator-inator.
- Programmiersprache: Kotlin (bereits vollständig Kotlin; siehe Bestandsaufnahme unten).
- Zielplattform: mindestens Android 16 (API 36), bevorzugt Android 17 (API 37).
- `compileSdk 37` und `targetSdk 37` sind gesetzt und erfolgreich gebaut.
- `minSdk 21` bleibt zunächst erhalten. Das Ziel Android 16/17 bedeutet ausdrücklich nicht, ältere Android-Versionen aus der Unterstützung zu entfernen.
- Keine unnötige Neuentwicklung oder Architektur-Umbauten. Bestehende Funktionen, App-ID, Signatur und F-Droid-Veröffentlichung bleiben erhalten.

## Aktueller Stand (16.12.2026)
- Wechselkursabrufe sind ausschließlich manuell. Kein Netzwerkzugriff beim App-Start, beim Öffnen des Umrechners oder nach 24 Stunden; der 24-Stunden-Wert steuert nur die rote Anzeige.
- Fork von `prathameshmm02/Calculator-inator`, GPL-3.0, Basis `cba0d5a` (09.05.2023).
- Aktueller gültiger und vom Nutzer installierter/getesteter Release: Build 50.
- App-ID: `de.dasuku.calculator_inator`; Quellcode-Namespace: `com.inator.calculator`.
- Frankfurter v1 ist der Kursdienst; gespeicherte Kurse ermöglichen Offline-Nutzung.
- F3 Quellenhinweis behoben und gepusht: Commit `46299fd` (Ursache: `textColorSecondary` ist eine `ColorStateList`, keine direkt nutzbare Farbe). Offline-Verhalten noch separat testen.
- EUR ist in der Währungsliste vorhanden (Gerätetest bestätigt).
- Zuletzt erfolgreich gebaut: AGP 8.13.2, Gradle 8.13, Kotlin 2.2.21, KSP 2.2.21-2.0.4, Room 2.7.2 und `compileSdk 36` (Debug-CI-Lauf 49673886211).
- Aktuelle stabile Toolchain: AGP 9.5.3, Gradle 9.6.0, integriertes Kotlin (KGP 2.2.10) und KSP 2.3.15. AGP 9.6.0 ist noch nicht stabil veröffentlicht (nur 9.6.0-alpha09); die versuchsweise Umstellung wurde wegen fehlendem Maven-Artefakt zurückgenommen. Kein Alpha-Einsatz.
- `compileSdk 37` und Android-17-SDK-Installation sind mit Debug-Build #92 (Run-ID `49682299367`, Commit `56dd0cc6`) erfolgreich validiert. `targetSdk 37` wurde mit Commit `d5ae2018` gesetzt; Debug-Build #93 (Run-ID `49682978353`) erfolgreich und installiert. Der Nutzer meldet den Android-17-Gerätetest als unauffällig; Rechner, Umrechner, Einstellungen, Tastatur und weitere Funktionen laufen nach bisheriger Prüfung. `minSdk 21` bleibt erhalten. Edge-to-Edge und die statischen Android-17-Prüfungen sind abgeschlossen.
- Widget-Kontrast: Build #77 zeigt nach Gerätetest weiße Zahlen. Die Tasten-/Displayfarbe wird zusätzlich per `RemoteViews.setTextColor()` gesetzt.
- Debug-Updateproblem erkannt: CI hatte den DSK-Schlüssel nur für Releases vorbereitet. Debug-APKs nutzten daher pro Runner einen anderen temporären Android-Debug-Schlüssel und waren zwischen CI-Läufen nicht aktualisierbar. Workflow korrigiert: Debug und Release verwenden denselben dauerhaften DSK-Schlüssel. Build #78 muss installiert werden; wegen des Signaturwechsels gegenüber #77 ist dafür einmalig eine Neuinstallation nötig. Danach sollten Debug-Updates direkt funktionieren.
- Bekannte offene Punkte: F1 Spinner-Position im Währungsumrechner; B6 aktuelle Wechselkurse möglichst im Release-Build mitliefern; E1 README-Badges und Links korrigieren.

## Bestandsaufnahme
- Repository-Baum enthält **40 Kotlin-Dateien und keine Java-Quelldateien**. Eine Java-zu-Kotlin-Massenmigration ist daher nicht erforderlich.
- Ausgangsbasis vor der Modernisierung: AGP 8.0.1, Gradle 8.0, Kotlin 1.8.21, KSP 1.8.21-1.0.11 und Java-/JVM-Ziel 11.
- Bibliotheksupdates: Core 1.17.0 (#97), AppCompat 1.7.1 (#99), Preference KTX 1.2.1 (#100), Material 1.13.0 (Fehler aus #102 behoben, #105 und #106 erfolgreich) sowie Retrofit 3.0.0 (#107 erfolgreich). `minSdk 21` bleibt unverändert. ConstraintLayout 2.2.2 ist mit `minSdk 21` und Debug-Build #109 erfolgreich validiert. Lifecycle 2.6.1 bleibt wegen minSdk 21 vorerst bestehen; Coroutines wurde auf 1.10.2 aktualisiert. mXparser wurde wegen seiner nichtkommerziellen Dual-Lizenz vollständig entfernt und durch EvalEx 3.8.0 (Apache-2.0) ersetzt. Rechner, Umrechner und Widget wurden migriert; Debug-Build #112 ist erfolgreich. Der Gerätetest der Rechenfunktionen wurde nach Build #113 vom Nutzer als unauffällig bestätigt.
- CI verwendet JDK 17. Debug-Builds werden über die exakte Commit-Zeile ausgelöst; Releases ausschließlich manuell über „Run workflow“.

## Modernisierungsplan

Status: ☐ offen · ◐ in Arbeit · ☑ erledigt

### 1. Build-Basis
- ☑ 1.1 Bestandsaufnahme: Quellsprachen, Gradle-Konfiguration, CI und Android-SDK-Ziele geprüft.
- ☑ 1.2 Erste Toolchain-Stufe: AGP 8.13.2, Gradle 8.13, Kotlin 2.2.21, KSP 2.2.21-2.0.4 und Java/JVM 17; Debug-CI erfolgreich.
- ☑ 1.3 Room auf 2.7.2 aktualisiert und `compileSdk 36` gesetzt; Debug-CI erfolgreich.
- ☑ 1.4 Migration auf AGP 9.5.3, Gradle 9.6.0, integriertes Kotlin und KSP 2.3.15; Debug-CI erfolgreich.
- ☐ 1.5 AGP 9.6.0 erst nach stabiler Veröffentlichung übernehmen. Derzeit ist nur 9.6.0-alpha09 verfügbar; AGP 9.5.3 / Gradle 9.6.0 bleiben aktiv.

### 2. Android 16 als Mindestziel
- ☑ 2.1 `compileSdk 36` gesetzt und im Debug-CI-Lauf 49673886211 erfolgreich gebaut.
- ☑ 2.2 `targetSdk 36` gesetzt; Debug-CI-Lauf #70 (49676998945) erfolgreich. Geräte-Verhaltensprüfung folgt nach den Insets-Anpassungen.
- ☑ 2.3 Edge-to-Edge und Window-Insets umgesetzt: MainActivity und SettingsActivity behandeln Systemleisten-Insets am jeweiligen Activity-Root; Fragment-Inhalte liegen innerhalb des gepaddeten Main-Roots. Debug-CI-Lauf #72 (49677634459) erfolgreich.
- ☑ 2.4 Statische Prüfung abgeschlossen: Manifest ohne Orientierungs-/Aspect-Ratio-Sperren, `allowBackup=true` ohne eigene Backup-Regeldatei; keine eigenen alten Back-Callbacks. Widget ist horizontal/vertikal skalierbar und nutzt ab API 23 immutable PendingIntents. Praktische Funktionsprüfung folgt mit 2.5.
- ☑ 2.5 Debug-Build und Gerätetest auf Pixel 7 / Android 17 erfolgreich: Insets, alle drei Bereiche, Tastatur, Einstellungen und Zurück-Geste geprüft. Widget-Kontrast nach Build #77 ebenfalls vom Nutzer bestätigt (weiße Zahlen).

### 3. Android 17 als bevorzugtes Ziel
- ☑ 3.1 Stabile AGP-Version mit API-37-Unterstützung ausgewählt: AGP 9.5.3.
- ☑ 3.2 `compileSdk 37` gesetzt; SDK-Installation, Gradle/KSP-Auflösung und Debug-Build #92 (49682299367) erfolgreich.
- ☑ 3.3 `targetSdk 37` gesetzt (Commit `d5ae2018`); Debug-Build #93 (Run-ID `49682978353`) erfolgreich und installiert. Statische Vorprüfung der Android-17-Verhaltensänderungen abgeschlossen.
- ☑ 3.4 Android-17-Gerätetest vom Nutzer als unauffällig bestätigt; keine ungewöhnlichen Verhaltensänderungen festgestellt.
- ☑ 3.5 Debug-Build für `compileSdk 37` und `targetSdk 37` erfolgreich; Installation auf Android 17 bestätigt.

### 4. Kotlin und Architektur
- ◐ 4.1 Kotlin-Codeprüfung läuft. Veralteter `RecyclerView.ViewHolder.adapterPosition`-Zugriff im Verlauf wurde durch `bindingAdapterPosition` mit `NO_POSITION`-Prüfung ersetzt. Die Verlaufabfrage sortiert Einträge nun explizit nach ihrer automatisch vergebenen ID, damit Datumsgruppen eine stabile chronologische Reihenfolge erhalten (Debug-Build #161 erfolgreich). Der Verlauf-Adapter aktualisiert seine interne Liste mit `mapTo` ohne zusätzliche Zwischenliste. Ungenutzte Swipe-Verwaltung, Divider-Hilfsfunktion und TextView-Import wurden entfernt (Debug-Build #163 erfolgreich). In der Swipe-Hilfe wurde zusätzlich eine vertauschte Bedingung korrigiert, die Wischaktionen auf Verlaufseinträgen blockierte; die Positionsabfrage nutzt jetzt bindingAdapterPosition mit NO_POSITION-Schutz (Debug-Build #164 erfolgreich). Der SlidingPane-Listener wird nur einmal registriert und Menüanbieter sind an den View-Lifecycle gebunden (Debug-Build #165 erfolgreich). Die Verlaufspanel-Animation und Back-Navigation wurden in #167 korrigiert und vom Nutzer erfolgreich getestet. #168 entfernt die manuell erzeugte zweite HistoryViewModel-Instanz; Verlaufseinträge werden über ein Repository im viewModelScope des CalculatorInputViewModel gespeichert. #169 korrigiert die Rückmeldung behandelter Activity-Menüaktionen. In #170 wird nicht implementiertes Drag-and-drop im Verlauf deaktiviert. Der Gerätetest deckte anschließend auf, dass der zweite Swipe als Löschbestätigung nicht erkennbar war und neue LiveData-Emissionen den lokalen Markierungszustand zurücksetzten. #171 hatte eine explizite DELETE-Aktion neben UNDO ergänzt. Das vereinfachte Löschkonzept ist mit Debug-Build #174 vom Nutzer erfolgreich getestet: Ein Wisch nach links markiert den Eintrag als „Removed“ und startet eine 5-Sekunden-Frist; UNDO bricht die Löschung ab. Ohne Rückgängig wird automatisch aus Room gelöscht. Beim Einklappen des Historienfeldes werden alle noch vorgemerkten Einträge sofort gelöscht. Neue Room-Emissionen erhalten die Markierung und setzen den Timer nicht zurück. Die Room-Singleton-Initialisierung prüft die Instanz auch innerhalb des Synchronisationsblocks erneut, um parallele Mehrfachinitialisierung zu verhindern (Debug-Build #166 erfolgreich). Widget-Rücktaste #114 und Parser-Unit-Tests #122 erfolgreich; Die automatische Kursaktualisierung wurde vollständig entfernt. Wechselkurse werden ausschließlich manuell über „Aktualisieren“ abgerufen; die Fußzeile zeigt Anbieter und letzten erfolgreichen Abrufzeitpunkt, ab 24 Stunden rot, mit sichtbarem Ladezustand sowie Erfolgs-/Fehlermeldung. Kurs-, Preference- und Converter-Repository nutzen thread-sichere Singleton-Initialisierung mit `applicationContext` (`b86ede15`, `b6364dd`, `46cfaae`). Gerätetest #157 zeigte drei Lücken: Gruppierung muss ab 1.000 greifen, ein zweiter Dezimaltrenner darf nicht im Feld verbleiben, und die Eingabe-/Ergebnisanzeige muss immer mindestens zwei Nachkommastellen zeigen. Folgekorrektur: Punkt und Komma werden als lokale Dezimaltrennzeichen normalisiert; ein zweites Zeichen wird direkt per InputFilter verworfen. Gruppierung samt mindestens zwei Nachkommastellen erfolgt beim Fokusverlust und in berechneten Ergebnissen. Ein Hintergrundtipp löst den Fokus und schließt die Tastatur.
- ◐ 4.2 Nur dort modernisieren, wo es Stabilität, Wartbarkeit oder Android-Kompatibilität verbessert; keine pauschale Neuschreibung. SlidingPaneLayout-Listener und Menüanbieter wurden mit #165 an den View-Lifecycle angepasst. Gerätetest zeigte drei zusammenhängende Fehler am Verlaufspanel: Back-Callback wurde nach einmaligem Schließen entfernt und der interne Offen-Zustand blieb falsch. #167 synchronisiert den Zustand in den Animationsmethoden, verhindert konkurrierende Panel-Animatoren und delegiert Back bei geschlossenen Panels an die Activity.
- ☑ 4.3 Coroutines auf 1.10.2 aktualisiert (`c5b484e2`); diese Linie basiert auf Kotlin 2.1.0 und ist mit dem integrierten KGP 2.2.10 kompatibel. Debug-Build #133 und Coroutines-Build #134 erfolgreich. Coroutines 1.11.0 bleibt bis zu einer passenden stabilen Kotlin/AGP-Kombination zurückgestellt. Lifecycle bleibt vorerst 2.6.1, da minSdk 21 bei neueren AndroidX-Artefakten nicht gesichert ist.
- ◐ 4.4 Room-Datenbank und Verlauf nach relevanten Updates testen. Verlauf-Swipe, automatische Löschung nach fünf Sekunden, UNDO und Sofortlöschung beim Einklappen sind mit Debug-Build #174 auf dem Gerät erfolgreich bestätigt; weitere Room-Funktionen bleiben im Rahmen der Abschlussprüfung zu kontrollieren.
- ☑ 4.5 Jetifier entfernt (`79b6dd7`), Debug-Build #145 erfolgreich. Die Rückkehr zu AGP-Defaults für Ressourcen-IDs ist mit Debug-Build #154 erfolgreich; `colorOnPrimary` wird explizit aus Material, `colorPrimary` aus AppCompat referenziert. R8-Full-Mode bleibt separat zu prüfen.

### 5. Bibliotheken und Abschluss
- ☑ 5.1 AndroidX Core 1.17.0 (Commit `945848e3`, Debug #97 erfolgreich), AppCompat 1.7.1 (Commit `f0cf862c`, Debug #99 erfolgreich) und Preference KTX 1.2.1 (Commit `98cfafa6`, Debug #100 erfolgreich). Neuere AndroidX-Versionen werden nur übernommen, wenn `minSdk 21` nachweislich unterstützt bleibt.
- ◐ 5.2 Material 1.13.0 (#105/#106), Retrofit/Gson 3.0.0 (#107), ConstraintLayout 2.2.2 (#109) und EvalEx 3.8.0 (#112) sind erfolgreich gebaut. mXparser wurde entfernt. Room 2.7.2 bleibt wegen `minSdk 21` zunächst bestehen. Lifecycle und Coroutines weiter auf minSdk-/Toolchain-Kompatibilität prüfen.
- ◐ 5.3 Lizenz-/F-Droid-Verträglichkeit prüfen: mXparser wurde durch EvalEx 3.8.0 (Apache-2.0) ersetzt. Die übrigen direkten und transitiven Abhängigkeiten sowie deren Lizenzhinweise bleiben zu prüfen.
- ☐ 5.4 Unit-Tests, Lint, Debug- und Release-Build erfolgreich durchlaufen lassen.
- ◐ 5.5 Parser-Migration auf dem Gerät nach Build #113 als unauffällig bestätigt; automatische Parser-Unit-Tests in Commit `8dde20f` durch Debug-Build #122 erfolgreich. Offline-Test steht noch aus.

### 6. Weitere offene Projektpunkte
- ◐ F1 EUR/USD-Defaults und Fallback alter gespeicherter Währungen wurden in #145 vom Nutzer erfolgreich getestet. Das Layout des Währungsumrechners wird nach #177 anhand des Gerätetests kompakter untereinander angeordnet; die Tauschfunktion entfällt. #154 bestätigte die Eingabe von Punkt/Komma nach KeyListener-Fix; #157 bestätigte automatische Gruppierung, zeigte aber fehlende Gruppierung ab 1.000, verzögerte Validierung und inkonsistente Nachkommastellen. Korrektur mit lokaler Dezimalzeichen-Normalisierung, sofortiger Zurückweisung eines zweiten Trennzeichens, Gruppierung ab 1.000, mindestens zwei Nachkommastellen und Hintergrund-Tap zum Fokusverlust ist in Arbeit.
- ◐ B6 `app/src/main/assets/initial_exchange_rates.json` enthält einen gültigen Frankfurter-Fallback für Offline-Erststarts; `Data` übernimmt ihn nur bei leerem lokalem Cache. Beim manuellen Release wird dieselbe Datei vor dem Build mit aktuellen API-Daten überschrieben. Debug-Build #136 und Folge-Build #137 prüfen Code/Asset; Release-Pfad bleibt ohne ausdrückliche Freigabe ungetestet.
- ☑ A9 Debug-Trigger durch den erfolgreichen Debug-CI-Lauf 49673886211 bestätigt.
- ☑ E1 README-Badges und GitHub-Links auf `Chialya/Calculator-inator` sowie den eigenen F-Droid-Repository-Endpunkt umgestellt.

## Vorgehen
- Jeder technische Schritt bleibt klein und erhält einen eigenen Commit.
- Nach jedem Schritt einen Debug-Build auslösen und CI-Ergebnis prüfen; Releases nur manuell und nur nach ausdrücklicher Veröffentlichungsentscheidung.
- Bibliotheksversionen vor jedem Schritt aktuell recherchieren und Kompatibilität prüfen.
- Build-Erfolg oder Gerätetests erst als bestätigt markieren, wenn der Nutzer das Ergebnis geprüft hat.

- #181 verursachte einen Laufzeitabsturz direkt nach App-Start. Verdächtige neue XML-Theme-Referenz `android:textColor="?attr/rateInfoErrorColor"` aus dem Fußzeilen-Container entfernt; die Farbe wird weiterhin unmittelbar nach dem Binden der View durch `updateRateInfo()` gesetzt. Build-/Gerätetest erforderlich.

- #183 korrigiert die Erststart-Fußzeile: `_date` aus dem Offline-Asset ist kein erfolgreicher Abrufzeitpunkt; nur `_updated_at` zählt. Ohne manuellen Abruf erscheint „Noch nie aktualisiert“ rot. Textfarben werden direkt über Material-3-Theme-Farben aufgelöst. Debug-Build/Gerätetest ausstehend.
