# ![Stremio Enhanced](docs/brand/wordmark.svg)

**Unofficial Stremio for Android TV** · 0.3.0-rc.1 · ARM64 · Based on 1.14.1

Pick your preferred audio and subtitle formats, skip commentary and keep autoplay working when the next episode loads late. Find the controls in **Settings → Enhancements**.

**[Download the APK](https://github.com/tomkimberlin/stremio-enhanced/releases/download/v0.3.0-rc.1/Stremio-Enhanced-0.3.0-rc.1-arm64-v8a.apk)** · [Release notes and checksum](https://github.com/tomkimberlin/stremio-enhanced/releases/tag/v0.3.0-rc.1) · [Verify the download](SECURITY.md)

<picture>
  <source media="(max-width: 600px)" srcset="docs/screenshots/v0.3.0-rc.1/essentials-mobile.png">
  <img src="docs/screenshots/v0.3.0-rc.1/essentials.png" alt="Essentials with the Update button selected, autoplay fix and commentary avoidance on, and PGS ranked ahead of ASS and SRT.">
</picture>

## Install or update

- **First install** · [Verify the APK](SECURITY.md) and open it on an ARM64 Android TV running Android 7.0 or later. Choose **Install** to run Enhanced alongside Stremio.
- **Coming from 0.1 or 0.2** · Open this APK and choose **Update** to keep your data.
- **Future updates** · Press **Settings → Enhancements → Essentials → Update**. Enhanced checks GitHub and verifies the download. Confirm in Android’s installer. The first time, Android may ask you to allow installs from Stremio Enhanced.

## Home theater

Choose **Settings group → Home theater** in Enhancements. The example below prefers TrueHD, with DD+ as a fallback. All five options start off.

<picture>
  <source media="(max-width: 600px)" srcset="docs/screenshots/v0.3.0-rc.1/home-theater-mobile.png">
  <img src="docs/screenshots/v0.3.0-rc.1/home-theater.png" alt="Home theater with TrueHD before DD+, regular and forced subtitle preferences enabled, diagnostics on and update notices off.">
</picture>

Prefer regular subtitles over SDH captions, show forced subtitles for translated dialogue, or check HDR, audio channels and dropped frames during playback. You can also get update notices when you open the app. The **Update** button works with notices off.

[Set up Home theater](docs/guide.md#home-theater) · [Update from the TV](docs/guide.md#update-from-the-tv)

## Audio and autoplay

**Avoid commentary tracks** prefers regular audio in the same language over commentary or audio description. Manual and saved choices take priority.

**Use autoplay fix** keeps a pending transition open while a matching stream loads. Leave normal autoplay on.

<p align="center">
  <img width="400" src="docs/screenshots/v0.3.0-rc.1/avoid-commentary.png" alt="Avoid commentary tracks with On checked.">
  <img width="400" src="docs/screenshots/v0.3.0-rc.1/autoplay.png" alt="Next-episode autoplay with Use autoplay fix checked.">
</p>

## Subtitle order

Choose up to ten formats. Press **OK** on a ranked format to move or remove it. Here, moving **ASS / SSA** up would put it ahead of **PGS**.

<p align="center">
  <img width="342" src="docs/screenshots/v0.3.0-rc.1/subtitle-order.png" alt="Subtitle order with ASS / SSA highlighted between PGS and SRT.">
  <img width="456" src="docs/screenshots/v0.3.0-rc.1/edit-format.png" alt="Edit ASS / SSA with Move up highlighted. The other choices are Move down, Remove format and Back.">
</p>

Language comes first. With the order shown above, English ASS wins over English SRT when the only PGS track is French. [See the example](docs/guide.md#example-with-english-subtitles).

[Remote guide](docs/guide.md) · [Compatibility and testing](docs/release-notes.md) · [Sources and rights](docs/provenance.md)

## Run the playback checks

The source here covers the independent playback rules, example and tests. The Android integration and full app build are outside this repository. Use the APK above to install the app.

With Python 3.9+ and JDK 17+ on your path, run the following command from the repository root.

```sh
python3 review.py --test
```

The tests run offline with synthetic tracks and a virtual clock. We tested playback on an Android TV emulator. Signed-in playback remains unverified. See [release notes](docs/release-notes.md) for the optional check of the original input APK.

---

This project has no affiliation with or endorsement from Stremio. Get the official app from [Stremio](https://www.stremio.com/downloads). See [safe reporting](SECURITY.md) before opening an issue.
