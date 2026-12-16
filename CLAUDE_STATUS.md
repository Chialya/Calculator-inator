# Calculator-inator – Arbeitsstatus

Stand: 16.12.2026
Branch: main
HEAD: 7d31c1ea687ec35c7b626b5d40fdfce682cfad65

## Abgeschlossen
- Android-17-Kompatibilität und Edge-to-edge.
- Rechner-, Umrechner- und Währungseingabe auf dem Pixel 7 getestet.
- Verlauf-Löschung mit Undo/Timer getestet.
- Manuelle Wechselkursaktualisierung und Offline-Cache.
- Crash-Protokoll integriert.
- Build #188 vom Nutzer als fehlerfrei getestet bestätigt.
- Build #189 CI erfolgreich; Gerätetest nicht erfolgt.

## Aktuell
- Schritt 4: Kotlin-Codeprüfung und Regressionstests.
- Regressionstests für Ausdrucksübersetzung vorhanden.
- Aktueller Schritt: automatisierte Tests der tatsächlichen EvalEx-Auswertung.
- Noch offen: Room/Verlauf-Prüfung, Abhängigkeits-/Lizenzprüfung, vollständige Tests und Release-Abschlussprüfung.

## Regeln
- minSdk 21 beibehalten.
- Kleine Änderungen, nach jedem Code-Commit Debug-CI.
- Kein Release ohne ausdrückliche Freigabe.
