# Calculator-inator – Ziel, Status und Modernisierungsplan

## Stand (17.12.2026, Legacy-Feldfarben und Währungsauswahl korrigiert)
- Legacy: Eingabefelder beider Umrechnungsseiten erhalten 16-dp-Rundung und weiße Eingabetexte. `colorOutline` ist explizit auf `#acc7ff` gesetzt, damit auch die tatsächliche Standard-Umrandung hellblau statt der geerbten Material-Farbe erscheint. Die Währungsauswahl verwendet explizit `android:textColorPrimary` (Legacy: `#fefefe`). Material 3 bleibt dynamisch und unberührt.
- Hochformat: Maßeinheiten-Eingabefelder sind über eigene TextInputLayout-IDs direkt ansprechbar; Rundung und Umrandung werden dadurch sicher auf dieselben 16 dp bzw. dieselbe Farbe wie beim Währungsrechner gesetzt. Seitenabstände (16 dp), Auswahlfeldabstände (20 dp) und vertikale Feldabstände (2/4 dp) entsprechen der Währungsseite.
- Querformat: Beide Eingabefelder verwenden ebenfalls dieselben 16-dp-Ecken und 16-dp-Seitenabstände; der Abstand zwischen Auswahlfeld und Eingabefeld beträgt 2 dp. Material 3 bleibt unverändert.
- Material 3 behält vollständig die Theme-/Dynamic-Color-Standardwerte; Light/Dark und die vom System bereitgestellte Farbgebung werden nicht durch feste App-Farben überschrieben.
- Legacy erzwingt app-weit Dark Mode. Allgemeine App-Hintergründe verwenden `#1b1b1e`; ausdrücklich gestaltete Rechnerbereiche behalten ihre Sonderfarben; auf der Rechnerseite bleiben das mittlere Feld der erweiterten Operationen (`#acc7ff`), das untere Tastenfeld (`#44474f`) und die ausdrücklich festgelegten Tastenfarben abweichend. Die Theme-Auswahl wird in Legacy ausgeblendet; die zuvor gewählte Material-3-Theme-Einstellung bleibt gespeichert und wird beim Zurückwechseln wiederhergestellt.
- Im Legacy-Modus sind die drei oberen Symbole unselektiert `#fefefe`, ausgewählt einschließlich Unterstrich `#acc7ff`. Im Material-3-Modus kommen Symbol- und Unterstrichfarben aus den Material-3-Theme-Attributen.
- Der erweiterte Tastenblock bleibt in seiner bisherigen Gestaltung. Im Hochformat wurde die Trennlinie zum unteren Tastenfeld von 56 % auf 56,65 % verschoben, damit das Zahlen-/Operatorenfeld im Screenshot ungefähr die Originalhöhe von 544 px erreicht.

## Ziel
Die App wird technisch modernisiert und bleibt funktional/optisch möglichst nah am bisherigen Calculator-inator.
- Kotlin als Hauptsprache.
- Android 16/17: compileSdk 37, targetSdk 37.
- Mindestversion Android 16 (minSdk 36); Android 15 und älter werden nicht unterstützt.
- Keine unnötige Neuentwicklung oder Architektur-Umbauten.
- App-ID, Signatur und F-Droid-Veröffentlichung bleiben erhalten.

## Stand (16.12.2026, Schriftgewicht-Anpassung)
- Rechner-Schrift: Poppins wird wieder als lokale TTF-Ressource eingebunden. Die frühere Entwicklerfassung verwendete Poppins; Manrope war erst am 05.05.2022 eingeführt worden. Google-Fonts-Provider und Manrope sind nicht mehr erforderlich.
- Build #188: vom Nutzer auf dem Gerät getestet und als fehlerfrei bestätigt.
- Build #189: CI erfolgreich; vom Nutzer nicht manuell getestet.
- Build #190: CI erfolgreich und vom Nutzer getestet; EvalEx-Auswertung durch Regressionstests abgedeckt.
- Build #191: CI erfolgreich und vom Nutzer getestet; offene Verlauf-Löschungen werden beim Zerstören der History-View zuverlässig abgeschlossen.
- Build #193: CI erfolgreich und vom Nutzer auf Android 17 getestet; minSdk 36 bestätigt.
- Build #195: AppCompat 1.8.0 und AndroidX Core 1.19.1 erfolgreich durch CI gebaut.
- Build #196: Room 2.8.5 erfolgreich durch CI gebaut.
- Build #197: Lifecycle 2.11.1 erfolgreich durch CI gebaut.
- Build #198: Dokumentationsaktualisierung erfolgreich durch CI.
- Build #199: veraltete Crash-Log-Kompatibilität entfernt; CI erfolgreich.
- Build #200: Manrope als lokale variable TTF eingebunden; Google-Play-Services-Fontanbieter und Font-Zertifikate entfernt; CI erfolgreich.
- Build #201: SIL-OFL-1.1-Lizenz zusätzlich in `app/src/main/assets/` aufgenommen; Debug-CI erfolgreich.
- Build #207: JDK 21 und Robolectric 4.18.1 auf API 37; zwei DAO-Tests wegen falscher Annahmen zur generierten ID fehlgeschlagen.
- Build #208: DAO-Tests korrigiert; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #209: Dokumentation zu Build #208; Debug-CI erfolgreich.
- Build #210: drei Offline-Kurscache-Regressionstests ergänzt; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #213: temporären Diagnose-Schritt nach erfolgreicher Lizenzprüfung wieder aus dem CI-Workflow entfernt; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #214: Dokumentation zu Build #213; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #215: Dokumentation zu Build #214; Debug-CI erfolgreich und vom Nutzer bestätigt.
- Build #217: erster manueller Release-Test scheiterte am nicht vorhandenen Release-Testtask; Fehlerlog-Branchwechsel zusätzlich durch geändertes Main-Asset blockiert.
- Builds #218 und #219: Debug-CI nach Workflow-Korrektur erfolgreich. Release verwendet `testDebugUnitTest`, Release-Kurse liegen im Release-Source-Set, Fehlerlog setzt Checkout vor Branchwechsel zurück.
- Build #220: Release-Build scheiterte bei `minifyReleaseWithR8` an fehlender optionaler Klasse `lombok.Generated` aus EvalEx. Unit-Tests und Release-Lint liefen durch; keine APK erstellt/veröffentlicht.
- Build #230: Debug-CI nach ProGuard-Korrektur und Android-SDK-Cache erfolgreich; SDK-Cache im Cache-Miss-Fall angelegt. Release-R8-Pfad noch nicht validiert.
- Gezielte Korrektur: `-dontwarn lombok.Generated` in den App-ProGuard-Regeln. EvalEx deklariert Lombok upstream als `provided` (nicht als Laufzeitabhängigkeit); die Generated-Annotation ist für den App-Betrieb nicht erforderlich. Debug-CI Build #230 erfolgreich; Release-R8-Prüfung steht aus.
- Android-17-Gerätetest für Insets, Rechner, Umrechner, Einstellungen und Tastatur erfolgreich.
- Währungseingabe, Verlauf-Löschung und manuelle Kursaktualisierung erfolgreich getestet.
- Kursabrufe erfolgen ausschließlich manuell; Offlinekurse bleiben lokal verfügbar.
- Crash-Protokoll verwendet ausschließlich MediaStore.Downloads.
- App-ID: de.dasuku.calculator_inator; Namespace: com.inator.calculator.

## Modernisierungsfahrplan
1. Kotlin-Codeprüfung und Regressionstests für Übersetzung und Auswertung der Rechenlogik.
2. Room-Datenbank und Verlauf abschließend prüfen. Codeprüfung und Gerätetest abgeschlossen; DAO-Tests laufen seit Build #208 erfolgreich.
3. Bibliothekskompatibilität für Android 16/17 prüfen; keine Rücksicht auf ältere Android-Versionen. AppCompat 1.8.0, Core 1.19.1, Room 2.8.5 und Lifecycle 2.11.1 sind aktualisiert und per CI bestätigt. Coroutines 1.10.2 bleibt wegen Kotlin 2.2.10; Preference 1.2.1 und ConstraintLayout 2.2.2 sind stabil aktuell. Material Components 1.13.0 bleibt vorerst unverändert.
4. Lizenz- und F-Droid-Verträglichkeit aller Laufzeitabhängigkeiten prüfen. Direkte Laufzeitbibliotheken sind nach bisheriger Prüfung FOSS (überwiegend Apache-2.0). Manrope wird lokal unter SIL OFL 1.1 eingebunden; Lizenztext liegt im Repository und wird zusätzlich in die APK-Assets aufgenommen. Die Länderflaggen stammen aus dem ursprünglichen GPL-3.0-Projektstand (Commit `cf605bb`, 2021); die übrigen App-Vektorgrafiken wurden ebenfalls im GPL-lizenzierten Upstream-Projekt gepflegt. Build #212 hat den vollständigen transitiven `releaseRuntimeClasspath`-Baum erfasst. Enthalten sind AndroidX/Material, Kotlin/Coroutines, Room/SQLite, Retrofit/OkHttp/Okio, Gson, EvalEx sowie Annotation-Hilfsbibliotheken; sämtliche ermittelten Artefakte sind Apache-2.0-lizenziert. Keine GMS-/Play-Services-, Firebase-, Werbe- oder Analytics-Abhängigkeiten im Laufzeitbaum.
5. Unit-Tests, Lint und Offlinebetrieb vervollständigen. Room-DAO-Tests laufen mit Robolectric 4.18.1 auf API 37/JDK 21. Drei Offline-Cache-Tests prüfen die Asset-Initialisierung bei leerem Cache, den Vorrang eines vorhandenen lokalen Caches und die Reparatur eines unvollständigen Caches. Build #210 erfolgreich.
6. Release-Pfad und mitgelieferte Wechselkurse abschließend prüfen. Workflow-Korrektur durch Debug-Builds #218/#219 bestätigt. Release-Test #220 erreichte R8, scheiterte aber an optionaler EvalEx/Lombok-Metadatenklasse; ProGuard-Unterdrückung eng auf `lombok.Generated` begrenzt. Danach Debug-CI und erneuter manueller Release-/End-to-End-Test. Der Release-Kursdatensatz wird nur im Release-Source-Set erzeugt; Debug bleibt offline.
7. AGP/Gradle/Kotlin nur bei stabilen, kompatiblen Versionen aktualisieren.

## F-Droid-Hinweis
Das eigene Repository veröffentlicht signierte APKs aus GitHub Releases und erstellt daraus den F-Droid-Index. Für eine Aufnahme in das offizielle F-Droid-Hauptrepository wäre zusätzlich ein reproduzierbarer Quellcode-Build-Eintrag in den Metadaten erforderlich.

## Vorgehen
- Kleine, nachvollziehbare Schritte; pro Schritt ein Commit und ein Debug-CI-Lauf.
- Keine Rückwärtskompatibilität unter Android 16 einführen.
- Release ausschließlich nach ausdrücklicher Freigabe.

## Umrechner-Korrekturen (17.12.2026)
- Legacy verwendet für allgemeine App-Flächen `#1b1b1e`; die ausdrücklich gestalteten Rechner-Tastenbereiche behalten ihre bisherigen Sonderfarben. Material 3 bleibt dynamisch und unverändert.
- Umrechner und Währungsrechner: Eingabeboxen dezent schmaler, Schriftgröße unverändert; Legacy-Ecken leicht abgerundet. Legacy-Chips und Eingabefeldumrandungen blau (`#acc7ff`), ausgewählter Chip blau gefüllt mit schwarzer Schrift, übrige Texte weiß (`#fefefe`).
- Währungsrechner: „Aktualisieren“ bleibt blau; Kursdatum/-uhrzeit wird bei aktuellem Stand grün und bei veralteten/fehlenden Daten rot markiert.
- Winkel-Faktoren verwenden numerische Radiant-Konstanten statt des nicht auswertbaren Unicode-`π`-Tokens. Die Umrechnungsfunktion prüft Eingaben, Faktoren und Ergebnis; Komma-Dezimalwerte werden akzeptiert. Regressionstests ergänzt.
