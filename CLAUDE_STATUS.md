# Calculator-inator – Arbeitsstatus

Stand: 16.12.2026 (nach Release-Fehler #217)
Branch: main

## Abgeschlossen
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
- Build #217: manueller Release-Test fehlgeschlagen, bevor eine APK erstellt oder veröffentlicht wurde. Ursache: nicht vorhandener Gradle-Testtask; zusätzlich blockierte eine vom Kursabruf geänderte getrackte Asset-Datei den Fehlerlog-Branchwechsel.
- Korrektur für den nächsten Lauf: Release baut mit `assembleRelease`, testet mit `testDebugUnitTest` und führt `lintRelease` aus. Wechselkurse landen im Release-Source-Set statt im eingecheckten Main-Asset; der Fehlerlog-Schritt setzt den Checkout vor dem Branchwechsel zurück.

## Aktuell
- Plattformbasis: minSdk 36 (Android 16), targetSdk 37 (Android 17).
- JDK 21 für Gradle/CI und Robolectric; Java-Quell-/Bytecodeziel bleibt 17.
- CrashLogHandler schreibt nur noch über MediaStore.Downloads.
- Manrope wird als lokale variable TTF geladen; Google-Play-Services-Fontanbieter und Font-Zertifikate sind entfernt.
- SIL-OFL-1.1-Lizenz liegt im Repository und wird zusätzlich aus `app/src/main/assets/licenses/` in der APK ausgeliefert.
- Direkte Laufzeitabhängigkeiten wurden auf FOSS-Lizenzen geprüft; keine proprietäre Bibliothek in den Gradle-Laufzeitabhängigkeiten gefunden.
- JUnit 4.13.2 (EPL-1.0) ist ausschließlich testImplementation und nicht Teil der Laufzeit.
- Länderflaggen und App-Vektorgrafiken stammen aus dem GPL-3.0-lizenzierten Upstream-Projekt; kein separates Flaggenpaket eingebunden.
- Transitive Laufzeitabhängigkeiten aus Build #212 geprüft: AndroidX/Material, Kotlin/Coroutines, Room/SQLite, Retrofit/OkHttp/Okio, Gson, EvalEx sowie Annotation-Hilfsbibliotheken; alle ermittelten Artefakte unter Apache-2.0. Keine GMS-/Play-Services-, Firebase-, Werbe- oder Analytics-Abhängigkeiten im Laufzeitbaum.
- Release-Pfad: Build #217 war der erste manuelle End-to-End-Test, scheiterte aber vor Erstellung der APK. Es wurde nichts veröffentlicht. Die Workflow-Korrektur ist committed; Debug-CI muss sie noch bestätigen. Danach ist ein erneuter manueller Release-Lauf erforderlich.

## Nächster Schritt
- Debug-CI für die Korrektur des Release-Workflows abwarten und Ergebnis prüfen.
- Danach den manuellen Release-Lauf erneut starten und beide GitHub-Releases sowie die F-Droid-Indexierung kontrollieren.

## Regeln
- minSdk 36 (Android 16) beibehalten.
- Kleine Änderungen, nach jedem Code-Commit Debug-CI.
- Kein Release ohne ausdrückliche Freigabe.
