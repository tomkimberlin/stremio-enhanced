package tv.enhancements;

import java.util.Locale;

/** Stable preference keys. A missing or unfamiliar codec is never a format match. */
public enum SubtitleFormat {
    NONE(),
    PGS("application/pgs", "s_hdmv/pgs", "hdmv_pgs_subtitle"),
    SRT("application/x-subrip", "s_text/utf8", "subrip"),
    ASS("text/x-ssa", "s_text/ass", "s_text/ssa", "ass", "ssa"),
    WEBVTT("text/vtt", "application/x-mp4-vtt", "s_text/webvtt", "webvtt"),
    TTML("application/ttml+xml", "ttml"),
    TX3G("application/x-quicktime-tx3g", "mov_text"),
    VOBSUB("application/vobsub", "s_vobsub", "dvd_subtitle"),
    DVB("application/dvbsubs", "s_dvbsub", "dvb_subtitle"),
    CEA608("application/cea-608", "application/x-mp4-cea-608"),
    CEA708("application/cea-708");

    private final String[] identifiers;

    SubtitleFormat(String... identifiers) {
        this.identifiers = identifiers;
    }

    /** The primary AndroidX sample MIME, for querying the host's decoder capabilities. */
    public String mime() {
        return this == NONE ? null : identifiers[0];
    }

    /** Media3 stores the original MIME in codecs for transcoded text or bitmap cues. */
    public static SubtitleFormat identify(String mime, String codecs) {
        if (mime == null) return null;
        String name = mime.trim().toLowerCase(Locale.ROOT);
        boolean cues = "application/x-media3-cues".equals(name);
        if (cues) {
            if (codecs == null) return null;
            name = codecs.trim().toLowerCase(Locale.ROOT);
            if (!name.startsWith("application/") && !name.startsWith("text/")) return null;
        }
        for (SubtitleFormat format : values()) {
            for (String alias : format.identifiers) {
                if (alias.equals(name)) return format;
            }
        }
        return null;
    }
}
