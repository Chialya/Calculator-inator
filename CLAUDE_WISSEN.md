# Calculator-inator – Projektwissen

## Architektur
- Fork von prathameshmm02/Calculator-inator, GPL-3.0-only.
- Paket com.inator.calculator; App-ID de.dasuku.calculator_inator.
- MainActivity verwendet ViewPager2 mit Rechner, Einheitenumrechner und Währungsumrechner.
- Währungsdaten liegen lokal in SharedPreferences; Frankfurter v1 wird nur manuell aufgerufen.
- Ausschließlich _updated_at dokumentiert einen erfolgreichen manuellen Kursabruf; das Offline-Asset-Datum zählt nicht.

## Schriftart
- Manrope wird lokal als variable TTF eingebunden; Lizenz SIL Open Font License 1.1, Lizenzdatei unter `licenses/Manrope-OFL.txt`.
- Kein Google-Play-Services-Fontanbieter und keine Font-Provider-Zertifikate.

## Crash-Protokoll
- App.onCreate() installiert CrashLogHandler als Thread.UncaughtExceptionHandler.
- Bei unbehandeltem Absturz wird ein einzelner Bericht geschrieben; danach wird Androids vorheriger Handler aufgerufen.
- Der Bericht wird ausschließlich über MediaStore.Downloads im Ordner Downloads/Calculator-inator gespeichert; eine vorhandene Datei gleichen Namens wird ersetzt.
- Inhalt: Zeitstempel, App-Version/Buildnummer, Hersteller/Modell, Android-Version/API, Threadname und Stacktrace, maximal 12.000 Zeichen.
- Keine Logcat-Daueraufzeichnung, Eingabewerte, Verlaufseinträge oder SharedPreferences.
- Schreibfehler dürfen den ursprünglichen Absturzhandler nicht blockieren.

## Technische Randbedingungen
- minSdk 36 (Android 16), compileSdk 37, targetSdk 37, JDK 17.
