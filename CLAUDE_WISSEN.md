# Calculator-inator – Projektwissen

## Architektur
- Fork von prathameshmm02/Calculator-inator, GPL-3.0-only.
- Paket com.inator.calculator; App-ID de.dasuku.calculator_inator.
- MainActivity verwendet ViewPager2 mit Rechner, Einheitenumrechner und Währungsumrechner.
- Währungsdaten liegen lokal in SharedPreferences; Frankfurter v1 wird nur manuell aufgerufen.
- Ausschließlich _updated_at dokumentiert einen erfolgreichen manuellen Kursabruf; das Offline-Asset-Datum zählt nicht.

## Schriftart
- Manrope wird als lokale variable TTF unter `app/src/main/res/font/manrope.ttf` eingebunden.
- Lizenz: SIL Open Font License 1.1; Lizenztext liegt unter `licenses/Manrope-OFL.txt` und wird zusätzlich nach `app/src/main/assets/licenses/Manrope-OFL.txt` kopiert, damit er mit der Schrift in der APK ausgeliefert wird.
- Kein Google-Play-Services-Fontanbieter und keine Font-Provider-Zertifikate.

## Crash-Protokoll
- App.onCreate() installiert CrashLogHandler als Thread.UncaughtExceptionHandler.
- Bei unbehandeltem Absturz wird ein einzelner Bericht geschrieben; danach wird Androids vorheriger Handler aufgerufen.
- Der Bericht wird ausschließlich über MediaStore.Downloads im Ordner Downloads/Calculator-inator gespeichert; eine vorhandene Datei gleichen Namens wird ersetzt.
- Inhalt: Zeitstempel, App-Version/Buildnummer, Hersteller/Modell, Android-Version/API, Threadname und Stacktrace, maximal 12.000 Zeichen.
- Keine Logcat-Daueraufzeichnung, Eingabewerte, Verlaufseinträge oder SharedPreferences.
- Schreibfehler dürfen den ursprünglichen Absturzhandler nicht blockieren.

## Technische Randbedingungen
- minSdk 36 (Android 16), compileSdk 37, targetSdk 37.
- JDK 21 für Gradle/CI und Robolectric; Java-Quell-/Bytecodeziel bleibt 17.

## Room-DAO-Tests
- Lokale JVM-Tests verwenden Robolectric 4.18.1 mit SDK 37 und `androidx.arch.core:core-testing` 2.2.0.
- Robolectric 4.18.1 benötigt für Android API 36/37 Java 21; CI und Gradle-Java-Toolchain verwenden deshalb JDK 21. Die App bleibt bei minSdk 36 / targetSdk 37.
- Die Datenbank wird pro Test als In-Memory-Room-Datenbank angelegt und danach geschlossen.
- `HistoryDao.insert` liefert `Unit`; die automatisch generierte ID wird nicht in das übergebene Entity-Objekt zurückgeschrieben. Tests lesen sie deshalb aus dem von Room beobachteten Datenbankergebnis.
- Getestet werden Insert/Auto-ID, LiveData-Reihenfolge, Löschen eines Eintrags und vollständiges Leeren.
