# Calculator-inator – Arbeitsstatus

Stand: 16.12.2026
Branch: main
HEAD: db046c1443d7a3075e02a77963d90542b9ebb51b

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
- Build #193 CI erfolgreich und auf Android 17 getestet; minSdk 36 bestätigt.
- Build #195: AppCompat 1.8.0 und Core 1.19.1 erfolgreich durch CI.
- Build #196: Room 2.8.5 erfolgreich durch CI.

## Aktuell
- Schritt 3: Bibliothekskompatibilität für Android 16/17.
- Verbindliche Plattformbasis: minSdk 36 (Android 16), targetSdk 37 (Android 17). Android 15 und älter werden nicht unterstützt.
- Der zwischenzeitliche Desugaring-Ansatz für alte Android-Versionen wurde verworfen; keine zusätzliche Desugaring-Abhängigkeit.
- Room-/Verlaufsprüfung inklusive Build #191 auf dem Gerät abgeschlossen; DAO-Unit-Tests folgen in Schritt 5.
- Lifecycle wird von 2.6.1 auf 2.11.1 aktualisiert; CI-Ergebnis steht aus.
- Coroutines 1.11.0 ist noch auf Kotlin-2.2.10-Kompatibilität zu prüfen.
- Danach folgen Lizenzprüfung, vollständige Tests und Release-Abschlussprüfung.

## Regeln
- minSdk 36 (Android 16) beibehalten.
- Kleine Änderungen, nach jedem Code-Commit Debug-CI.
- Kein Release ohne ausdrückliche Freigabe.
