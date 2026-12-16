# Calculator-inator – Arbeitsstatus

Stand: 16.12.2026
Branch: main
HEAD: e2c93967a5c7cda1cd77cb69dae188133d805c2c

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
- Schritt 3: Bibliothekskompatibilität für Android 16/17.
- Verbindliche Plattformbasis: minSdk 36 (Android 16), targetSdk 37 (Android 17). Android 15 und älter werden nicht unterstützt.
- Build #193 (Commit e2c9396) erfolgreich und auf Android 17 getestet.
- Der zwischenzeitliche Desugaring-Ansatz für alte Android-Versionen wurde verworfen; keine zusätzliche Desugaring-Abhängigkeit.
- Room-/Verlaufsprüfung inklusive Build #191 auf dem Gerät abgeschlossen; DAO-Unit-Tests folgen in Schritt 5.
- Bibliotheksprüfung: AppCompat/Core als erster isolierter Update-Schritt auf 1.8.0/1.19.1 angehoben; weitere Updates folgen getrennt nach CI- und Gerätetests.
- Noch offen: Room/Lifecycle/Coroutines prüfen und aktualisieren, Lizenzprüfung, vollständige Tests und Release-Abschlussprüfung.

## Regeln
- minSdk 36 (Android 16) beibehalten.
- Kleine Änderungen, nach jedem Code-Commit Debug-CI.
- Kein Release ohne ausdrückliche Freigabe.
