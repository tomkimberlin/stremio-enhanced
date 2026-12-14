# 0.3.0 · Stremio Enhanced for Android TV

[Overview](../README.md) · [Controls](guide.md) · [Verify the APK](../SECURITY.md)

The release APK is a modified build of Stremio Android TV 1.14.1 for ARM64. Its package ID is `local.tv.se.app` and its Android version code is `104545733`. The GitHub source archives contain the independent playback rules, tests and documentation. They cannot build the APK.

## First stable release

**0.3.0** keeps RC3’s playback behavior, single settings screen and spacing. Open **Settings → Enhancements** to rank audio and subtitle formats, avoid commentary or enable the next-episode autoplay fix. [See all ten controls](guide.md).

Stable installations check for stable updates only. The **Update** button and optional notices both follow this rule. The three 0.3.0 release candidates can update to this build.

## Installation and updates

On RC1, select **Settings → Enhancements → Essentials → Update**. On RC2, RC3 and 0.3.0, **Update** sits directly above **Reset enhancements**. Allow installs from Stremio Enhanced if prompted and confirm **Update** in Android’s installer.

For a fresh install or an upgrade from 0.1 or 0.2, open the verified ARM64 APK on Android TV 7.0 or later. Choose **Update** if Enhanced is already installed. The app ID and signer match the previous releases. Stop if Android reports a signature conflict. Keep your existing installation and data. Android still displays the upstream version 1.14.1.

A fresh installation can run alongside the official app. To restore playback defaults, choose **Settings → Enhancements → Reset enhancements → Restore Stremio defaults**.

## Check the independent source

| Command | Requirements | Result |
| --- | --- | --- |
| `python3 review.py` | Python 3.9+ | Check the source inventory, release links and screenshot references |
| `python3 review.py --test` | Python 3.9+ and JDK 17+ | Run 36 audio checks, 407 format-order checks, 40 playback checks and the README example |
| `python3 review.py --base "/path/to/base.apk"` | Python 3.9+ and an external file | Compare size and SHA-256 against the original, unmodified input |

Add `--json` for one machine-readable result. Success exits with 0, a failed check with 1, and invalid command syntax with 2. The release check was run on an Apple Silicon Mac with Python 3.9 and JDK 21. Other host platforms have not been tested.

## Android TV evaluation

The signed release passed signature, alignment and package checks. Its unsigned contents match the emulator-tested build. The test build used a different signing key.

Six Android TV emulator screenshots at 720p and 1080p passed checks for the gap below the tabs, consistent row spacing and a visible help line. Offline tests also covered remote navigation, playback preferences, relaunch and reset. The release check selected the newest complete stable ARM64 build and ignored a higher release candidate. With a simulated release feed, the updater recognized the current version, rejected a damaged download and opened Android’s installer for a valid newer test build.

An in-place upgrade from 0.3.0-rc.3 on NVIDIA Shield TV (Android 11) preserved the app’s UID and original installation time. The installed APK matched the release SHA-256 and the TV launcher resolved. Signed-in playback and an upgrade through the live GitHub feed remain untested.

### Earlier audio tests on 0.2.0-rc.1

On an offline Android TV API 34 ARM64 emulator, the built-in player selected “Director’s Comments” in one test clip and “Audio Description” in another. Turning the option on selected the English main mix in both clips, skipping French dialogue. Manually selected commentary stayed selected through a seek. The preference survived a relaunch, and resetting restored the original choices.

### Earlier subtitle and autoplay tests on 0.1.0-rc.1

The reference client targets Android TV **1.14.1 ARM64**. The package declares a minimum of Android API 24. Playback testing used an Android TV API 34 ARM64 emulator, a matching test signer, a local test navigation container, synthetic episodes and staged timing. The official client’s built-in player supplied the decoder and track state. No account was linked.

The 14 December 2026 run covered 5 control and 31 candidate processes. The original and modified apps installed side by side. The launcher opened the modified app with the remote. Its format order persisted after a normal, same-signer reinstall of the same version. All 15 settings captures matched the earlier working UI. The test also checked 33 decoded subtitle regions.

| Check | Observed with synthetic episodes |
| --- | --- |
| Fresh profile or reset | Original subtitle choice and next-episode behavior |
| Subtitle order only | First eligible match in the selected language, with autoplay unchanged |
| Autoplay fix only | Delayed match can continue to the next episode, with subtitle selection unchanged |
| Both enabled | English PGS was visible before and after seeking and on the second episode after an eight-second delay |
| Off, explicit selection or forced track | A later format cannot overrule the choice |

The normal launcher path reached the offline fetch screen. The test fixture then exercised the native settings panel and built-in player separately. Signed-in navigation, provider timing, a newer version upgrade, physical remotes, other Android releases, mobile devices, ARMv7, x86 and external players are outside this candidate’s verification.
