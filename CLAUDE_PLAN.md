# Calculator-inator – Ziel, Status und Modernisierungsplan

## Ziel
Die App wird technisch modernisiert und bleibt funktional/optisch möglichst nah am bisherigen Calculator-inator.
- Programmiersprache: Kotlin (bereits vollständig Kotlin; siehe Bestandsaufnahme unten).
- Zielplattform: mindestens Android 16 (API 36), bevorzugt Android 17 (API 37).
- `compileSdk` und `targetSdk` werden schrittweise auf 36 und anschließend 37 angehoben.
- `minSdk 21` bleibt zunächst erhalten. Das Ziel Android 16/17 bedeutet ausdrücklich nicht, ältere Android-Versionen aus der Unterstützung zu entfernen.
- Keine unnötige Neuentwicklung oder Architektur-Umbauten. Bestehende Funktionen, App-ID, Signatur und F-Droid-Veröffentlichung bleiben erhalten.

## Aktueller Stand (16.12.2026)
- Fork von `prathameshmm02/Calculator-inator`, GPL-3.0, Basis `cba0d5a` (09.05.2023).
- Aktueller gültiger und vom Nutzer installierter/getesteter Release: Build 50.
- App-ID: `de.dasuku.calculator_inator`; Quellcode-Namespace: `com.inator.calculator`.
- Frankfurter v1 ist der Kursdienst; gespeicherte Kurse ermöglichen Offline-Nutzung.
- F3 Quellenhinweis behoben und gepusht: Commit `46299fd` (Ursache: `textColorSecondary` ist eine `ColorStateList`, keine direkt nutzbare Farbe). Offline-Verhalten noch separat testen.
- EUR ist in der Währungsliste vorhanden (Gerätetest bestätigt).
- Toolchain wurde auf AGP 8.13.2, Gradle 8.13, Kotlin 2.2.21 und KSP 2.2.21-2.0.4 aktualisiert; Java/Kotlin-Bytecodeziel ist 17. Der erste Debug-CI-Lauf scheiterte bei KSP mit `unexpected jvm signature V`; Ursache ist die bekannte KSP2-/Room-2.5.x-Inkompatibilität. Room wird deshalb auf 2.7.2 aktualisiert (KSP2-Unterstützung, weiterhin minSdk 21).
- `compileSdk 33` / `targetSdk 33` bleiben bis zum erfolgreichen Toolchain-Build unverändert.
- Bekannte offene Punkte: F1 Spinner-Position im Währungsumrechner; B6 aktuelle Wechselkurse möglichst im Release-Build mitliefern; A9 finalen Debug-Trigger einmal durch echten CI-Lauf bestätigen.

## Bestandsaufnahme
- Repository-Baum enthält **40 Kotlin-Dateien und keine Java-Quelldateien**. Eine Java-zu-Kotlin-Massenmigration ist daher nicht erforderlich.
- Kotlin ist bisher 1.8.21; KSP 1.8.21-1.0.11; AGP 8.0.1; Gradle Wrapper 8.0; Java-/JVM-Ziel 11.
- Bisherige Bibliotheken sind teilweise deutlich veraltet (u. a. AppCompat 1.6.1, Core 1.10.0, Room 2.5.1, Lifecycle 2.6.1, Coroutines 1.7.0, Material 1.9.0, Retrofit 2.9.0).
- CI verwendet bereits JDK 17. Debug-Builds werden über die exakte Commit-Zeile ausgelöst; Releases ausschließlich manuell über „Run workflow“.

## Modernisierungsplan

Status: ☐ offen · ◐ in Arbeit · ☑ erledigt

### 1. Build-Basis
- ☑ 1.1 Bestandsaufnahme: Quellsprachen, Gradle-Konfiguration, CI und Android-SDK-Ziele geprüft.
- ◐ 1.2 Erste Toolchain-Stufe: AGP 8.13.2, Gradle 8.13, Kotlin 2.2.21, KSP 2.2.21-2.0.4 und Java/JVM 17; erster Build scheiterte an Room 2.5.1 mit KSP2.
- ◐ 1.3 Room auf 2.7.2 aktualisieren: behebt die bekannte KSP2-Verarbeitungsproblematik und erhält minSdk 21. Debug-Build danach erneut prüfen.
- ☐ 1.4 Nach erfolgreichem Build auf AGP 9.x und die integrierte Kotlin-Unterstützung umstellen. Dafür Kotlin-Plugin-Konfiguration und KSP-Kompatibilität gezielt migrieren; nicht mehrere große Versionssprünge ungeprüft zusammenwerfen.

### 2. Android 16 als Mindestziel
- ☐ 2.1 `compileSdk 36` setzen, Warnungen und Buildfehler beheben.
- ☐ 2.2 `targetSdk 36` setzen und die dadurch aktivierten Verhaltensänderungen prüfen.
- ☐ 2.3 Edge-to-Edge und Window-Insets in MainActivity, SettingsActivity und Fragment-Layouts umsetzen.
- ☐ 2.4 Manifest, Backup-Regeln, Zurück-Geste und Widget-Verhalten prüfen.
- ☐ 2.5 Debug-Build und Gerätetest auf Android 16.

### 3. Android 17 als bevorzugtes Ziel
- ☐ 3.1 Auf eine stabile AGP-Version wechseln, die API 37 offiziell unterstützt, samt passender Gradle-/JDK-Konfiguration.
- ☐ 3.2 `compileSdk 37` setzen und neue Lint-/API-Warnungen beheben.
- ☐ 3.3 `targetSdk 37` setzen und alle damit verbundenen Verhaltensänderungen prüfen.
- ☐ 3.4 Android-17-spezifische Änderungen, Berechtigungen, Widgets, Insets und System-Back-Verhalten testen.
- ☐ 3.5 Debug-Build und Gerätetest auf Android 17.

### 4. Kotlin und Architektur
- ☐ 4.1 Bestehenden Kotlin-Code auf aktuelle Compiler-Warnungen und veraltete Android-/Kotlin-APIs prüfen.
- ☐ 4.2 Nur dort modernisieren, wo es Stabilität, Wartbarkeit oder Android-Kompatibilität verbessert; keine pauschale Neuschreibung.
- ☐ 4.3 Coroutines, Lifecycle, Room/KSP und Netzwerkzugriff auf zueinander passende stabile Versionen aktualisieren.
- ☐ 4.4 Room-Datenbank und Verlauf nach jedem relevanten Update testen.
- ☐ 4.5 Alte Gradle-Properties, Jetifier und nicht mehr benötigte Konfigurationen erst entfernen, wenn nachweislich entbehrlich.

### 5. Bibliotheken und Abschluss
- ☐ 5.1 AndroidX Core, AppCompat, ConstraintLayout, Preference und Lifecycle aktualisieren.
- ☐ 5.2 Material, Room, Coroutines, Retrofit/Gson und mXparser einzeln aktualisieren und testen.
- ☐ 5.3 Lizenz-/F-Droid-Verträglichkeit aller Abhängigkeiten prüfen.
- ☐ 5.4 Unit-Tests, Lint, Debug- und Release-Build erfolgreich durchlaufen lassen.
- ☐ 5.5 Abschließender Geräte- und Offline-Test; erst danach neuen Release erstellen.

### 6. Weitere offene Projektpunkte
- ☐ F1 Kosmetischer Fehler: `currencySpinner2` kann nach Auswahl über den Suchdialog unter den Swap-Button rutschen. Details in `CLAUDE_WISSEN.md`.
- ☐ B6 Möglichst aktuelle Wechselkurse bereits beim Release-Build als Asset mitliefern und beim ersten Start lokal übernehmen.
- ◐ A9 Finalen CI-Trigger aus Commit `f68030e` durch einen echten Debug-Lauf bestätigen.
- ☐ E1 README-Badges und Links vom Original auf das eigene Repository umstellen.

## Vorgehen
- Jeder technische Schritt bleibt klein und erhält einen eigenen Commit.
- Nach jedem Schritt einen Debug-Build auslösen und CI-Ergebnis prüfen; Releases nur manuell und nur nach ausdrücklicher Veröffentlichungsentscheidung.
- Bibliotheksversionen vor jedem Schritt aktuell recherchieren und Kompatibilität prüfen.
- Build-Erfolg oder Gerätetests erst als bestätigt markieren, wenn der Nutzer das Ergebnis geprüft hat.
