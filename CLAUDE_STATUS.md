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
- Rechner-Design-Auswahl „Material 3“/„Legacy“ ergänzt. Einstellung wirkt nur auf die Rechner-Seite. Legacy-Farben und Hochformat-Tastenanordnung orientieren sich am Original-Screenshot 03.png; Querformat-Anordnung bleibt bestehen. Debug-Build #247 erfolgreich; Geräteprüfung durch den Nutzer ausstehend.
- Manrope-Schriftgewichte: normal 500, Medium 600, Bold 700. Nutzerprüfung von Build #235 zeigte keine sichtbare Änderung. Ursache: Android 12+ verwendet `values-v31/themes.xml` bzw. `values-night-v31/themes.xml`, die weiterhin direkt `@font/manrope` referenzierten. Beide v31-Themes wurden auf `@font/manrope_family` umgestellt; damit greift die Gewichtungszuordnung auch auf Android 17. Neuer Debug-Build ausstehend.
- Android-SDK-Cache in der Debug-/Release-CI ergänzt: nur die benötigte API-37-Preview-Plattform und Build-Tools 36.0.0 sowie Platform-Tools/Lizenzen werden gezielt verwaltet; SDK-Installation nur bei Cache-Miss. Cache-Pfade sind auf die benötigten SDK-Pakete begrenzt. Build #230 hat den Cache-Miss-Pfad erfolgreich ausgeführt und den Cache gespeichert.
- Gradle-Cache war bereits aktiv und bleibt bestehen.
- F-Droid-Workflow cached Android Build-Tools 36.0.0; Platform-Tools werden vom Setup-Action bereitgestellt. Build 34 scheiterte nach erfolgreicher fdroidserver-Installation, weil `aapt` nicht im PATH lag; der Pfad wird jetzt explizit ergänzt. Build 36/37 zeigten zusätzlich, dass `setup-android` ohne explizite Paketliste das veraltete SDK-Paket `tools` anfordert. Korrektur: nur `platform-tools` explizit anfordern. Build 38 erfolgreich: SDK-Setup, Build-Tools-Cache, fdroidserver-Installation, APK-Prüfung, Indexerstellung und Veröffentlichung auf `gh-pages` abgeschlossen.
- F-Droid-APK-Analysecache (`fdroid/tmp`) war bereits vorhanden und bleibt bestehen. Build-Tools-Cache wurde in Build 38 erfolgreich angelegt. fdroidserver selbst wird auf frischen GitHub-Runnern weiterhin installiert; persistente Runner/Container würden dafür unverhältnismäßig mehr Wartung bedeuten.
- Plattformbasis: minSdk 36 (Android 16), targetSdk 37 (Android 17).
- JDK 21 für Gradle/CI und Robolectric; Java-Quell-/Bytecodeziel bleibt 17.
- CrashLogHandler schreibt nur noch über MediaStore.Downloads.
- Manrope wird als lokale variable TTF geladen; Google-Play-Services-Fontanbieter und Font-Zertifikate sind entfernt.
- SIL-OFL-1.1-Lizenz liegt im Repository und wird zusätzlich aus `app/src/main/assets/licenses/` in der APK ausgeliefert.
- Direkte Laufzeitabhängigkeiten wurden auf FOSS-Lizenzen geprüft; keine proprietäre Bibliothek in den Gradle-Laufzeitabhängigkeiten gefunden.
- JUnit 4.13.2 (EPL-1.0) ist ausschließlich testImplementation und nicht Teil der Laufzeit.
- Länderflaggen und App-Vektorgrafiken stammen aus dem GPL-3.0-lizenzierten Upstream-Projekt; kein separates Flaggenpaket eingebunden.
- Transitive Laufzeitabhängigkeiten aus Build #212 geprüft: AndroidX/Material, Kotlin/Coroutines, Room/SQLite, Retrofit/OkHttp/Okio, Gson, EvalEx sowie Annotation-Hilfsbibliotheken; alle ermittelten Artefakte unter Apache-2.0. Keine GMS-/Play-Services-, Firebase-, Werbe- oder Analytics-Abhängigkeiten im Laufzeitbaum.
- Release-Pfad: Build #218/#219 bestätigen die Workflow-Korrektur. Build #220 scheiterte bei R8 an der optionalen EvalEx-Metadatenklasse `lombok.Generated`; es wurde keine APK erstellt und nichts veröffentlicht. Die gezielte ProGuard-Korrektur ist committed und Build #230 bestätigt den Debug-Build. R8 im Release muss noch manuell validiert werden.

## Nächster Schritt
- Beim nächsten F-Droid-Lauf prüfen, dass der Build-Tools-Cache wiederhergestellt wird (Cache-Hit).
- Beim nächsten Calculator-Build prüfen, dass der Android-SDK-Cache wiederhergestellt wird (Cache-Hit).
- Den offenen Release-Pfad separat weiterprüfen.

## Regeln
- minSdk 36 (Android 16) beibehalten.
- CI nur bei konkretem Prüfbedarf; kein Build allein wegen eines Commits. Dokumentationsänderungen ohne Build. Debug-CI nur, wenn sie die Codeänderung sinnvoll validiert; Release-spezifische Änderungen über den passenden manuellen Release-Prüfweg.
- Kein Release ohne ausdrückliche Freigabe.
