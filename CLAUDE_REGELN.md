# Regeln

## Arbeitsweise
- Kommunikation: Deutsch, knapp, einfache Sprache. Dem Nutzer präzise sagen, wenn er selbst etwas tun muss.
- Jede Änderung nur nach Freigabe des Nutzers. Kleine Schritte, je ein Commit + Push.
- Eindeutige Fehler (Tippfehler, tote Links, nachweislich falsche Werte, toter Code) direkt bereinigen, auch in Nachbar-Repos. Bei Geschmacks-/Architekturfragen erst fragen.
- Andere Claude-Instanzen oder der Nutzer ändern das Repo evtl. ohne Doku-Update: im Zweifel `git log` und echte Dateien prüfen.
- Dokumentierte Entscheidungen sind nicht endgültig; bei Unsicherheit nachfragen.
- Bibliotheksversionen vor jedem Schritt per Suche prüfen, nie aus dem Gedächtnis.
- Erfolg erst melden, wenn Nutzer grünen CI-Lauf oder Gerätetest bestätigt.

## Plattform
- minSdk 36 (Android 16), compile/targetSdk 37. Keine Kompatibilitätsschichten/Desugaring für ältere Versionen; Altlasten entfernen.

## CI (Details `CLAUDE_CI.md`)
- Normaler Push baut nichts. Debug-Build nur per eigener Commit-Zeile `Build-Mode: debug`, und nur wenn er die Änderung sinnvoll prüft. Doku-Änderungen: nie bauen.
- Diese Marke in erklärendem Text **nie als eigene Zeile** schreiben (löste am 15.12.2026 ungewollt einen Release aus).
- Release nur per manuellem „Run workflow“ (Dropdown „release“) durch den Nutzer, nur nach ausdrücklicher Freigabe.

## Nachbar-Repo
- `Chialya/FDroid-Repository` (main = Workflows/Metadaten, gh-pages = Index). Bei App-ID-, Namens- oder Versionsänderungen dort mitprüfen (`publish-fdroid.yml`, Metadaten-Dateiname).
