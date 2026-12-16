# Calculator-inator – Ziel, Status und Modernisierungsplan

## Ziel
Die App wird technisch modernisiert und bleibt funktional/optisch möglichst nah am bisherigen Calculator-inator.
- Programmiersprache: Kotlin (bereits vollständig Kotlin; siehe Bestandsaufnahme unten).
- Zielplattform: mindestens Android 16 (API 36), bevorzugt Android 17 (API 37).
- `compileSdk 37` und `targetSdk 37` sind gesetzt und erfolgreich gebaut.
- `minSdk 21` bleibt zunächst erhalten. Das Ziel Android 16/17 bedeutet ausdrücklich nicht, ältere Android-Versionen aus der Unterstützung zu entfernen.
- Keine unnötige Neuentwicklung oder Architektur-Umbauten. Bestehende Funktionen, App-ID, Signatur und F-Droid-Veröffentlichung bleiben erhalten.

## Aktueller Stand (16.12.2026)
- Fork von `prathameshmm02/Calculator-inator`, GPL-3.0, Basis `cba0d5a` (09.05.2023).
- Aktueller gültiger und vom Nutzer installierter/getesteter Release: Build 50.
- App-ID: `de.dasuku.calculator_inator`; Quellcode-Namespace: `com.inator.calculator`.
- Frankfurter v1 ist der Kursdienst; gespeicherte Kurse ermöglichen Offline-Nutzung.
- F3 Quellenhinweis behoben und gepusht: Commit `46299fd` (Ursache: `textColorSecondary` ist eine `ColorStateList`, keine direkt nutzbare Farbe). Offline-Verhalten noch separat testen.
- EUR ist in der Währungsliste vorhanden (Gerätetest bestätigt).
- Zuletzt erfolgreich gebaut: AGP 8.13.2, Gradle 8.13, Kotlin 2.2.21, KSP 2.2.21-2.0.4, Room 2.7.2 und `compileSdk 36` (Debug-CI-Lauf 49673886211).
- Aktuelle Toolchain-Umstellung: AGP 9.5.3, Gradle 9.6.0, integriertes Kotlin (AGP-Standard KGP 2.2.10) und KSP 2.3.15 sind mit dem letzten Debug-CI-Lauf erfolgreich validiert. BuildConfig ist explizit im App-Modul aktiviert.
- `compileSdk 37` und Android-17-SDK-Installation sind mit Debug-Build #92 (Run-ID `49682299367`, Commit `56dd0cc6`) erfolgreich validiert. `targetSdk 37` wurde mit Commit `d5ae2018` gesetzt; Debug-Build #93 (Run-ID `49682978353`) erfolgreich und installiert. Der Nutzer meldet den Android-17-Gerätetest als unauffällig; Rechner, Umrechner, Einstellungen, Tastatur und weitere Funktionen laufen nach bisheriger Prüfung. `minSdk 21` bleibt erhalten. Edge-to-Edge und die statischen Android-17-Prüfungen sind abgeschlossen.
- Widget-Kontrast: Build #77 zeigt nach Gerätetest weiße Zahlen. Die Tasten-/Displayfarbe wird zusätzlich per `RemoteViews.setTextColor()` gesetzt.
- Debug-Updateproblem erkannt: CI hatte den DSK-Schlüssel nur für Releases vorbereitet. Debug-APKs nutzten daher pro Runner einen anderen temporären Android-Debug-Schlüssel und waren zwischen CI-Läufen nicht aktualisierbar. Workflow korrigiert: Debug und Release verwenden denselben dauerhaften DSK-Schlüssel. Build #78 muss installiert werden; wegen des Signaturwechsels gegenüber #77 ist dafür einmalig eine Neuinstallation nötig. Danach sollten Debug-Updates direkt funktionieren.
- Bekannte offene Punkte: F1 Spinner-Position im Währungsumrechner; B6 aktuelle Wechselkurse möglichst im Release-Build mitliefern; E1 README-Badges und Links korrigieren.

## Bestandsaufnahme
- Repository-Baum enthält **40 Kotlin-Dateien und keine Java-Quelldateien**. Eine Java-zu-Kotlin-Massenmigration ist daher nicht erforderlich.
- Ausgangsbasis vor der Modernisierung: AGP 8.0.1, Gradle 8.0, Kotlin 1.8.21, KSP 1.8.21-1.0.11 und Java-/JVM-Ziel 11.
- Bibliotheksupdates: Core 1.17.0 (#97), AppCompat 1.7.1 (#99), Preference KTX 1.2.1 (#100), Material 1.13.0 (Fehler aus #102 behoben, #105 und #106 erfolgreich) sowie Retrofit 3.0.0 (#107 erfolgreich). `minSdk 21` bleibt unverändert. ConstraintLayout 2.2.2 ist mit `minSdk 21` und Debug-Build #109 erfolgreich validiert. Lifecycle 2.6.1 und Coroutines 1.7.0 sind noch zu prüfen. mXparser 5.2.1 trägt bereits die seit 2024 geltende Dual-Lizenz (nichtkommerzielle Einschränkungen); das ist ein bestehendes Hindernis für eine uneingeschränkt freie F-Droid-Veröffentlichung. Version 6.1.2 behebt zusätzlich einen Parser-DoS/Sicherheitsfehler, wird aber nicht übernommen, bevor mXparser durch eine geeignete freie Alternative ersetzt oder die Lizenzfrage geklärt ist.
- CI verwendet JDK 17. Debug-Builds werden über die exakte Commit-Zeile ausgelöst; Releases ausschließlich manuell über „Run workflow“.

## Modernisierungsplan

Status: ☐ offen · ◐ in Arbeit · ☑ erledigt

### 1. Build-Basis
- ☑ 1.1 Bestandsaufnahme: Quellsprachen, Gradle-Konfiguration, CI und Android-SDK-Ziele geprüft.
- ☑ 1.2 Erste Toolchain-Stufe: AGP 8.13.2, Gradle 8.13, Kotlin 2.2.21, KSP 2.2.21-2.0.4 und Java/JVM 17; Debug-CI erfolgreich.
- ☑ 1.3 Room auf 2.7.2 aktualisiert und `compileSdk 36` gesetzt; Debug-CI erfolgreich.
- ☑ 1.4 Migration auf AGP 9.5.3, Gradle 9.6.0, integriertes Kotlin und KSP 2.3.15; Debug-CI erfolgreich.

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
- ☐ 4.1 Bestehenden Kotlin-Code auf aktuelle Compiler-Warnungen und veraltete Android-/Kotlin-APIs prüfen.
- ☐ 4.2 Nur dort modernisieren, wo es Stabilität, Wartbarkeit oder Android-Kompatibilität verbessert; keine pauschale Neuschreibung.
- ☐ 4.3 Coroutines, Lifecycle, Room/KSP und Netzwerkzugriff auf zueinander passende stabile Versionen aktualisieren. Coroutines-Update benötigt zunächst eine kompatible Kotlin/AGP-Entscheidung.
- ☐ 4.4 Room-Datenbank und Verlauf nach jedem relevanten Update testen.
- ☐ 4.5 Alte Gradle-Properties, Jetifier und nicht mehr benötigte Konfigurationen erst entfernen, wenn nachweislich entbehrlich.

### 5. Bibliotheken und Abschluss
- ☑ 5.1 AndroidX Core 1.17.0 (Commit `945848e3`, Debug #97 erfolgreich), AppCompat 1.7.1 (Commit `f0cf862c`, Debug #99 erfolgreich) und Preference KTX 1.2.1 (Commit `98cfafa6`, Debug #100 erfolgreich). Neuere AndroidX-Versionen werden nur übernommen, wenn `minSdk 21` nachweislich unterstützt bleibt.
- ◐ 5.2 Material 1.13.0 und Retrofit/Gson 3.0.0 sind umgesetzt und erfolgreich gebaut (#105/#106/#107). ConstraintLayout 2.2.2 ist ebenfalls erfolgreich validiert (#109; `minSdk 21` bleibt möglich). Room 2.7.2 bleibt wegen `minSdk 21` zunächst bestehen. Lifecycle und Coroutines weiter auf minSdk-/Toolchain-Kompatibilität prüfen. mXparser 5.2.1 ist bereits dual lizenziert; Ersatz durch eine freie Alternative prüfen. Version 6.1.2 enthält einen zusätzlichen Security-Fix.
- ◐ 5.3 Lizenz-/F-Droid-Verträglichkeit prüfen: mXparser 5.2.1 verwendet bereits die Dual-Lizenz mit nichtkommerziellen Einschränkungen. Vor einer F-Droid-Veröffentlichung ersetzen oder die Lizenzfrage verbindlich klären. EvalEx (Apache-2.0, Java 11+, integrierte trigonometrische Funktionen, Fakultät und implizite Multiplikation) ist ein aussichtsreicher Ersatzkandidat; Funktionsparität und Grad-/Radiant-Umschaltung müssen vor einer Migration geprüft werden.
- ☐ 5.4 Unit-Tests, Lint, Debug- und Release-Build erfolgreich durchlaufen lassen.
- ☐ 5.5 Abschließender Geräte- und Offline-Test; erst danach neuen Release erstellen.

### 6. Weitere offene Projektpunkte
- ☐ F1 Kosmetischer Fehler: `currencySpinner2` kann nach Auswahl über den Suchdialog unter den Swap-Button rutschen. Details in `CLAUDE_WISSEN.md`.
- ☐ B6 Möglichst aktuelle Wechselkurse bereits beim Release-Build als Asset mitliefern und beim ersten Start lokal übernehmen.
- ☑ A9 Debug-Trigger durch den erfolgreichen Debug-CI-Lauf 49673886211 bestätigt.
- ☐ E1 README-Badges und Links vom Original auf das eigene Repository umstellen.

## Vorgehen
- Jeder technische Schritt bleibt klein und erhält einen eigenen Commit.
- Nach jedem Schritt einen Debug-Build auslösen und CI-Ergebnis prüfen; Releases nur manuell und nur nach ausdrücklicher Veröffentlichungsentscheidung.
- Bibliotheksversionen vor jedem Schritt aktuell recherchieren und Kompatibilität prüfen.
- Build-Erfolg oder Gerätetests erst als bestätigt markieren, wenn der Nutzer das Ergebnis geprüft hat.
