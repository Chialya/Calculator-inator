# Calculator-inator – Ziel, Status und Modernisierungsplan

## Ziel
Die App wird technisch modernisiert und bleibt funktional/optisch möglichst nah am bisherigen Calculator-inator.
- Programmiersprache: Kotlin.
- Zielplattform: Android 16/17 (compileSdk 37, targetSdk 37).
- minSdk 21 bleibt erhalten.
- Keine unnötige Neuentwicklung oder Architektur-Umbauten. App-ID, Signatur und F-Droid-Veröffentlichung bleiben erhalten.

## Aktueller Stand (16.12.2026)
- Wechselkursabrufe sind ausschließlich manuell; Offlinekurse bleiben lokal verfügbar.
- Android-17-Gerätetest für Insets, Rechner, Umrechner, Einstellungen und Tastatur war erfolgreich.
- Währungseingabe und Verlauf-Löschverhalten sind vom Nutzer erfolgreich getestet.
- Die Builds #186 und #187 stürzten beim Auflösen des eigenen Theme-Attributs `rateInfoErrorColor` ab. Das Attribut wurde deshalb vollständig entfernt; die Fußzeilenfarben werden direkt aus Day-/Night-Farbressourcen geladen.
- App-ID: de.dasuku.calculator_inator; Namespace: com.inator.calculator.

## Laufende Arbeiten
- Crash-Protokoll: Bei unbehandeltem Absturz wird eine Datei calculator-inator-crash.txt geschrieben. Android 10+ speichert sie unter Downloads/Calculator-inator; ältere Android-Versionen nutzen den App-spezifischen Download-Ordner. Enthalten sind Zeitpunkt, App-Version, Gerät, Android-Version, Thread und maximal 12.000 Zeichen Stacktrace. Keine laufenden Logs, Eingaben oder Berechnungsverläufe. Danach wird Androids ursprünglicher Absturzhandler aufgerufen.
- Währungsfußzeile anhand des Crash-Berichts gezielt reparieren; keine spekulativen Änderungen.

## Vorgehen
- Kleine, nachvollziehbare Commits.
- Nach jedem relevanten Code-Commit Debug-Build auslösen und CI-Ergebnis prüfen.
- Release ausschließlich nach ausdrücklicher Freigabe.
