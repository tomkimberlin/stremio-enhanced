# 0.1.0-rc.1 · Android TV source preview

[Overview](../README.md) · [Controls](guide.md) · [Source review](provenance.md)

**Scope**

The preview runs on a computer. It contains original playback logic and tests. It has no Android install target. The app-specific integration remains private while its distribution rights are reviewed. There is no public APK, signing key or automatic update channel.

## Run the preview

| Command | Requirements | Result |
| --- | --- | --- |
| `python3 review.py` | Python 3.9+ | Check the source inventory |
| `python3 review.py --test` | Python 3.9+ and JDK 17+ | Run 407 format-order checks, 40 playback checks and the README example |
| `python3 review.py --base "/path/to/base.apk"` | Python 3.9+ and an external file | Compare size and SHA-256 against the reference input |

Add `--json` for one machine-readable result. Success exits with 0, a failed check with 1, and invalid command syntax with 2. The release check was run on an Apple Silicon Mac with Python 3.9 and JDK 21. Other host platforms have not been tested.

## Private Android TV evaluation

The reference client targets Android TV **1.14.1 ARM64**. The package declares a minimum of Android API 24. Playback testing used an Android TV API 34 ARM64 emulator, a matching test signer, a local test navigation container, synthetic episodes and staged timing. The official client’s built-in player supplied the decoder and track state. No account was linked.

The 14 December 2026 run covered 5 control and 31 candidate processes. The original and personal apps installed side by side. The launcher opened the personal app with the remote. Its format order persisted after a normal, same-signer reinstall of the same version. All 15 settings captures matched the earlier working UI. The test also checked 33 decoded subtitle regions.

| Check | Observed with synthetic episodes |
| --- | --- |
| Fresh profile or reset | Original subtitle choice and next-episode behavior |
| Subtitle order only | First eligible match in the selected language, with autoplay unchanged |
| Autoplay fix only | Delayed match can continue to the next episode, with subtitle selection unchanged |
| Both enabled | English PGS was visible before and after seeking and on the second episode after an eight-second delay |
| Off, explicit selection or forced track | A later format cannot overrule the choice |

The normal launcher path reached the offline fetch screen. The test fixture then exercised the native settings panel and built-in player separately. Signed-in navigation, provider timing, a newer version upgrade, physical remotes, other Android releases, mobile devices, ARMv7, x86 and external players are outside this candidate’s verification.

## Installation and updates

Running or removing this preview does not change an installed app. Extract a new source preview into a separate folder and run its checks. Keep the prior folder if you need to go back.

A TV release would also need an authorized source or patch path and a stable Android signing identity. An update requires a matching application ID, a compatible version and the original signer. A differently signed build cannot replace a working app. Keep existing installations and their data. No installation or replacement is needed for the source checks.
