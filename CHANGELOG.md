# Changelog

All notable changes to AutoScope. Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), versions follow [Semantic Versioning](https://semver.org/). The short store text for each build is in `fastlane/metadata/android/en-US/changelogs/`.

## [Unreleased]

## [1.6.1] - 2026-12-07

### Changed
- Google Play removed AutoScope on 2026-12-07 (Android Auto app quality: disallowed category), so GitHub releases and F-Droid are now the only install routes. In a real car the full UI no longer runs; a sideloaded install is offered as a media app only. The DHU still runs the full UI.
- The app now has two build flavors. `full` is the GitHub and F-Droid build and behaves as before. `play` has every Android Auto declaration removed and is not published.
- CI and the release workflow build and lint both flavors; the release attaches the `full` APK.

## [1.6.0] - 2026-11-30

### Changed
- Releases are gated: the release workflow runs the unit tests, lint and the coverage gate, and checks that the store changelog exists and fits 500 characters, before it builds or signs anything.
- Each GitHub release now carries a SHA-256 checksum file, and its notes show the signing certificate digest.
- GitHub Actions are pinned to commit SHAs, and Dependabot watches Gradle and Actions weekly.
- F-Droid metadata lists the builds up to 1.5.0, and CI fails when it falls behind the app version.

## [1.5.0] - 2026-11-30

### Added
- The phone UI is translated into 34 languages besides English: Slovak, Czech, German, Spanish, French, Italian, Polish, Portuguese, Dutch, Russian, Ukrainian, Turkish, Japanese, Korean, Chinese (simplified and traditional), Hindi, Indonesian, Vietnamese, Thai, Swedish, Danish, Norwegian, Finnish, Greek, Hungarian, Romanian, Bulgarian, Croatian, Slovenian, Lithuanian, Latvian, Estonian and Catalan. Only the Slovak text is by the maintainer; the rest is machine-drafted and not reviewed by native speakers. On Android 13 and later the language can be set per app.
- Google Play listing text in the same languages.
- Lint fails the build when a language lacks a string or has an extra one.

### Changed
- Numbers the phone computes itself, such as durations and speeds, follow the device locale.
- Saved reports, field labels and values, and the car screens stay English so reports compare across devices.

## [1.4.0] - 2026-11-30

### Added
- Compare any two saved reports on the Reports tab: added, removed and changed fields with the older report as baseline, and share the comparison as text.
- Short notes (up to 60 characters) on saved reports, such as the car and connection type. A long press on a report opens Edit note and Delete.

## [1.3.0] - 2026-11-30

### Added
- TalkBack labels for the tab bar, rows, verdict card, connection pill, Wi-Fi chip, car display drawing, connection timeline and report rows. Problem status is read as words, not only shown in colour.

### Changed
- Tabs and report buttons are at least 48 dp tall.
- The update time in the header wraps instead of clipping on 320 dp screens and at font scale 1.3.
- The tab underline no longer slides when system animations are off.

## [1.2.0] - 2026-11-25

### Added
- CI runs Android lint and enforces a line coverage floor on every push and pull request.
- A `v*` tag builds the signed release APK and creates the GitHub release with it attached.
- This changelog.

## [1.1.2] - 2026-11-18

### Added
- Phone Permissions tab has a "Grant car permissions" button. The in-car dialog is blocked while Android Auto thinks the car is driving.

### Changed
- Wi-Fi, location, GPS and Bluetooth are optional hardware features, so more devices can install the app.

## [1.1.1] - 2026-11-18

### Changed
- Release builds accept only the Android Auto host (`com.google.android.projection.gearhead`), checked by signing certificate digests. Debuggable builds still accept any host.

## [1.1.0] - 2026-11-18

### Added
- Media entry point, so a sideloaded install still launches on a real Android Auto host (phone side data only).
- "Media only" verdict on the phone Car tab when a car session has no car app.
- Demo data mode for screenshots (`--ez demo true`).
- Privacy policy and store graphics.

### Fixed
- Crash when the media service was created.

## [1.0.0] - 2026-11-18

First release: car templates (Overview, Screen, Hardware, More), touch tester and Visual dashboard, plus a phone app with the same live report, saved JSON and text reports, and a Changes view.
