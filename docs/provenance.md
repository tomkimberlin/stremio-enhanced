# Sources and release boundaries

[Stremio Enhanced](../README.md) · Reviewed 14 December 2026 UTC

## What the Git repository contains

- The audio label and language checks, plus the independently written format order, language matching and subtitle format identification used in the emulator test.
- An independent autoplay reference model, its virtual clock and synthetic checks. The model illustrates the decision. The TV app supplies its own transition lifecycle.
- A local file verifier, documentation, an original decision diagram and original SVG branding.
- Screenshots of the Enhanced controls from a signed-out Android TV emulator at 1920 × 1080. These earlier captures show the 0.2.0-rc.1 playback controls before the settings group selector and Update button were added. The emulator used a disposable signing key. The captures show the settings panel and individual menus.

No Android application, upstream code, generated host declarations, app-specific patch, upstream asset files, playback media, accounts or signing material are included in the source tree. The review script works without external Python packages. The optional tests use a JDK you provide.

## Reference input

| Field | Verified value |
| --- | --- |
| Official channel | [Stable Android TV entry](https://api.strem.io/config), `android_tv` |
| Reference file | Android TV 1.14.1, version code `104545729`, `arm64-v8a` |
| File size | 78,091,022 bytes |
| File SHA-256 | `5c88fd9931e5f2430599c0f915931a18517f509778a3aa0016cc20ea5ee19e28` |
| Observed public signing certificate SHA-256 | `7e6a979c968f771e3fbcf2c2e8718ce61e708d87caf91fc13e2d4c19a8022c6b` |

The stable feed, official download host, local file hash, Android v2 signature, package, version, ABI and TV launcher were checked together. The static [downloads page](https://www.stremio.com/downloads) returned older labels during review. A file name or an older page label alone is insufficient. The optional `--base` check only compares local size and bytes against this exact reference.

## What the APK contains

The release asset is a repackaged copy of the reference app with a different application ID, launcher artwork, settings, playback changes and signing identity. It retains the bundled native libraries and license notices. The public Java examples cover only part of that build.

## Source availability and licensing

[Stremio’s terms](https://www.stremio.com/tos) §7.11 describe GPL rights for source code and the need to preserve copyright and license notices. §§5.4.1 and 7.10 also address protected information, interfaces, components and branding. The terms do not identify a GPL version or the release-specific source tree and licenses for all materials in this TV application.

[Stremio describes the Android TV app as native Kotlin](https://www.stremio.com/technology). The [core](https://github.com/Stremio/stremio-core/blob/development/LICENSE.md) has an MIT license. The [Kotlin bindings](https://github.com/Stremio/stremio-core-kotlin/blob/2a8083f1026603e7c49f104473340d110902a72c/stremio-core-kotlin/build.gradle.kts) build a library. [Web](https://github.com/Stremio/stremio-web/blob/development/LICENSE.md) has a separate GPL license. [Media3](https://github.com/Stremio/media) is a media library. None establishes the terms for the complete TV package.

A review of the [official public repositories](https://github.com/orgs/Stremio/repositories) did not locate corresponding application source for Android TV 1.14.1. The seven explicitly named license files in the reference package were AndroidX Apache 2.0 notices. That limited inventory cannot establish every bundled component’s license.

Redistribution permission for the complete modified APK has not been independently verified. This project grants no new license for the independent source files. Existing third-party terms and notices remain in effect.
