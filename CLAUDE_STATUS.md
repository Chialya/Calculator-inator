# Calculator-inator – Arbeitsstatus

Stand: 16.12.2026
Branch: main
HEAD vor diesem Arbeitsschritt: bd899292746a7c1fc22acb40a2e2114573089c3e

## Abgeschlossen
- Android-17-Kompatibilität und Edge-to-edge.
- Rechner-, Umrechner- und Währungseingabe auf dem Pixel 7 getestet.
- Verlauf-Löschung mit Undo/Timer getestet.
- Manuelle Wechselkursaktualisierung und Offline-Cache.
- Crash-Protokoll; Build #188 und Fußzeilen-Fix vom Nutzer als fehlerfrei bestätigt.

## Aktuell
- Schritt 4: Kotlin-Codeprüfung und Regressionstests.
- Erster Teil: automatisierte Tests für die reine Ausdrucksübersetzung und Zahlenformatierung.
- Noch offen: Room/Verlauf-Prüfung, Abhängigkeits-/Lizenzprüfung, vollständige Tests und Release-Abschlussprüfung.

## Regeln
- minSdk 21 beibehalten.
- Kleine Änderungen, nach jedem Code-Commit Debug-CI.
- Kein Release ohne ausdrückliche Freigabe.
