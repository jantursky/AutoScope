# Contributing

AutoScope is a diagnostic tool for Android Auto. The most useful contribution is a report from a car or head unit we have not seen.

## Test a car

1. Install AutoScope from Google Play (a real car runs the full car UI only for a Play install; a sideloaded APK appears there as a media app). On the Desktop Head Unit the debug build runs the full UI: `scripts/dev.sh`.
2. Connect the phone to the car, open AutoScope on the car screen and go through the four tabs and the rows behind More.
3. Grant the car permissions on the phone when asked, or leave them off to see the "permission missing" rows.

## Read and submit a report

- On the phone, Save in the menu writes a JSON and a text report. The Reports tab shares them and lets you add a short note such as the car and the connection type.
- The text report starts with the app and library versions, then one block per group; every row has its source API and a status (OK, unavailable, permission missing, not supported by the host).
- Open an issue with the "Car report" template and attach the report. Read it first and remove anything you do not want to share. Compare two reports on the Reports tab to see what changed between cars or connections.

## Translations

- The phone UI is in `app/src/main/res/values*/strings.xml`, English in `values/strings.xml`. Reports, field labels and the car screens stay English on purpose, so reports compare across devices.
- Add or fix a string in every language file you touch. Lint treats `MissingTranslation` and `ExtraTranslation` as errors, so `./gradlew lintFullDebug` fails when a language lacks a string or has an extra one. Keep `%1$s` style placeholders and their order rules; a plural-like number goes before the word it counts.
- A new language needs its `values-<tag>/strings.xml`, an entry in `app/src/main/res/xml/locales_config.xml` and the store listing under `fastlane/metadata/android/<tag>/`.
- Most existing translations are machine-drafted. Native-speaker fixes are welcome.

## Build and checks

```
./gradlew assembleFullDebug assemblePlayDebug testFullDebugUnitTest :core:test lintFullDebug lintPlayDebug
./gradlew :core:jacocoTestCoverageVerification :app:jacocoTestCoverageVerification
```

CI runs the same commands. Pull requests should keep both coverage gates green.

## Releases (maintainer)

Bump `versionCode` and `versionName`, add a `## [X.Y.Z]` section to `CHANGELOG.md` and `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` (at most 500 characters), update `CurrentVersion`, `CurrentVersionCode` and the build list in `fdroid/com.jantursky.autoscope.yml`, then push the tag `vX.Y.Z`.
