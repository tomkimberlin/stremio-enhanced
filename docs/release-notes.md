# 0.3.0-rc.1 · Stremio Enhanced for Android TV

[Overview](../README.md) · [Controls](guide.md) · [Verify the APK](../SECURITY.md)

The release APK is a modified build of Stremio Android TV 1.14.1 for ARM64. Its package ID is `local.tv.se.app` and its Android version code is `104545730`. The GitHub source archives contain the independent playback rules, tests and documentation. They cannot build the APK.

## New in 0.3.0-rc.1

**Update from the TV.** Open **Settings → Enhancements → Essentials → Update** to check GitHub, download a newer release and verify it. Confirm on Android TV. The first time, Android may ask you to allow installs from Stremio Enhanced. You can cancel during the download.

**Home theater.** Use **Settings group → Home theater** for audio format priority, regular subtitles over SDH, smart forced subtitles, playback diagnostics and optional update notices. All five start off. [Read the remote guide](guide.md#home-theater).

## Installation and updates

Install the verified ARM64 APK on Android TV 7.0 or later. For Enhanced 0.1 or 0.2, open this APK and choose **Update** once to get the new button. The app ID and signer match the previous releases. Stop if Android reports a signature conflict. Keep your existing installation and data. Android still displays the upstream version 1.14.1.

A fresh installation can run alongside the official app. To restore playback defaults, choose **Settings → Enhancements → Essentials → Reset enhancements → Restore Stremio defaults**.

## Check the independent source

| Command | Requirements | Result |
| --- | --- | --- |
| `python3 review.py` | Python 3.9+ | Check the source inventory, release links and screenshot references |
| `python3 review.py --test` | Python 3.9+ and JDK 17+ | Run 36 audio checks, 407 format-order checks, 40 playback checks and the README example |
| `python3 review.py --base "/path/to/base.apk"` | Python 3.9+ and an external file | Compare size and SHA-256 against the original, unmodified input |

Add `--json` for one machine-readable result. Success exits with 0, a failed check with 1, and invalid command syntax with 2. The release check was run on an Apple Silicon Mac with Python 3.9 and JDK 21. Other host platforms have not been tested.

## Android TV evaluation

The signed release passed signature, alignment and package checks. Its unsigned contents match the emulator-tested build. The test build used a different signing key.

An offline ARM64 Android TV emulator tested audio ranking, SDH and forced subtitle selection, diagnostics and update notices with synthetic data. The updater rejected a damaged file and installed a higher test build through Android’s confirmation screen. The commentary setting survived relaunch. The test used a simulated release feed.

An in-place upgrade from the signed 0.2.0-rc.1 release on NVIDIA Shield TV (Android 11) preserved the installation identity. The installed APK matched the release SHA-256 and the TV launcher resolved. Signed-in playback and a live in-app upgrade to a future version remain untested.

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
