package tv.enhancements;

import java.util.Collections;
import java.util.IllformedLocaleException;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;

/**
 * One format decision per media item, confined to the player thread.
 * Retains the original PGS-only constructor for existing callers.
 * KEEP means leave the player's choice untouched, including no subtitle.
 */
public final class PgsPreference {
    public static final int KEEP = -1;
    public enum Intent { AUTOMATIC, MANUAL, OFF, UNKNOWN }
    public enum Readiness { LOADING, SETTLED }

    public static final class Track {
        final String mime, codecs, language;
        final boolean supported, forced, selected, defaultTrack;

        public Track(String mime, String codecs, String language, boolean supported,
                     boolean forced, boolean selected, boolean defaultTrack) {
            this.mime = mime;
            this.codecs = codecs;
            this.language = language;
            this.supported = supported;
            this.forced = forced;
            this.selected = selected;
            this.defaultTrack = defaultTrack;
        }
    }

    private final SubtitleFormat format;
    private boolean pending;

    public PgsPreference(boolean enabled) {
        this(enabled ? SubtitleFormat.PGS : SubtitleFormat.NONE);
    }

    public PgsPreference(SubtitleFormat format) {
        this.format = format;
        pending = format != null && format != SubtitleFormat.NONE;
    }

    /** Also call on a manual action while the tracks are still loading. */
    public void cancel() {
        pending = false;
    }

    static String normalize(String raw) {
        return raw == null ? "" : raw.trim().replace('_', '-');
    }

    private static Locale tag(String raw) {
        String normalized = normalize(raw);
        if (normalized.isEmpty()) return Locale.ROOT;
        try {
            return new Locale.Builder().setLanguageTag(normalized).build();
        } catch (IllformedLocaleException invalid) {
            return Locale.ROOT;
        }
    }

    private static String language(Locale value) {
        String code = value.getLanguage();
        if (code.isEmpty() || code.equals("und") || code.equals("mul") || code.equals("zxx"))
            return "";
        // Older Matroska files can carry ISO 639-2/B bibliographic codes.
        switch (code) {
            case "alb": return "sqi";
            case "arm": return "hye";
            case "baq": return "eus";
            case "bur": return "mya";
            case "chi": return "zho";
            case "cze": return "ces";
            case "dut": return "nld";
            case "fre": return "fra";
            case "geo": return "kat";
            case "ger": return "deu";
            case "gre": return "ell";
            case "ice": return "isl";
            case "mac": return "mkd";
            case "mao": return "mri";
            case "may": return "msa";
            case "per": return "fas";
            case "rum": return "ron";
            case "slo": return "slk";
            case "tib": return "bod";
            case "wel": return "cym";
            default: break;
        }
        try {
            return value.getISO3Language();
        } catch (MissingResourceException e) {
            return code;
        }
    }

    private static int score(Locale wanted, Locale actual) {
        if (!language(wanted).equals(language(actual))) return -1;
        String script = wanted.getScript();
        if (!script.isEmpty() && !actual.getScript().isEmpty()
                && !script.equals(actual.getScript())) return -1;
        int rank = !script.isEmpty() && script.equals(actual.getScript()) ? 2 : 0;
        if (!wanted.getCountry().isEmpty() && wanted.getCountry().equals(actual.getCountry()))
            rank++;
        return rank;
    }

    /** Compatibility for hosts that report only final nonempty text snapshots. */
    public int choose(Intent intent, String preferred, List<Track> tracks) {
        return choose(intent, preferred, tracks,
                tracks.isEmpty() ? Readiness.LOADING : Readiness.SETTLED);
    }

    /** Only a settled snapshot can spend the startup decision. User actions always win. */
    public int choose(Intent intent, String preferred, List<Track> tracks, Readiness readiness) {
        return chooseOrdered(intent, Collections.singletonList(preferred), tracks, readiness);
    }

    int chooseOrdered(Intent intent, List<String> languages, List<Track> tracks, Readiness readiness) {
        if (!pending) return KEEP;
        if (intent != Intent.AUTOMATIC) {
            cancel();
            return KEEP;
        }
        if (readiness != Readiness.SETTLED) return KEEP;
        pending = false;
        Track stock = null;
        for (Track t : tracks) {
            if (t.selected) {
                if (stock != null || t.forced || !t.supported) return KEEP;
                stock = t;
            }
        }
        boolean explicit = false;
        for (String raw : languages) {
            String preference = normalize(raw);
            if (preference.isEmpty() || "und".equalsIgnoreCase(preference)) continue;
            Locale wanted = tag(preference);
            if (language(wanted).isEmpty()) return KEEP;
            explicit = true;
            int rank = bestLanguageRank(wanted, tracks);
            // A higher-priority language with only text must beat a lower one with PGS.
            if (rank >= 0) return chooseFormat(wanted, rank, tracks);
        }
        if (explicit || stock == null) return KEEP;
        Locale wanted = tag(stock.language);
        if (language(wanted).isEmpty()) return KEEP;
        return chooseFormat(wanted, bestLanguageRank(wanted, tracks), tracks);
    }

    private static int bestLanguageRank(Locale wanted, List<Track> tracks) {
        int best = -1;
        for (Track t : tracks)
            if (t.supported && !t.forced) best = Math.max(best, score(wanted, tag(t.language)));
        return best;
    }

    private int chooseFormat(Locale wanted, int languageRank, List<Track> tracks) {
        int best = KEEP;
        int bestRank = -1;
        for (int i = 0; i < tracks.size(); i++) {
            Track t = tracks.get(i);
            if (!t.supported || t.forced || SubtitleFormat.identify(t.mime, t.codecs) != format)
                continue;
            if (score(wanted, tag(t.language)) != languageRank) continue;
            int rank = (t.selected ? 2 : 0) + (t.defaultTrack ? 1 : 0);
            if (rank > bestRank) {
                bestRank = rank;
                best = i;
            }
        }
        return best == KEEP || tracks.get(best).selected ? KEEP : best;
    }
}
