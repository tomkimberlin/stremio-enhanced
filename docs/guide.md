# <img src="brand/icon.svg" width="36" alt=""> Using the TV controls

[Stremio Enhanced](../README.md) · [Release status](release-notes.md)

Open **Stremio Enhanced** on Android TV. These controls are available in the [release APK](https://github.com/tomkimberlin/stremio-enhanced/releases/tag/v0.3.0-rc.1).

The settings group opens on **Essentials** after an app restart. That group has the original playback controls and the new **Update** button.

## Update from the TV

If your current version has no **Update** button, install the release APK once over the existing copy. Choose **Update** when prompted. Keep the installed app and its data.

After that, press **Settings → Enhancements → Essentials → Update** to check GitHub. A newer compatible release downloads automatically. Press **Cancel** during the download to stop it. After verification, confirm **Update** in Android’s installer. On the first run, Android may ask you to open **Settings** and allow installs from **Stremio Enhanced**. Return to Enhanced and try again if the installer closes.

<picture>
  <source media="(max-width: 600px)" srcset="screenshots/v0.3.0-rc.1/essentials-mobile.png">
  <img src="screenshots/v0.3.0-rc.1/essentials.png" alt="Select Update beside the installed Stremio Enhanced version in Essentials.">
</picture>

## Home theater

Choose **Settings → Enhancements → Settings group → Home theater**. These optional playback controls apply to the built-in player.

### Rank audio formats

Open **Audio format priority** and select your first choice. Reopen the menu, select **Add audio format** and pick a fallback. Press **OK** on a ranked format to move or remove it. Here, TrueHD is first and DD+ is second. The player considers supported mixes in your selected language. Receiver passthrough support may vary.

<p align="center">
  <img width="334" src="screenshots/v0.3.0-rc.1/audio-priority.png" alt="TrueHD highlighted in Audio format priority before a choice is saved.">
  <img width="486" src="screenshots/v0.3.0-rc.1/audio-order.png" alt="Saved audio order with TrueHD first and DD+ second.">
</p>

### Subtitles, diagnostics and notices

- **Avoid SDH subtitles** favors ordinary subtitles over captions marked SDH, CC or hearing impaired in the same language. If only captions are available, they stay available. Leave this off if you prefer captions.
- **Smart forced subtitles** can show just translated dialogue when your audio and subtitles match your primary subtitle language. With French audio and English subtitles, you still get full English subtitles. Leave automatic selection enabled. Track flags, manual choices and saved preferences affect selection.
- **Playback diagnostics** shows stream information and dropped frames while you watch. Turn it on before starting a video. The overlay refreshes once a second and omits unavailable fields.
- **Enhanced update notices** checks GitHub when enabled and on later foreground launches after 24 hours. GitHub receives a normal HTTPS request including your network address. The checker sends no playback history or account details. Only pressing **Update** starts a download. Release candidates accept newer candidates and stable versions. Stable builds accept stable releases only.

<picture>
  <source media="(max-width: 600px)" srcset="screenshots/v0.3.0-rc.1/home-theater-mobile.png">
  <img src="screenshots/v0.3.0-rc.1/home-theater.png" alt="The Home theater settings group with Smart forced subtitles selected.">
</picture>

## Avoid commentary tracks

Open **Settings → Enhancements → Avoid commentary tracks → On**. Start a video with the built-in ExoPlayer. When automatic selection lands on commentary or audio description, Enhanced looks for the first supported regular track in the same language.

<img width="500" src="screenshots/v0.3.0-rc.1/avoid-commentary.png" alt="Avoid commentary tracks set to On.">

For example, if the choices are English commentary, French dialogue and English dialogue, the player can switch from the commentary to English dialogue. If French is the only alternative, it keeps the English track.

You can still select commentary manually. Saved audio choices take priority. The setting relies on track labels and role flags, so it can miss unlabeled commentary. It leaves unknown languages alone. Leave it off if you rely on automatic audio description.

## Set a subtitle order

1. Use the built-in player. Choose your language in **Settings → Subtitles** and leave automatic selection enabled.
2. Open **Settings → Enhancements → Preferred subtitle format**. The initial value is **No preference**.
3. Press **OK** on your first choice. Open the setting again and choose **Add format** for each fallback. A chosen format drops out of the add list.
4. Select a numbered row, then choose **Move up**, **Move down** or **Remove format**. Each confirmed edit saves immediately. **Back** cancels a highlighted action.

<p align="center">
  <img width="400" src="screenshots/v0.3.0-rc.1/choose-format.png" alt="PGS highlighted as the first preferred format. No preference is still checked until you press OK.">
  <img width="400" src="screenshots/v0.3.0-rc.1/add-format.png" alt="Add format with ASS / SSA highlighted. PGS no longer appears because it is already ranked.">
</p>

The app first follows the player’s automatic language choice. It considers supported, unambiguous embedded tracks in that language. Unknown metadata, forced selections and remembered choices stay with the player. After a provisional choice, a better match can arrive within one 3.5-second window. Seeking, changing the preference, choosing a track manually or switching subtitles off ends that opportunity for the item.

### Example with English subtitles

With **PGS → ASS / SSA → SRT**, a French PGS track cannot displace an English track. If both English formats are available, ASS wins. If neither is available, the player keeps its original selection.

![English is selected. French PGS is skipped, English ASS wins, and English SRT is the fallback.](ranking.svg)

| Format in the menu | What it usually contains |
| --- | --- |
| SRT (SubRip text) | Plain timed text |
| PGS (Blu-ray subtitles) | Bitmap subtitles |
| ASS / SSA (styled text) | Styled text and positioning |
| WebVTT (web captions) | Timed web captions |
| VobSub (DVD subtitles) | DVD bitmap subtitles |
| TTML (timed text) | XML-based captions |
| TX3G (MP4 subtitles) | MP4 timed text |
| DVB (broadcast subtitles) | Digital broadcast bitmaps |
| CEA-608 (analog captions) | Closed captions |
| CEA-708 (digital captions) | Digital closed captions |

A format name does not guarantee that the player can decode every container variant. For example, a Matroska WebVTT variant the decoder ignored was skipped in testing. External players handle their own subtitle choices.

## Keep a late next episode

Open **Settings → Enhancements → Next-episode autoplay → Use autoplay fix**. This keeps an existing transition pending when the previous stream metadata is temporarily absent. It does not choose a different source, force an episode to play, or turn normal autoplay on.

<img width="500" src="screenshots/v0.3.0-rc.1/autoplay.png" alt="Use autoplay fix selected in the Next-episode autoplay menu.">

## Reset your preferences

To turn off just the fix, choose **Stremio default**. To clear only the order, choose **Clear list (No preference)** in the format menu. **Reset enhancements → Restore Stremio defaults** clears both groups, including the last update check. Regular player settings stay the same.

<img width="500" src="screenshots/v0.3.0-rc.1/reset.png" alt="Reset enhancements opens with Keep current settings selected. Choose Restore Stremio defaults to confirm.">

## If something looks wrong

- **No Enhancements section** — Check which app is open. The official client lacks these controls. Running the source checks does not install them.
- **The wrong format stays selected** — Check the active player, subtitle language, forced flag and manual selection first. Return to automatic mode and start a new item. A higher-ranked track arriving after the startup window will not interrupt playback.
- **Next episode still shows the list** — Confirm normal autoplay is on and a matching stream exists. The fix leaves empty and unmatched results to the player.
- **The optional source check with `--base` stops** — The input must be the exact official Android TV ARM64 file. Another package, release, split install or CPU build will differ. Keep your installed app. Do not change the expected hash.
- **The tests cannot start** — Check `java -version` and `javac -version`. Both should be 17 or newer. The basic file check only requires Python.
