# Fork „Einkaufsliste (Familie)“

Fork von [otherworld-dev/Shopping-List-Android](https://github.com/otherworld-dev/Shopping-List-Android)
mit eigenem Aussehen und zwei Zusatzfunktionen. Lizenz wie das Original: AGPL-3.0-or-later.

## Zweige

| Zweig | Inhalt |
|---|---|
| `dev` | unsere Änderungen plus nachts das Original; Standardzweig, aus ihm werden die APKs gebaut |
| `upstream-dev` | genaue Kopie von `dev` des Originals, nur zum Vergleichen |
| `gh-pages` | das F-Droid-Verzeichnis, nur von der Action geschrieben |

## Wo unsere Änderungen liegen

Fast alles steckt in eigenen Dateien, damit Updates des Originals ohne Konflikte durchlaufen:

- `app/src/main/java/dev/otherworld/shoppinglist/fork/` – Theme, Bausteine, Vorschläge, Einstellungen
- `app/src/main/res/values*/fork_strings.xml`, `app/src/main/res/font/fork_nunito.ttf`
- `app/src/test/java/dev/otherworld/shoppinglist/fork/` – Tests
- `fork/` – diese Anleitung, F-Droid-Vorlagen, Schriftlizenz (OFL)
- `.github/workflows/fork-ci.yml`, `.github/workflows/upstream-sync.yml`

In Original-Dateien gibt es nur einzelne Zeilen, alle mit `// fork` markiert
(`git grep -n "// fork"` zeigt sie): `MainActivity.kt`, `AppRoot.kt`, `ItemsScreen.kt`,
`ItemsViewModel.kt`, `DisplaySheet.kt`, und `applicationIdSuffix` in `app/build.gradle.kts`.

Die Vorschläge und das Ausblenden der Erledigten hängen nicht vom Theme ab
(`fork/suggest/`, `ForkPrefs`, `CheckUndo`) und lassen sich später einzeln als Pull Request
für das Original aufbereiten.

## Nächtlicher Ablauf (`upstream-sync.yml`)

1. holt `dev` des Originals, legt eine Kopie in `upstream-dev` ab und führt es in unseren `dev` zusammen
2. bei einem Konflikt: Abbruch und ein Issue mit dem Label `upstream-konflikt`
3. hat sich seit dem letzten Release nichts geändert: Ende
4. sonst Tests und Release-Build **ohne** Schlüssel (Teil „build“, nur Leserechte); danach
   signiert der Teil „publish“ die fertige APK mit apksigner, ohne Code des Originals auszuführen
5. GitHub-Release (für Obtainium) und F-Droid-Verzeichnis unter
   <https://cattlemord.github.io/Shopping-List-Android/>

Version: Original-Version plus Laufnummer, z. B. `0.12.0-mein.7`; der versionCode ist
Original-Code × 100000 + Laufnummer und steigt damit immer.

## Schlüssel und Secrets einrichten

Auf dem eigenen Rechner (mit Java-`keytool` und der GitHub-CLI `gh`, angemeldet mit
`gh auth login`). Jeder Befehl einzeln; Passwörter tippst du nur, wenn danach gefragt wird.

APK-Schlüssel (signiert die App):

```
keytool -genkeypair -storetype PKCS12 -keystore ~/einkaufsliste-apk.p12 -alias mein -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Einkaufsliste Familie"
```
```
base64 -w0 ~/einkaufsliste-apk.p12 | gh secret set APK_KEYSTORE_BASE64 --repo cattlemord/shopping-list-android
```
```
gh secret set APK_KEYSTORE_PASSWORD --repo cattlemord/shopping-list-android
```

F-Droid-Schlüssel (signiert das Verzeichnis):

```
keytool -genkeypair -storetype PKCS12 -keystore ~/einkaufsliste-fdroid.p12 -alias repokey -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Einkaufsliste Familie F-Droid"
```
```
base64 -w0 ~/einkaufsliste-fdroid.p12 | gh secret set FDROID_KEYSTORE_BASE64 --repo cattlemord/shopping-list-android
```
```
gh secret set FDROID_KEYSTORE_PASSWORD --repo cattlemord/shopping-list-android
```

**Unter Windows (PowerShell)**, nach `winget install --id Microsoft.OpenJDK.17 -e`,
`winget install --id GitHub.cli -e`, neuem PowerShell-Fenster und `gh auth login`:

```
keytool -genkeypair -storetype PKCS12 -keystore "$HOME\einkaufsliste-apk.p12" -alias mein -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Einkaufsliste Familie"
```
```
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$HOME\einkaufsliste-apk.p12")) | gh secret set APK_KEYSTORE_BASE64 --repo cattlemord/Shopping-List-Android
```
```
gh secret set APK_KEYSTORE_PASSWORD --repo cattlemord/Shopping-List-Android
```
```
keytool -genkeypair -storetype PKCS12 -keystore "$HOME\einkaufsliste-fdroid.p12" -alias repokey -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Einkaufsliste Familie F-Droid"
```
```
[Convert]::ToBase64String([IO.File]::ReadAllBytes("$HOME\einkaufsliste-fdroid.p12")) | gh secret set FDROID_KEYSTORE_BASE64 --repo cattlemord/Shopping-List-Android
```
```
gh secret set FDROID_KEYSTORE_PASSWORD --repo cattlemord/Shopping-List-Android
```

Auf dem Mac heißt der zweite Befehl jeweils `base64 -i ~/einkaufsliste-apk.p12 | gh secret set …`
(ohne `-w0`).

Die beiden `.p12`-Dateien und ihre Passwörter sicher aufbewahren (Passwortmanager), aber
nie ins Repository legen. Geht der APK-Schlüssel verloren, müssen alle die App einmal
neu installieren; geht der F-Droid-Schlüssel verloren, das Verzeichnis neu hinzufügen.

Optional `SYNC_TOKEN`: ein Fine-grained Token nur für dieses Repository mit „Contents:
Read and write“ und „Workflows: Read and write“. Nur nötig, wenn das Original einmal
Dateien unter `.github/workflows` ändert; ohne ihn bricht der Abgleich dann mit einem
Hinweis ab.

## Installieren

- **F-Droid / Droid-ify:** <https://cattlemord.github.io/Shopping-List-Android/> öffnen,
  QR-Code scannen oder „Verzeichnis hinzufügen“ tippen.
  Von Hand: Adresse `https://raw.githubusercontent.com/cattlemord/Shopping-List-Android/gh-pages/repo`
  mit dem Fingerabdruck von der Seite. (Die Pages-Adresse selbst taugt nicht als
  Verzeichnis-Adresse: der F-Droid-Client bricht dort ab.)
- **Obtainium:** App hinzufügen mit `https://github.com/cattlemord/shopping-list-android`.

Die App heißt auf dem Handy „Einkaufsliste (Familie)“, hat die eigene ID
`dev.otherworld.shoppinglist.mein` und läuft daneben.

## Daten der Fork-Funktionen

Kaufverlauf (`fork.db`), Listenfarben und Piktogramm-Auswahl (`fork_prefs`) bleiben auf dem
Handy: Sie gehen nicht in die Android-Datensicherung und werden beim Abmelden oder beim
Wechsel auf ein anderes Konto gelöscht.
