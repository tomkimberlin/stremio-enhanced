# Verify the Android TV release

Download `Stremio-Enhanced-0.3.0-rc.2-arm64-v8a.apk` and its `.sha256` file from [the release](https://github.com/tomkimberlin/stremio-enhanced/releases/tag/v0.3.0-rc.2). In the download folder on macOS, run the following command.

```sh
shasum -a 256 -c Stremio-Enhanced-0.3.0-rc.2-arm64-v8a.apk.sha256
```

Compare the APK against these fingerprints. Stop if a value differs or Android reports a signature conflict. Keep any existing installation and its data.

| SHA-256 | Expected value |
| --- | --- |
| Release APK | `7fe348fa970263b6b7a07466cd7a79882a2d6d3e2088863c89f6151d102e3bf5` |
| Release signing certificate | `9e3ba1c11de1acced5f4a6f3d4115e657cca81c1bb798270f94ef441a6ca5ab1` |

With Android SDK Build Tools, you can also check the signature and certificate.

```sh
apksigner verify --verbose --print-certs Stremio-Enhanced-0.3.0-rc.2-arm64-v8a.apk
```

The checksum detects download errors. For updates, compare the signer with a previously trusted copy. This build has its own signing identity.

## Update from Android TV

The **Update** button checks GitHub for the ARM64 release and its checksum. Enhanced checks the download size, SHA-256, signing certificate, package ID, Android compatibility and higher build number before opening the Android installer. Confirm on the TV. If verification fails, keep the installed app and check the release notes. A release candidate can receive newer candidates and stable versions.

## Source checks and reports

`SHA256SUMS` lists the files in the source preview. Run `shasum -a 256 -c SHA256SUMS` from the repository root on macOS. The optional `review.py --base` check recognizes only the original input APK. It will reject the modified release.

For a reproducible report, include only the source version, operating system, Java and Python major versions, and a short description using invented track names. Never include credentials, signing files, full console logs, media, account codes, user profiles, app packages or private network details. Keep sensitive reports private.
