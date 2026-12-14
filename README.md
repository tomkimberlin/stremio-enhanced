# Stremio Enhanced

**Android TV only** · Unofficial · Source preview

Rank the subtitle formats you prefer in your language. Let the player wait for a late next-episode match. Both options start at Stremio’s defaults.

**What you can run here**

This preview contains the playback rules, synthetic tests and a local compatibility check. There is no installable app or TV patch in this repository. The [release notes](docs/release-notes.md) explain what was tested and what still needs clearance.

## How it works

![English is selected. French PGS is skipped, English ASS wins, and English SRT is the fallback.](docs/ranking.svg)

For example, rank **PGS → ASS / SSA → SRT**. If the only PGS track is French and the player has chosen English, the first supported English match wins. With no listed match, the player keeps its original choice. Manual selections and Off take priority.

| Settings → Enhancements | Default | When you opt in |
| --- | --- | --- |
| **Preferred subtitle format** | No preference | Rank up to ten formats. Use the remote to add, move or remove choices. |
| **Next-episode autoplay** | Stremio default | **Use autoplay fix** allows a pending match to arrive late. Turning off normal autoplay still works. |

[Remote guide](docs/guide.md) · [Compatibility and testing](docs/release-notes.md) · [Sources and rights](docs/provenance.md)

## Try it locally

[Verify the archive](SECURITY.md) before running it. From the extracted folder, use Python 3.9+ and a JDK 17+ on your path.

```sh
python3 review.py --test
```

The example and tests run offline. They use synthetic track information and a virtual clock. No account, TV, Android SDK or video file is needed.

To verify just the source files, run `python3 review.py`. To compare a local Android TV APK against the reviewed **1.14.1 ARM64** file, keep it outside the project and run the following command. This step needs only Python.

```sh
python3 review.py --base "/path/to/official-android-tv.apk"
```

The checker reads the file locally. It never downloads, unpacks, changes or installs an app. A match identifies the file and says nothing about redistribution rights.

---

This independent project has no affiliation with or endorsement from Stremio. Get the official app from [Stremio](https://www.stremio.com/downloads). Never attach an APK, signing key, account code or stream URL to a report. See [safe reporting](SECURITY.md).
