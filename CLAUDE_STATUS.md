# Calculator-inator – Arbeitsstatus

Stand: 17.12.2026 (Rechner-Design ergänzt)
Branch: main

## Abgeschlossen
- Build #230: Debug-CI erfolgreich; Android-37-SDK-Installation bei Cache-Miss erfolgreich, SDK-Cache wurde anschließend gespeichert. Damit ist der neue Calculator-SDK-Cache technisch geprüft und initial befüllt.
- Android-17-Kompatibilität und Edge-to-edge.
- Rechner-, Umrechner- und Währungseingabe auf dem Pixel 7 getestet.
- Verlauf-Löschung mit Undo/Timer getestet.
- Manuelle Wechselkursaktualisierung und Offline-Cache.
- Build #188 vom Nutzer auf dem Gerät als fehlerfrei bestätigt.
- Build #189 CI erfolgreich; nicht manuell getestet.
- Build #190 CI erfolgreich und vom Nutzer getestet.
- Build #191 CI erfolgreich und vom Nutzer getestet; Verlauf-Lifecycle-Fix bestätigt.
- Build #193 CI erfolgreich und auf Android 17 getestet; minSdk 36 bestätigt.
- Build #195: AppCompat 1.8.0 und Core 1.19.1 erfolgreich durch CI.
- Build #196: Room 2.8.5 erfolgreich durch CI.
- Build #197: Lifecycle 2.11.1 erfolgreich durch CI.
- Build #198: Dokumentationsaktualisierung CI erfolgreich.
- Build #199: CrashLogHandler von API-28-/API-29-Fallbacks bereinigt; CI erfolgreich.
- Build #200: Manrope lokal eingebunden; CI erfolgreich.
- Build #201: Manrope-Lizenz zusätzlich in den APK-Assets; Debug-CI erfolgreich.
- Build #207: JDK 21 und Robolectric-Tests auf Android 17/API 37; zwei DAO-Testannahmen schlugen fehl.
- Build #208: Room-DAO-Tests korrigiert; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #209: Dokumentationsaktualisierung; Debug-CI erfolgreich.
- Build #210: drei Offline-Kurscache-Regressionstests ergänzt; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #212: vollständiger `releaseRuntimeClasspath`-Baum erfasst; Debug-CI erfolgreich und vom Nutzer bestätigt. Keine proprietären oder nicht quelloffenen Laufzeitabhängigkeiten gefunden.
- Build #213: temporären Abhängigkeits-Diagnoseschritt aus dem CI-Workflow entfernt; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #214: Dokumentationsaktualisierung; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #215: Dokumentationsaktualisierung; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #217: manueller Release-Test fehlgeschlagen: nicht vorhandener Gradle-Testtask; Fehlerlog-Branchwechsel zusätzlich durch geändertes Main-Asset blockiert.
- Build #218 und #219: Debug-CI nach Korrektur des Release-Workflows erfolgreich.
- Build #220: manueller Release-Test erreichte `:app:minifyReleaseWithR8`, scheiterte aber an der fehlenden optionalen Klasse `lombok.Generated` aus EvalEx. Unit-Tests und Release-Lint liefen durch; keine APK erstellt, nichts veröffentlicht.
- ProGuard-Korrektur `-dontwarn lombok.Generated` ist im Commit `bafec315` enthalten. Build #230 bestätigt den Debug-Build mit dieser Regel; der Release-R8-Pfad muss noch durch einen manuellen Release-Test geprüft werden.

## Aktuell
- Rechner-Design-Auswahl Material 3/Legacy überarbeitet: Material 3 behält Light-/Dark-Modus; im Legacy-Design wird die Theme-Auswahl ausgeblendet und die Rechnerseite nutzt immer die dunkle Legacy-Palette. Die App-weite Theme-Einstellung bleibt für Material 3 und die übrigen Seiten erhalten.
- Legacy-Farben: Ergebnisanzeige und Hintergrund der drei oberen Symbole `#1b1b1e`; Ziffernblock `#44474f`; Ziffern, Ergebnis und nicht ausgewählte obere Symbole `#fefefe`; ausgewähltes Symbol, Rechenzeichen und History-Griff `#acc7ff`; erweiterte Tasten `#acc7ff` mit Text `#17427f`.
- Erweiterter Tastenblock in Material 3 und Legacy eckig. Ursprüngliche Blockhöhe wiederhergestellt und der Block um 3 Prozentpunkte nach oben verschoben; untere Ziffernfläche beginnt weiterhin bei 59 %.
- Beim Zurückkehren aus den Einstellungen werden Rechnerfarben, Tab-Symbolfarben und Tab-Hintergrund anhand der aktuellen Designauswahl neu angewendet. Debug-Build nach diesen Korrekturen durch den nachfolgenden Status-Commit ausgelöst.
- Manrope-Schriftgewichte: normal 500, Medium 600, Bold 700. Android 12+ (values-v31) verwendet jetzt ebenfalls `@font/manrope_family`; Nutzerprüfung des resultierenden Builds ausstehend.
- Android-SDK-Cache in der Debug-/Release-CI: API-37-Preview-Plattform und Build-Tools 36.0.0 werden gezielt gecacht und nur bei Cache-Miss installiert. Build #230 bestätigte den Cache-Miss-Pfad.
- Gradle-Cache bleibt aktiv.
- F-Droid-Workflow cached Android Build-Tools 36.0.0 und ergänzt `aapt` im PATH; Build-Tools-Cache und F-Droid-Indexierung waren in Build #38 erfolgreich.
## Nächster Schritt
- Beim nächsten F-Droid-Lauf prüfen, dass der Build-Tools-Cache wiederhergestellt wird (Cache-Hit).
- Beim nächsten Calculator-Build prüfen, dass der Android-SDK-Cache wiederhergestellt wird (Cache-Hit).
- Den offenen Release-Pfad separat weiterprüfen.

## Regeln
- minSdk 36 (Android 16) beibehalten.
- CI nur bei konkretem Prüfbedarf; kein Build allein wegen eines Commits. Dokumentationsänderungen ohne Build. Debug-CI nur, wenn sie die Codeänderung sinnvoll validiert; Release-spezifische Änderungen über den passenden manuellen Release-Prüfweg.
- Kein Release ohne ausdrückliche Freigabe.
