# Calculator-inator – Arbeitsstatus

Stand: 16.12.2026
Branch: main
HEAD: 96aa1c8ac45f73247f0c04b0f096ddbc1c7c06e3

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
- Build #197: Lifecycle 2.11.1 erfolgreich durch CI.

## Aktuell
- Schritt 3: Bibliothekskompatibilität für Android 16/17 weitgehend abgeschlossen.
- Verbindliche Plattformbasis: minSdk 36 (Android 16), targetSdk 37 (Android 17). Android 15 und älter werden nicht unterstützt.
- Der zwischenzeitliche Desugaring-Ansatz für alte Android-Versionen wurde verworfen; keine zusätzliche Desugaring-Abhängigkeit.
- CrashLogHandler wird bereinigt: API-28-Versionsabfrage und Android-5-bis-9-Speicherfallback entfallen, da minSdk 36 gilt; CI steht aus.
- Room-/Verlaufsprüfung inklusive Build #191 auf dem Gerät abgeschlossen; DAO-Unit-Tests folgen in Schritt 5.
- Coroutines bleibt auf 1.10.2: Coroutines 1.11.0 setzt laut Upstream-Empfehlung Kotlin 2.2.20 voraus; das Projekt verwendet Kotlin 2.2.10.
- Preference 1.2.1 ist weiterhin stabil aktuell; ConstraintLayout 2.2.2 ist aktuell.
- Material Components 1.14.0 bleibt wegen der umfangreichen Expressive-Änderungen zunächst außen vor; aktuell verwendet das Projekt 1.13.0.
- Lizenzprüfung und DAO-Unit-Tests folgen.

## Regeln
- minSdk 36 (Android 16) beibehalten.
- Kleine Änderungen, nach jedem Code-Commit Debug-CI.
- Kein Release ohne ausdrückliche Freigabe.
