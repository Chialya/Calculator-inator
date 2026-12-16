# Calculator-inator – Arbeitsstatus

Stand: 16.12.2026
Branch: main
HEAD: main

## Abgeschlossen
- Android-17-Kompatibilität und Edge-to-edge.
- Rechner-, Umrechner- und Währungseingabe auf dem Pixel 7 getestet.
- Verlauf-Löschung mit Undo/Timer getestet.
- Manuelle Wechselkursaktualisierung und Offline-Cache.
- Crash-Protokoll integriert.
- Build #188 vom Nutzer auf dem Gerät als fehlerfrei bestätigt.
- Build #189 CI erfolgreich; nicht manuell getestet.
- Build #190 CI erfolgreich und vom Nutzer getestet.
- Build #191 CI erfolgreich und vom Nutzer getestet; Verlauf-Lifecycle-Fix bestätigt.

## Aktuell
- Schritt 3: Bibliothekskompatibilität und minSdk-21-Verträglichkeit.
- Schritte 1 und 2 abgeschlossen; Room-Codeprüfung und Verlauf-Lifecycle-Fix auf dem Gerät bestätigt. DAO-Unit-Tests sind Teil von Schritt 5.
- EvalEx 3.8.0 verwendet in seiner Standardkonfiguration Java-11-APIs wie `java.time`, `List.of()` und `Map.entry()`. Ohne Core-Library-Desugaring wären diese APIs auf minSdk 21 nicht zuverlässig verfügbar.
- Build-Konfiguration ergänzt deshalb `desugar_jdk_libs:2.1.5`; CI muss die Änderung noch bestätigen. Danach Lizenz-/F-Droid-Verträglichkeit dieser zusätzlichen Build-Abhängigkeit prüfen.
- Noch offen: API-21-Laufzeitnachweis, übrige Abhängigkeitsprüfung, Lizenzprüfung, vollständige Tests und Release-Abschlussprüfung.

## Regeln
- minSdk 21 beibehalten.
- Kleine Änderungen, nach jedem Code-Commit Debug-CI.
- Kein Release ohne ausdrückliche Freigabe.
