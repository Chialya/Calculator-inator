# Calculator-inator – Arbeitsstatus

Stand: 17.12.2026 (Fokus, Standardwerte und Querformat-Absturz korrigiert)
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
- Umrechner: Eingabefelder besitzen jetzt in beiden Ausrichtungen eigene, explizite TextInputLayout-IDs. Legacy-Rundung und Umrandung werden direkt auf diese Layouts gesetzt statt über die Elternansicht des EditText gesucht. Hoch- und Querformat verwenden 16-dp-Seitenabstände sowie 2-dp-Abstand zwischen Auswahlfeld und Eingabefeld; die Rundung beträgt wie beim Währungsrechner 16 dp.
- Legacy-Umrechner: blaue Chip-/Feldkonturen, ausgewählter Chip blau mit schwarzer Schrift, Text weiß; Material 3 unverändert.
- Währungsrechner: Aktualisieren bleibt blau; Datum/Uhrzeit grün bei aktuellen und rot bei veralteten Kursdaten.
- Winkel-Crash korrigiert: `π`-Ausdrücke durch numerische Konstanten ersetzt; sichere Zahlen-/Faktorprüfung und Regressionstests ergänzt.
- Querformat-Crash: `layout-sw400dp-land/fragment_calculator.xml` ist auf dem Pixel 7 die tatsächlich verwendete Ressource. Dort fehlte `calculatorDragHandle`; die Legacy-Designroutine lief deshalb bei `setBackgroundTintList()` in eine NullPointerException. ID ergänzt und Zugriff zusätzlich null-sicher gemacht.
## Korrekturen (17.12.2026 – Fokus, Standardwerte und Querformat)
- Maßeinheiten: Leere Taps im ScrollView werden jetzt ebenfalls verarbeitet; damit wird der Fokus auch unterhalb der beiden Eingabefelder entfernt und die Tastatur geschlossen.
- Maßeinheiten: Beide Felder starten mit `0.0`.
- Währung: Beide Felder starten mit `0,00` oder `0.00`, abhängig von der zur ausgewählten Währung gehörenden Länder-Locale. Beim Wechsel der Währung wird ein noch unveränderter Nullwert entsprechend angepasst.
- Querformat: In `layout-sw400dp-land/fragment_calculator.xml` fehlte die ID des sichtbaren History-Griffs. ID ergänzt; der Kotlin-Zugriff ist zusätzlich null-sicher.
- Build #295 deckte einen doppelten `android:text`-Eintrag im Hochformat-Umrechner auf. Der vorhandene Nullwert wurde direkt auf `0.0` umgestellt; doppelte XML-Einträge wurden entfernt. Build #296 zeigte, dass auch das zweite Feld bereinigt werden musste; beide Eingabefelder sind jetzt einzeln auf `0.0` gesetzt.

## Nächster Schritt
- Build #292: Debug-CI erfolgreich. Der Hintergrund-Tipp auf der Maßeinheiten-Seite entfernt den Fokus und schließt die Tastatur. Die folgenden gemeinsamen Feld-/Abstandskorrekturen werden im nächsten Debug-Lauf geprüft.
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

## Korrektur (17.12.2026 – Maßeinheiten-Eingabefelder)
- Beide Eingabefelder erhalten eigene IDs und werden direkt über ihre `TextInputLayout`-Views gestaltet; die bisherige Suche über `editText.parent` entfällt.
- Rundung 16 dp, Seitenabstände 16 dp und Abstand zum Auswahlfeld 2 dp entsprechen dem Währungsrechner.
- Hoch- und Querformat sind angepasst; Material 3 bleibt unverändert und verwendet weiterhin dynamische Systemfarben.

## Korrektur (17.12.2026 – Fokus auf Maßeinheiten-Seite)
- Hintergrund-Tipp entfernt den Fokus aus beiden Eingabefeldern und blendet die Tastatur aus, entsprechend dem Verhalten des Währungsrechners.

## Korrektur (17.12.2026 – Maßeinheiten-Querformat)
- Die Constraints im Querformat-Layout referenzierten versehentlich `textInputLayout3/4`; vorhanden sind `textInputLayout1/2`. Alle Verweise wurden auf die vorhandenen IDs korrigiert.

## Korrektur (17.12.2026 – Rechner-Querformat)
- Das Querformat-Layout enthielt den History-Griff ohne `calculatorDragHandle`-ID. Beim Anwenden des Legacy-Designs war die View deshalb `null` und `setBackgroundTintList()` löste einen Absturz aus.
- Die bestehende Griff-View erhält dieselbe ID wie im Hochformat; Layout und Abmessungen bleiben ansonsten unverändert.

## Änderung (17.12.2026 – Tastenfeld)
- Hochformat-Trennlinie in beiden Layoutvarianten von 56 % auf 56,65 % gesetzt, um das untere Tastenfeld an die im Entwickler-Screenshot gemessenen ca. 544 px anzunähern.
- Ziffern- und Operator-Schriftgrößen nicht verändert; `DefaultButton` verwendet weiterhin `@dimen/font_size` = 24sp.


## Korrektur (17.12.2026 – gemeinsame Eingabefelder und Maßeinheiten-Abstände)
- Alle Währungs- und Maßeinheiten-Eingabefelder verwenden denselben Material-3-TextInputLayout-Stil.
- Die Ecken greifen den Material-3-Token `shapeAppearanceCornerSmall` auf (8 dp, wie bei den Assist-Chips); keine manuell gesetzten Kotlin-Radien und keine festen Material-3-Farben.
- Der Fokusrahmen ist mit 3 dp deutlich stärker als der normale 1-dp-Rahmen. Die Fokusfarbe bleibt weiterhin die jeweilige Theme-/Dynamic-Color-Farbe.
- Die beiden Maßeinheiten-Auswahlfelder verwenden jetzt denselben Material-Spinner-Stil wie die Währungsseite. Damit stimmen ihre Beschriftungs-/Auswahlhöhen und die Abstände zu den Eingabefeldern in Hoch- und Querformat überein.
- Die bestehende Legacy-Rundung von 16 dp und die Legacy-Farbgebung bleiben erhalten.
