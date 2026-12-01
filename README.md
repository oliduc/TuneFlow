![TuneFlowX banner](app/src/main/res/drawable-nodpi/tv_banner_brand.png)

# TuneFlowX

[![Beta APK](https://github.com/oliduc/TuneFlowX/actions/workflows/beta-apk.yml/badge.svg)](https://github.com/oliduc/TuneFlowX/actions/workflows/beta-apk.yml)
[![Latest release](https://img.shields.io/github/v/release/oliduc/TuneFlowX)](https://github.com/oliduc/TuneFlowX/releases/latest)
[![License: MIT](https://img.shields.io/github/license/oliduc/TuneFlowX)](LICENSE)

TuneFlowX is a native Android client for [Navidrome](https://www.navidrome.org/) that runs on **phones (portrait and landscape)** and **Android TV / Fire TV**. It plays your own music library, streams live radio stations, and can download music for offline listening.

It is a fork of [Venkatpandey/TuneFlow](https://github.com/Venkatpandey/TuneFlow) (MIT), which was TV only. This fork adds the phone interface, the Radio tab, downloads, a radio alarm, themes and a French translation. See the [changelog](CHANGELOG.md).

## Features

**Music**
- Albums, artists, playlists, favourites and search, built around artwork
- Direct streaming of the original file (no bitrate or transcoding parameter added)
- Queue restored after a restart, optional playback in the background on phones
- Shuffle all the songs of an artist from their page
- Download tracks and albums for offline listening
- Lyrics and an optional YouTube video for the current song
- A drawing replaces missing covers

**Radio**
- *My radios*, *Explore* (station catalogue) and *Organise*
- What is on the air, sleep timer, start-up buffer, volume memory
- Radio alarm on phones

**Interface**
- Phone layouts for portrait and landscape; TV layout with visible focus for the remote
- Several colour themes, animation settings, automatic full screen while listening
- French and English

## Screenshots

### Phone

<table>
  <tr>
    <td><img src="docs/screenshots/phone-home.png" width="200" alt="Home with recent albums and artists"></td>
    <td><img src="docs/screenshots/phone-playlists.png" width="200" alt="Library: playlists"></td>
    <td><img src="docs/screenshots/phone-album.png" width="200" alt="Album with download buttons"></td>
    <td><img src="docs/screenshots/phone-now-playing.png" width="200" alt="Player with the quick action buttons"></td>
  </tr>
  <tr>
    <td align="center"><sub>Home</sub></td>
    <td align="center"><sub>Playlists</sub></td>
    <td align="center"><sub>Album</sub></td>
    <td align="center"><sub>Player</sub></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/phone-search.png" width="200" alt="Search with suggestions"></td>
    <td><img src="docs/screenshots/phone-radio.png" width="200" alt="My radios"></td>
    <td><img src="docs/screenshots/phone-radio-organise.png" width="200" alt="Organise radios: reorder, remove, add by address, import"></td>
    <td><img src="docs/screenshots/phone-radio-player.png" width="200" alt="Radio player with sleep timer, buffer and volume"></td>
  </tr>
  <tr>
    <td align="center"><sub>Search</sub></td>
    <td align="center"><sub>My radios</sub></td>
    <td align="center"><sub>Organise radios</sub></td>
    <td align="center"><sub>Radio player</sub></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/phone-fullscreen.png" width="200" alt="Full screen player"></td>
    <td><img src="docs/screenshots/phone-settings.png" width="200" alt="Themes, animations and full screen delay"></td>
  </tr>
  <tr>
    <td align="center"><sub>Full screen</sub></td>
    <td align="center"><sub>Settings</sub></td>
  </tr>
</table>

Captured on TuneFlowX 1.9.7 beta.

Landscape (the navigation moves to the left side):

<table>
  <tr>
    <td><img src="docs/screenshots/phone-landscape-home.png" alt="Phone in landscape: home with resume, shuffle and recently played albums"></td>
    <td><img src="docs/screenshots/phone-landscape-album.png" alt="Phone in landscape: album page with download and favourite buttons"></td>
    <td><img src="docs/screenshots/phone-landscape-player.png" alt="Phone in landscape: full screen player"></td>
    <td><img src="docs/screenshots/phone-landscape-radio.png" alt="Phone in landscape: my radios"></td>
  </tr>
  <tr>
    <td align="center"><sub>Home</sub></td>
    <td align="center"><sub>Album</sub></td>
    <td align="center"><sub>Full screen player</sub></td>
    <td align="center"><sub>My radios</sub></td>
  </tr>
</table>

### Android TV / Fire TV

Screenshots of the original project's look (charcoal and champagne theme); recent TV screenshots are still to come.

<table>
  <tr>
    <td><img src="docs/screenshots/albums.png" alt="TV album grid with an ivory focus border"></td>
    <td><img src="docs/screenshots/album-detail.png" alt="TV album detail with artwork and track list"></td>
  </tr>
  <tr>
    <td align="center"><sub>Albums</sub></td>
    <td align="center"><sub>Album detail</sub></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/now-playing.png" alt="TV Now Playing screen"></td>
    <td><img src="docs/screenshots/login.png" alt="TV sign-in screen"></td>
  </tr>
  <tr>
    <td align="center"><sub>Now Playing</sub></td>
    <td align="center"><sub>Sign in</sub></td>
  </tr>
</table>

## Install

Requirements: Android 7.1 or newer (API 25) and a Navidrome server you can reach.

- Stable: [tuneflow-tv.apk](https://github.com/oliduc/TuneFlowX/releases/latest/download/tuneflow-tv.apk) (package `com.tuneflow.tv`)
- All versions: [Releases](https://github.com/oliduc/TuneFlowX/releases)
- Betas are published as pre-releases (package `com.tuneflow.tv.beta`, installs beside the stable app)

Open the APK from a browser, a file manager or Downloader (Fire TV), allow installs from unknown sources if asked, then install.

The app checks the releases of this repository at launch and every 24 hours. **Update Now** downloads the signed APK and opens the system installer. The version is shown under the clock; the profile badge opens **About** (account, channel, changelog, **Check for Updates**, **Log Out**).

## Sign in

1. Enter your Navidrome address, for example `https://music.example.com` or `http://192.168.1.10:4533`.
2. Enter your user name and password.
3. Press **Login**.

## YouTube Video Setup

The private video experiment supports YouTube through the SmartTube-native search and player integration. It starts every selected video from the beginning and pauses audio immediately. The remote play/pause key controls video while a video session is active and returns to audio control after video stops.

Native search works without a Google API key.

Video search starts only after the user selects it and accepts the one-time disclosure. TuneFlow ranks matches using title, artist, duration, category, publisher, and view count. The native player defaults to the highest supported quality, preserves the video's aspect ratio, and exposes quality and caption controls.

## Streaming Quality

TuneFlow requests playback from Navidrome using direct `stream.view` URLs and does not add `maxBitRate` or transcoding `format` parameters.

That means TuneFlow is designed to request the original stream as served by Navidrome. If you play FLAC and your Navidrome server is configured to serve the original file, TuneFlow will request that raw stream.

## Troubleshooting

- Login fails:
  Check the server URL, credentials, and whether the TV can reach your Navidrome server.
- Plain IP login fails:
  Make sure the server is reachable on your local network and the IP/port are correct.
- Empty library or missing items:
  Verify your Navidrome account has access to the content.
- Playback problems:
  Check server reachability and test the same track from another Navidrome client.

## Privacy

- Passwords are not stored directly.
- Session token data stays on-device.
- Search history is stored locally on the TV for convenience.
- YouTube search sends only current-song metadata. Navidrome credentials, server URL, queue contents, and listening history are not sent to YouTube.

## Developer Docs

Developer setup, local release signing, and CI/release workflow live in [scripts/README.md](scripts/README.md) and [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

Remote navigation and Back behavior are documented in [docs/navigation.md](docs/navigation.md).
