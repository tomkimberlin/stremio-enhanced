# Stremio Enhanced

**Unofficial Android TV build · ARM64 · Based on Stremio 1.14.1**

Skip commentary tracks, rank subtitle formats and give a late next-episode match time to arrive. All three options are off by default.

**[Download the APK](https://github.com/tomkimberlin/stremio-enhanced/releases/download/v0.2.0-rc.1/Stremio-Enhanced-0.2.0-rc.1-arm64-v8a.apk)** · [Release notes and checksum](https://github.com/tomkimberlin/stremio-enhanced/releases/tag/v0.2.0-rc.1) · [Verify the download](SECURITY.md)

## Install or update on Android TV

1. Use an ARM64 TV running Android 7.0 or later. Download the APK above and verify its checksum.
2. Open the APK with the TV’s package installer. **Stremio Enhanced** installs separately from the official app and uses its own data. If you already have Enhanced, choose **Update** and keep your existing data.
3. Launch **Stremio Enhanced** and open **Settings → Enhancements**. Turn on **Avoid commentary tracks** to prefer regular audio in the same language.

This release candidate was evaluated on an Android TV emulator with synthetic episodes. Signed-in playback and physical TVs remain unverified.

## How it works

![English is selected. French PGS is skipped, English ASS wins, and English SRT is the fallback.](docs/ranking.svg)

For example, rank **PGS → ASS / SSA → SRT**. If the only PGS track is French and the player has chosen English, the first supported English match wins. With no listed match, the player keeps its original choice. Manual selections and Off take priority.

| Settings → Enhancements | Default | When you opt in |
| --- | --- | --- |
| **Preferred subtitle format** | No preference | Rank up to ten formats. Use the remote to add, move or remove choices. |
| **Next-episode autoplay** | Stremio default | **Use autoplay fix** allows a pending match to arrive late. Turning off normal autoplay still works. |
| **Avoid commentary tracks** | Off | Prefer regular audio over identified commentary or audio description. You can still select any track manually. |

[Remote guide](docs/guide.md) · [Compatibility and testing](docs/release-notes.md) · [Sources and rights](docs/provenance.md)

## Run the playback checks

The source here covers the independent playback rules, example and tests. The Android integration and full app build are outside this repository. Use the APK above to install the app.

With Python 3.9+ and JDK 17+ on your path, run the following command from the repository root.

```sh
python3 review.py --test
```

The tests run offline with synthetic tracks and a virtual clock. See [release notes](docs/release-notes.md) for the optional check of the original input APK.

---

This project has no affiliation with or endorsement from Stremio. Get the official app from [Stremio](https://www.stremio.com/downloads). See [safe reporting](SECURITY.md) before opening an issue.
