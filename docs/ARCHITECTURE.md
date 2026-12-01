# Architecture

TuneFlowX is a single-activity Jetpack Compose application split into Gradle modules.

| Module | Role |
| --- | --- |
| `app` | Activity, navigation, phone and TV screens, settings, radio, alarm, downloads, updates |
| `core:design` | Theme, colours, shared components, artwork loading, translations (`tr()` and `FrenchTranslations.kt`) |
| `core:network` | Navidrome (Subsonic API) client, radio station sources, GitHub release check |
| `core:player` | Media3 playback service and queue |
| `core:youtube-native` | Optional YouTube search and video playback |
| `feature:auth` | Sign-in |
| `feature:browse` | Albums, artists, playlists, search |
| `feature:playback` | Now Playing |
| `feature:video` | Video player |

Stack: Kotlin, Compose, Media3, Retrofit/OkHttp, Coil, DataStore, WorkManager. `minSdk` 25, `targetSdk` 35.

## Phone and TV

The same screens adapt to the device: compact layouts on phones, in portrait (navigation at the bottom) and in landscape (navigation on the left), and focus-driven layouts with a D-pad on TV. Compact layouts are chosen with `LocalCompactScreen`. Remote Back behaviour is described in [navigation.md](navigation.md); the visual rules in [design-system.md](design-system.md).

## Texts

Texts are written in English with `tr("...")`; French is in `FrenchTranslations.kt`. A unit test checks that placeholders match.

## Offline downloads

One file per track in the app's private storage (`downloads/audio`, `covers`, and an `index.json`). Files disappear when the app is uninstalled or its data cleared.

## Checks

```bash
./gradlew testDebugUnitTest ktlintCheck detekt
```

Pushes to `beta` run these checks, build a beta APK and run UI tests on simulated TV and phones. Documentation-only pushes do not trigger these workflows.

## Releases

See [PUBLIER.md](PUBLIER.md) (French). In short: the **Publish** workflow (manual, `beta` branch) tests, signs, tags the next `vX.Y.Z` and uses `docs/releases/X.Y.Z.md` as release notes when it exists, otherwise the commit list. The notes are shown in the in-app update prompt, so write them for users.

## Issues

Use the templates: bug reports state version, device and area; each release links the issues it closes (`Closes #n` in the commit or pull request).
