# ![Stremio Enhanced](docs/brand/wordmark.svg)

**Unofficial Stremio for Android TV** · ARM64 · Based on 1.14.1

Skip commentary, rank subtitle formats and give the next episode time to load. Turn on any combination in **Settings → Enhancements**.

**[Download the APK](https://github.com/tomkimberlin/stremio-enhanced/releases/download/v0.2.0-rc.1/Stremio-Enhanced-0.2.0-rc.1-arm64-v8a.apk)** · [Release notes and checksum](https://github.com/tomkimberlin/stremio-enhanced/releases/tag/v0.2.0-rc.1) · [Verify the download](SECURITY.md)

<picture>
  <source media="(max-width: 600px)" srcset="docs/screenshots/enhancements-mobile.png">
  <img src="docs/screenshots/enhancements.png" alt="The Enhancements tab with the autoplay fix on, PGS followed by ASS / SSA and SRT, and commentary avoidance on.">
</picture>

## Install or update

1. [Verify the APK](SECURITY.md) and open it on an ARM64 Android TV running Android 7.0 or later.
2. Choose **Install** for a separate app alongside Stremio. If you already have Enhanced, choose **Update** to keep your data.
3. Open **Stremio Enhanced → Settings → Enhancements**. All three options are off by default.

## Audio and autoplay

**Avoid commentary tracks** prefers regular audio in the same language over commentary or audio description. Manual and saved choices take priority.

**Use autoplay fix** keeps a pending transition open while a matching stream loads. Leave normal autoplay on.

<p align="center">
  <img width="400" src="docs/screenshots/avoid-commentary.png" alt="Avoid commentary tracks with On checked.">
  <img width="400" src="docs/screenshots/autoplay.png" alt="Next-episode autoplay with Use autoplay fix checked.">
</p>

## Subtitle order

Choose up to ten formats. Press **OK** on a ranked format to move or remove it. Here, moving **ASS / SSA** up would put it ahead of **PGS**.

<p align="center">
  <img width="342" src="docs/screenshots/subtitle-order.png" alt="Subtitle order with ASS / SSA highlighted between PGS and SRT.">
  <img width="456" src="docs/screenshots/edit-format.png" alt="Edit ASS / SSA with Move up highlighted. The other choices are Move down, Remove format and Back.">
</p>

Language comes first. With the order shown above, English ASS wins over English SRT when the only PGS track is French. [See the example](docs/guide.md#example-with-english-subtitles).

[Remote guide](docs/guide.md) · [Compatibility and testing](docs/release-notes.md) · [Sources and rights](docs/provenance.md)

## Run the playback checks

The source here covers the independent playback rules, example and tests. The Android integration and full app build are outside this repository. Use the APK above to install the app.

With Python 3.9+ and JDK 17+ on your path, run the following command from the repository root.

```sh
python3 review.py --test
```

The tests run offline with synthetic tracks and a virtual clock. We tested playback on an Android TV emulator. Signed-in playback and physical TVs remain unverified. See [release notes](docs/release-notes.md) for the optional check of the original input APK.

---

This project has no affiliation with or endorsement from Stremio. Get the official app from [Stremio](https://www.stremio.com/downloads). See [safe reporting](SECURITY.md) before opening an issue.
