# Calculator-inator – Claude-Einstieg

Maßgeblich sind die Aufträge des Nutzers und diese Dateien:
- `CLAUDE_PLAN.md`: Ziel, Regeln, offene Punkte und Fortschritt – zu Beginn lesen.
- `CLAUDE_WISSEN.md`: technisches Projektwissen und Prüfergebnisse – bei Bedarf lesen.

## Rahmen
- Claude arbeitet im normalen Chat (nicht Claude Code) und greift über den GitHub-Connector auf die Repos des Nutzers `Chialya` zu. Lesen und Schreiben funktionierten zuletzt. Scheitert Schreiben mit „403 Resource not accessible by integration“, liegt es an den Rechten der Verbindung: kurz melden, keine Einstellungen raten.
- Im Chat kann nichts gebaut oder auf dem Gerät getestet werden. Builds laufen beim Nutzer über GitHub Actions. Erfolg nie ohne Beleg melden.
- **CI-Fehler auslesen:** Die GitHub-Schnittstelle für Claude Chat kann keine Actions-Logs lesen (nur Commits/Dateien/Issues/PRs). Der Workflow `.github/workflows/android.yml` schreibt deshalb bei jedem Fehlschlag die letzten 200 Zeilen des Build-Logs automatisch in die Datei `ci-last-error.log` auf dem separaten Branch `ci-logs` (löst selbst keinen neuen CI-Lauf aus). Auslesen mit `get_file_contents`, Pfad `ci-last-error.log`, `ref: refs/heads/ci-logs`.
- Kommunikation: Deutsch, knapp, Alltagssprache, beim Thema bleiben. Offen sagen, was nicht geprüft ist oder unbekannt bleibt; nichts raten.
- Weitere Repos des Nutzers mit eigenen `CLAUDE_*.md`-Dateien: `Chialya/shade` (Android-Launcher, enthält auch die Regeln zur gemeinsamen F-Droid-Paketquelle) und `Chialya/SynoCourier`.
- Secrets und Signaturschlüssel nie auslesen oder ausgeben. App-ID, Signatur und CI-Workflows nur mit ausdrücklicher Freigabe ändern.
- Signierung: Auch Debug-Builds werden mit dem dsk-Schlüssel signiert (nicht mehr mit dem Android-Debug-Key).

## Start jeder Session
1. Aktuellen Stand von `main` holen und Branch prüfen.
2. `CLAUDE_PLAN.md` lesen.
3. Nur die für den Auftrag nötigen Quelldateien öffnen.

Änderungen nur nach Freigabe des Nutzers. Jede Änderung committen und pushen; danach `CLAUDE_PLAN.md` aktualisieren. Markdown-Dateien kurz halten: Veraltetes ersetzen statt anhängen.
