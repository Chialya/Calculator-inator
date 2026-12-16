# Calculator-inator – Projektwissen

## Architektur
- Fork von prathameshmm02/Calculator-inator, GPL-3.0.
- Paket com.inator.calculator; App-ID de.dasuku.calculator_inator.
- MainActivity verwendet ViewPager2 mit Rechner, Einheitenumrechner und Währungsumrechner.
- Währungsdaten liegen lokal in SharedPreferences; Frankfurter v1 wird nur manuell aufgerufen.
- Ausschließlich _updated_at dokumentiert einen erfolgreichen manuellen Kursabruf; das Offline-Asset-Datum zählt nicht.

## Crash-Protokoll
- App.onCreate() installiert CrashLogHandler als Thread.UncaughtExceptionHandler.
- Bei unbehandeltem Absturz wird ein einzelner Bericht geschrieben; danach wird Androids vorheriger Handler aufgerufen.
- Android 10+ nutzt MediaStore.Downloads im Ordner Downloads/Calculator-inator; eine vorhandene Datei gleichen Namens wird ersetzt.
- Android 5 bis 9 nutzt den App-spezifischen externen Download-Ordner ohne zusätzliche Speicherberechtigung.
- Inhalt: Zeitstempel, App-Version/Buildnummer, Hersteller/Modell, Android-Version/API, Threadname und Stacktrace, maximal 12.000 Zeichen.
- Keine Logcat-Daueraufzeichnung, Eingabewerte, Verlaufseinträge oder SharedPreferences.
- Schreibfehler dürfen den ursprünglichen Absturzhandler nicht blockieren.

## Technische Randbedingungen
- minSdk 21, compileSdk 37, targetSdk 37, JDK 17.
