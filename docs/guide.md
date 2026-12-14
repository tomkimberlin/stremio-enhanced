# Using the TV controls

[Stremio Enhanced](../README.md) · [Release status](release-notes.md)

These controls were tested in a private Android TV build. The official app and this source preview do not add them to your device.

## Set a subtitle order

1. Use the built-in player. Choose your language in **Settings → Subtitles** and leave automatic selection enabled.
2. Open **Settings → Enhancements → Preferred subtitle format**. The initial value is **No preference**.
3. Press **OK** on your first choice. Open the setting again and choose **Add format** for each fallback. A chosen format drops out of the add list.
4. Select a numbered row, then choose **Move up**, **Move down** or **Remove format**. Each confirmed edit saves immediately. **Back** cancels a highlighted action.

The app first follows the player’s automatic language choice. It considers supported, unambiguous embedded tracks in that language. Unknown metadata, forced selections and remembered choices stay with the player. After a provisional choice, a better match can arrive within one 3.5-second window. Seeking, changing the preference, choosing a track manually or switching subtitles off ends that opportunity for the item.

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

To turn off just the fix, choose **Stremio default**. To clear only the order, choose **Clear list (No preference)** in the format menu. **Reset enhancements → Restore Stremio defaults** resets both controls and leaves the regular player settings alone.

## If something looks wrong

- **No Enhancements section** — Check which app is open. The stock client lacks the private controls. Running the source checks does not install them.
- **The wrong format stays selected** — Check the active player, subtitle language, forced flag and manual selection first. Return to automatic mode and start a new item. A higher-ranked track arriving after the startup window will not interrupt playback.
- **Next episode still shows the list** — Confirm normal autoplay is on and a matching stream exists. The fix leaves empty and unmatched results to the player.
- **The APK check stops** — The input must be the exact official Android TV ARM64 file. Another package, release, split install or CPU build will differ. Keep your installed app. Do not change the expected hash.
- **The tests cannot start** — Check `java -version` and `javac -version`. Both should be 17 or newer. The basic file check only requires Python.
