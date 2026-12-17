# Calculator-inator – Arbeitsstatus

Stand: 17.12.2026 (Legacy-Umrandung und Währungsauswahl korrigiert)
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
- Screenshots aus `Chialya/tempfile/calculator/lagacy` und `calculator/material3` ausgewertet. Legacy zeigte trotz bisheriger Laufzeit-Overrides weiterhin die geerbte beige Feldumrandung; `colorOutline` wird deshalb ausschließlich im Legacy-Theme auf `#acc7ff` festgelegt. Die Währungs-Spinnertexte verwenden nun explizit `android:textColorPrimary`, damit sie in Legacy weiß und in Material 3 weiterhin dynamisch sind.
- Rechner-Schrift auf Poppins zurückgestellt: lokale TTF-Ressource statt Manrope; SIL-OFL-1.1-Lizenz liegt unter `app/src/main/assets/licenses/Poppins-OFL.txt`. Alle Theme-Varianten einschließlich Android 12+ verwenden dieselbe lokale Schrift.
- Rechner-Design Material 3/Legacy wird app-weit umgesetzt: Legacy erzwingt Dark Mode und verwendet für allgemeine App-Hintergründe `#1b1b1e`; die vorherige Material-3-Theme-Auswahl bleibt erhalten.
- Material 3 verwendet ausschließlich die vorhandenen Material-3-Theme- und Dynamic-Color-Attribute. Keine manuell festgelegten Symbol-, Unterstrich- oder Oberflächenfarben im Material-3-Modus.
- Legacy-Rechnerpalette: allgemeine Rechneroberfläche `#1b1b1e`; der untere Tastenblock behält seine Sonderfarbe `#44474f`; mittleres Feld der erweiterten Operationen `#acc7ff` mit Text `#17427f`; Ziffern/Ergebnis und nicht ausgewählte obere Symbole `#fefefe`; Rechenzeichen, ausgewähltes oberes Symbol samt Unterstrich und History-Griff `#acc7ff`.
- Hochformat-Tastenfeld an das Entwickler-Original angepasst: Trennlinie in `fragment_calculator.xml` und `layout-sw400dp-port/fragment_calculator.xml` von 56 % auf 56,65 % verschoben; Zielhöhe im Referenz-Screenshot ca. 544 px. Ziffern-/Operator-Schriftgrößen bleiben unverändert.
- Umrechner: Legacy-Eingabefelder entsprechen jetzt optisch den unveränderten Währungsfeldern (blaue Umrandung #acc7ff, weiße Schrift #fefefe, 16-dp-Rundung); Hochformat-Auswahl- und Eingabefelder sind in Breite und Abständen an die Währungsseite angeglichen. Querformat-Auswahlfelder an Eingabespalten ausgerichtet.
- Legacy-Umrechner: blaue Chip-/Feldkonturen, ausgewählter Chip blau mit schwarzer Schrift, Text weiß; Material 3 unverändert.
- Währungsrechner: Aktualisieren bleibt blau; Datum/Uhrzeit grün bei aktuellen und rot bei veralteten Kursdaten.
- Winkel-Crash korrigiert: `π`-Ausdrücke durch numerische Konstanten ersetzt; sichere Zahlen-/Faktorprüfung und Regressionstests ergänzt.
- Debug-Build für die aktuelle Layoutangleichung steht aus.
## Nächster Schritt
- Debug-Build der Layoutangleichung prüfen; anschließend Maßeinheiten-Seite auf dem Gerät in Hoch- und Querformat testen.
- Beim nächsten F-Droid-Lauf prüfen, dass der Build-Tools-Cache wiederhergestellt wird (Cache-Hit).
- Beim nächsten Calculator-Build prüfen, dass der Android-SDK-Cache wiederhergestellt wird (Cache-Hit).
- Den offenen Release-Pfad separat weiterprüfen.

## Regeln
- minSdk 36 (Android 16) beibehalten.
- CI nur bei konkretem Prüfbedarf; kein Build allein wegen eines Commits. Dokumentationsänderungen ohne Build. Debug-CI nur, wenn sie die Codeänderung sinnvoll validiert; Release-spezifische Änderungen über den passenden manuellen Release-Prüfweg.
- Kein Release ohne ausdrückliche Freigabe.

## Änderung (17.12.2026)
- Legacy-Hintergrund auf `#1b1b1e` vereinheitlicht, ohne die speziell gestalteten Rechnerfelder zu ändern.
- Umrechner- und Währungs-Eingabeboxen in allen Layoutvarianten dezent schmaler; Legacy-Rundung/Umrandung und Chipfarben ergänzt.
- Währungs-Aktualisieren blau belassen; Datums-/Zeitstatus grün bzw. rot.
- Winkel-Umrechnung gegen Absturz abgesichert und mit Regressionstests versehen.

## Korrektur (17.12.2026 – Eingabefelder)
- Beide Legacy-Eingabefelder auf Währungs- und Maßeinheiten-Seite verwenden dieselbe Rundung von 16 dp, blaue Umrandung `#acc7ff` und weiße Schrift `#fefefe`.
- Material 3 bleibt unverändert und verwendet weiterhin die dynamischen Systemfarben.
- Die Layoutabstände der Hochformat-Maßeinheiten-Seite entsprechen den Währungsfeldern; Querformat-Auswahlfelder bleiben an den Eingabespalten ausgerichtet.

## Änderung (17.12.2026 – Tastenfeld)
- Hochformat-Trennlinie in beiden Layoutvarianten von 56 % auf 56,65 % gesetzt, um das untere Tastenfeld an die im Entwickler-Screenshot gemessenen ca. 544 px anzunähern.
- Ziffern- und Operator-Schriftgrößen nicht verändert; `DefaultButton` verwendet weiterhin `@dimen/font_size` = 24sp.
