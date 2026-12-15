name: Android CI

on:
  push:
    branches: [ main ]
  workflow_dispatch:
    inputs:
      mode:
        description: 'Was soll gebaut werden?'
        type: choice
        options:
          - debug
          - release
        default: debug

permissions:
  contents: write

jobs:
  # Einzige Stelle, an der entschieden wird, OB und WAS in diesem Lauf gebaut wird.
  #
  # Push (git push / Datei-Upload im Web):
  #   - Nur ein Debug-Build ist darüber auslösbar, und auch das nur, wenn die
  #     Commit-Nachricht eine EIGENE, EXAKTE Zeile "Build-Mode: debug" enthält
  #     (Groß-/Kleinschreibung egal, Leerzeichen drumherum egal). Die Zeile muss
  #     für sich allein stehen - kommt der Text nur irgendwo in einem Satz vor
  #     (z. B. in einer Erklärung dieses Mechanismus), zählt das NICHT als Treffer.
  #     Damit kann z. B. ein Commit, der diesen Workflow selbst beschreibt, sich
  #     nicht versehentlich selbst auslösen.
  #   - Release ist über einen Push NIE auslösbar, auch nicht mit irgendeiner
  #     Commit-Marke. Das verhindert kategorisch ein versehentliches Release.
  #   - Ohne diese exakte Zeile: mode=none, der build-Job läuft gar nicht erst an
  #     (kein Checkout, kein Gradle, keine APK) - egal was/wie viele Dateien
  #     geändert wurden.
  #
  # Manueller Lauf ("Run workflow"):
  #   - mode = Auswahl im Dropdown (debug oder release). Das ist der EINZIGE Weg,
  #     einen Release-Build + Veröffentlichung anzustoßen.
  determine-mode:
    runs-on: ubuntu-latest
    outputs:
      mode: ${{ steps.mode.outputs.mode }}
    steps:
      - name: Modus bestimmen
        id: mode
        shell: bash
        run: |
          set -euo pipefail
          if [ "${{ github.event_name }}" = "workflow_dispatch" ]; then
            MODE="${{ inputs.mode }}"
          elif [ "${{ github.event_name }}" = "push" ]; then
            MSG=$(cat <<'EOF'
          ${{ github.event.head_commit.message }}
          EOF
          )
            # ^...$ verankert pro Zeile (grep arbeitet zeilenweise) - es zaehlt
            # nur eine Zeile, die GENAU (abgesehen von Leerraum) "Build-Mode: debug"
            # lautet, niemals ein Teiltreffer irgendwo im Fliesstext.
            if printf '%s\n' "$MSG" | grep -Eqi '^[[:space:]]*Build-Mode:[[:space:]]*debug[[:space:]]*$'; then
              MODE="debug"
            else
              MODE="none"
            fi
          else
            MODE="none"
          fi
          echo "Ermittelter Modus: $MODE"
          echo "mode=$MODE" >> "$GITHUB_OUTPUT"

  build:
    needs: determine-mode
    if: needs.determine-mode.outputs.mode != 'none'
    outputs:
      version_name: ${{ steps.version.outputs.version_name }}

    runs-on: ubuntu-latest
    env:
      IS_RELEASE: ${{ needs.determine-mode.outputs.mode == 'release' }}

    steps:
    - uses: actions/checkout@v3
    - name: set up JDK 17
      uses: actions/setup-java@v3
      with:
        java-version: '17'
        distribution: 'temurin'
        cache: gradle

    - name: Grant execute permission for gradlew
      run: chmod +x gradlew

    # Versionsbezeichnung aus Build-Nummer + Datum/Uhrzeit statt einer statischen Nummer,
    # die mit der des Original-Projekts identisch waere (versionCode 7 / versionName 1.3.0).
    # versionCode bleibt dadurch ausserdem bei jedem Lauf eindeutig steigend.
    - name: Versionsbezeichnung festlegen
      id: version
      shell: bash
      run: |
        set -euo pipefail
        BUILD_TIME="$(TZ='Europe/Berlin' date +'%d.%m.%Y %H:%M')"
        VERSION_NAME="Build ${{ github.run_number }} ($BUILD_TIME)"
        echo "ANDROID_VERSION_CODE=${{ github.run_number }}" >> "$GITHUB_ENV"
        echo "ANDROID_VERSION_NAME=$VERSION_NAME" >> "$GITHUB_ENV"
        echo "version_name=$VERSION_NAME" >> "$GITHUB_OUTPUT"

    # Entschlüsselt den Release-Signierschlüssel aus dem Secret DSK_SIGNING (Base64-codierte
    # .jks-Datei) in einen temporären Pfad und prüft mit keytool, dass Alias und Passwort
    # passen, bevor der eigentliche Build startet. Der Pfad landet als nicht-geheimer Wert
    # in ANDROID_KEYSTORE_PATH (GITHUB_ENV); die Passwörter selbst werden nirgends geloggt.
    # Läuft nur bei mode=release - und das ist (siehe oben) ausschliesslich über einen
    # manuellen Lauf erreichbar, nie über einen Push.
    - name: DSK-Signierschlüssel vorbereiten
      if: env.IS_RELEASE == 'true'
      shell: bash
      env:
        DSK_SIGNING: ${{ secrets.DSK_SIGNING }}
        ANDROID_KEYSTORE_PASSWORD: ${{ secrets.ANDROID_KEYSTORE_PASSWORD }}
        ANDROID_KEY_ALIAS: ${{ secrets.ANDROID_KEY_ALIAS }}
      run: |
        set -euo pipefail
        test -n "${DSK_SIGNING:-}"
        test -n "${ANDROID_KEYSTORE_PASSWORD:-}"
        test -n "${ANDROID_KEY_ALIAS:-}"
        echo "$DSK_SIGNING" | base64 --decode > "$RUNNER_TEMP/dsk-signing.jks"
        test -s "$RUNNER_TEMP/dsk-signing.jks"
        keytool -list -keystore "$RUNNER_TEMP/dsk-signing.jks" \
          -storepass "$ANDROID_KEYSTORE_PASSWORD" -alias "$ANDROID_KEY_ALIAS" >/dev/null
        echo "ANDROID_KEYSTORE_PATH=$RUNNER_TEMP/dsk-signing.jks" >> "$GITHUB_ENV"

    # mode=release: baut NUR die signierte Release-Variante (inkl. vollem "build",
    # das auch die Release-Tests/Lint mit abdeckt) - es entsteht dabei bewusst
    # keine Debug-APK. mode=debug: baut NUR die Debug-Variante. Beide Modi sind
    # exklusiv, nie wird in einem Lauf beides gebaut.
    - name: Build with Gradle
      shell: bash
      env:
        ANDROID_KEYSTORE_PASSWORD: ${{ secrets.ANDROID_KEYSTORE_PASSWORD }}
        ANDROID_KEY_ALIAS: ${{ secrets.ANDROID_KEY_ALIAS }}
        ANDROID_KEY_PASSWORD: ${{ secrets.ANDROID_KEY_PASSWORD }}
      run: |
        set -euo pipefail
        if [ "$IS_RELEASE" = "true" ]; then
          ./gradlew assembleRelease testReleaseUnitTest lintRelease 2>&1 | tee build.log
        else
          ./gradlew assembleDebug testDebugUnitTest lintDebug 2>&1 | tee build.log
        fi

    - name: Debug-APK als Artifact hochladen
      if: success() && env.IS_RELEASE == 'false'
      uses: actions/upload-artifact@v4
      with:
        name: debug-apk
        path: app/build/outputs/apk/debug/*.apk
        if-no-files-found: warn

    - name: Signierte Release-APK als Artifact hochladen
      if: success() && env.IS_RELEASE == 'true'
      uses: actions/upload-artifact@v4
      with:
        name: release-apk
        path: app/build/outputs/apk/release/*.apk
        if-no-files-found: warn

    - name: Build-Log in Job-Zusammenfassung
      if: failure()
      run: |
        set +e
        {
          echo '### Build fehlgeschlagen – letzte 200 Zeilen'
          echo '```'
          if [ -f build.log ]; then
            tail -n 200 build.log
          else
            echo "Kein build.log vorhanden - der Fehlschlag ist vor dem Schritt \"Build with Gradle\" aufgetreten (z. B. beim Checkout oder bei Setup-Java)."
          fi
          echo '```'
        } >> "$GITHUB_STEP_SUMMARY"

    # Committet den Fehlerausschnitt auf den eigenen Branch "ci-logs".
    # Dieser Branch ist NICHT in "on: push" eingetragen, löst also keinen neuen Lauf aus.
    # Der Inhalt ist als rohe Datei ohne GitHub-Login lesbar, z. B. über
    # https://raw.githubusercontent.com/<owner>/<repo>/ci-logs/ci-last-error.log
    #
    # Wichtig: "set +e" steht bewusst ganz oben. Ohne das bricht die Standard-Shell
    # von GitHub Actions (läuft mit "-e", d. h. erster Fehler beendet das Skript sofort)
    # genau dann ab, wenn build.log fehlt (Fehlschlag vor dem Gradle-Build) - und dann
    # würde auch "git push" nie ausgeführt, der ci-logs-Branch bliebe veraltet stehen.
    - name: Build-Fehler auf ci-logs committen
      if: failure()
      run: |
        set +e

        if [ -f build.log ]; then
          tail -n 200 build.log > ci-last-error.log
        else
          echo "Kein build.log vorhanden - der Fehlschlag ist vor dem Schritt \"Build with Gradle\" aufgetreten (z. B. beim Checkout oder bei Setup-Java). Die genaue Fehlermeldung steht nur im Job-Log in der GitHub-Oberfläche." > ci-last-error.log
        fi
        {
          echo ""
          echo "---"
          echo "Run: $GITHUB_SERVER_URL/$GITHUB_REPOSITORY/actions/runs/$GITHUB_RUN_ID"
          echo "Commit: $GITHUB_SHA"
          echo "Zeit: $(date -u +%Y-%m-%dT%H:%M:%SZ)"
        } >> ci-last-error.log

        git config user.name "github-actions[bot]"
        git config user.email "github-actions[bot]@users.noreply.github.com"

        git fetch origin ci-logs
        if git show-ref --verify --quiet refs/remotes/origin/ci-logs; then
          git checkout -B ci-logs origin/ci-logs
        else
          git checkout --orphan ci-logs
          git rm -rf . >/dev/null 2>&1
        fi

        git add ci-last-error.log
        git commit -m "CI-Fehlerbericht für $GITHUB_SHA"
        git push origin ci-logs

  # Läuft nur bei mode=release - und das ist ausschliesslich über einen manuellen
  # "Run workflow"-Lauf mit Dropdown-Auswahl "release" erreichbar, niemals über
  # einen Push. Veröffentlicht die signierte Release-APK aus dem build-Job als
  # GitHub-Release in diesem Repository UND im Repository FDroid-Repository und
  # stößt dort per repository_dispatch die Aktualisierung des F-Droid-Index an.
  publish-release:
    name: Release veröffentlichen und F-Droid-Index anstoßen
    needs: [ determine-mode, build ]
    if: needs.determine-mode.outputs.mode == 'release'
    runs-on: ubuntu-latest
    permissions:
      contents: write
    steps:
      - name: Signierte Release-APK herunterladen
        uses: actions/download-artifact@v4
        with:
          name: release-apk
          path: apk

      - name: Release in Calculator-inator und FDroid-Repository veröffentlichen
        shell: bash
        env:
          GH_TOKEN: ${{ github.token }}
          FDROID_REPO_TOKEN: ${{ secrets.FDROID_REPO_TOKEN }}
          VERSION_NAME: ${{ needs.build.outputs.version_name }}
        run: |
          set -euo pipefail
          test -n "$GH_TOKEN"
          test -n "$FDROID_REPO_TOKEN" || { echo "GitHub Secret FDROID_REPO_TOKEN fehlt."; exit 1; }

          APK=$(find apk -maxdepth 1 -name '*.apk' -print -quit)
          test -n "$APK" || { echo "Keine Release-APK im Artifact gefunden."; exit 1; }
          RELEASE_APK="calculator-inator-${{ github.run_number }}.apk"
          mv "$APK" "$RELEASE_APK"

          TAG="calculator-inator-build-${{ github.run_number }}"
          TITLE="Calculator-inator – $VERSION_NAME"
          NOTES="Calculator-inator: Android-Taschenrechner mit Einheiten- und Währungsumrechner. Zum Installieren die APK herunterladen und öffnen."

          GH_TOKEN="$GH_TOKEN" gh release create "$TAG" "$RELEASE_APK" \
            --repo "${{ github.repository }}" \
            --target "${{ github.sha }}" \
            --title "$TITLE" \
            --notes "$NOTES"

          GH_TOKEN="$FDROID_REPO_TOKEN" gh release create "$TAG" "$RELEASE_APK" \
            --repo Chialya/FDroid-Repository \
            --title "$TITLE" \
            --notes "$NOTES"

          GH_TOKEN="$FDROID_REPO_TOKEN" gh api --method POST repos/Chialya/FDroid-Repository/dispatches \
            -f event_type=calculator-inator-apk-ready \
            -F client_payload[tag]="$TAG"
          echo "Calculator-inator-APK in beiden Repositories veröffentlicht; F-Droid-Indexierung angestoßen."
