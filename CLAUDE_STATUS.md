# Calculator-inator – Arbeitsstatus

Stand: 16.12.2026
Branch: main
HEAD: 6fd421eb7852a7ecf3e9a7ae29c3199d7610d1ff

## Abgeschlossen
- Android-17-Kompatibilität und Edge-to-edge.
- Rechner-, Umrechner- und Währungseingabe auf dem Pixel 7 getestet.
- Verlauf-Löschung mit Undo/Timer getestet.
- Manuelle Wechselkursaktualisierung und Offline-Cache.
- Crash-Protokoll integriert.
- Build #188 vom Nutzer auf dem Gerät als fehlerfrei bestätigt.
- Build #189 CI erfolgreich; nicht manuell getestet.
- Build #190 CI erfolgreich und vom Nutzer getestet.

## Aktuell
- Schritt 4: Kotlin-Codeprüfung und Regressionstests.
- Ausdrucksübersetzung und tatsächliche EvalEx-Auswertung durch Tests abgedeckt.
- Room-/Verlaufsprüfung: Datenbankinitialisierung ist threadsicher; DAO-Lesezugriff ist stabil sortiert; Schreibzugriffe laufen über IO-Coroutines.
- Gefundene Lifecycle-Lücke: verzögerte Swipe-Löschungen konnten beim Zerstören der History-View im alten Adapter weiterlaufen. Fix in Build #191: offene Löschungen werden beim Zerstören der View committed und Handler-Callbacks damit beendet.
- Noch offen: Room-/Verlauf-Gerätetest, Abhängigkeits-/Lizenzprüfung, vollständige Tests und Release-Abschlussprüfung.

## Regeln
- minSdk 21 beibehalten.
- Kleine Änderungen, nach jedem Code-Commit Debug-CI.
- Kein Release ohne ausdrückliche Freigabe.
