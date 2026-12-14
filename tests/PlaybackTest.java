import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import tv.enhancements.Autoplay;
import tv.enhancements.PgsPreference;
import tv.enhancements.PgsPreference.Track;
import static tv.enhancements.PgsPreference.Intent.*;
import static tv.enhancements.PgsPreference.KEEP;

public final class PlaybackTest {
    static int checks;

    static void check(boolean passed, String scenario) {
        checks++;
        if (!passed) throw new AssertionError(scenario);
    }

    static Track pgs(String language) {
        return new Track("application/pgs", null, language, true, false, false, false);
    }

    static int choose(String language, Track... tracks) {
        return new PgsPreference(true).choose(AUTOMATIC, language, Arrays.asList(tracks));
    }

    static void subtitles() {
        Track eng = pgs("eng");
        Track srt = new Track("subrip", null, "en", true, false, true, true);
        Track forced = new Track("application/pgs", null, "en", true, true, false, true);
        Track bad = new Track("application/pgs", null, "en", false, false, false, true);
        Track mkv = new Track("S_HDMV/PGS", null, "en", true, false, false, true);
        Track cue = new Track("application/x-media3-cues", "application/pgs", "en",
                true, false, false, false);
        Track other = new Track("application/x-media3-cues", "application/x-subrip",
                "en", true, false, false, false);
        Track selected = new Track("application/pgs", null, "en", true, false, true, false);
        Track forcedStock = new Track("subrip", null, "en", true, true, true, false);
        check(choose("en", srt, pgs("fr"), eng) == 2, "language");
        check(choose("fr-CA", srt, eng, pgs("fra")) == 2, "ISO codes");
        check(choose("fr", srt, pgs("fre")) == 1, "bibliographic codes");
        check(choose("en-US", srt, eng, pgs("en_US")) == 2, "region");
        check(choose("zh-Hant", pgs("zh-Hans")) == KEEP, "script mismatch");
        check(choose(null, srt, pgs("fr")) == KEEP, "respect stock language");
        check(choose(null, pgs("de")) == KEEP, "no known target language");
        check(choose("und", pgs(null)) == KEEP, "unknown when unconstrained");
        check(choose("en", srt, pgs(null)) == KEEP, "unknown when constrained");
        check(choose("en", srt, forced, bad, other) == KEEP, "no suitable PGS");
        check(choose("en", srt, cue) == 1, "parsed cue");
        check(choose("en", srt, eng, mkv) == 2, "default flag");
        check(choose("en", mkv, selected) == KEEP, "already PGS");
        check(choose("en", eng, pgs("en")) == 0, "stable tie");
        check(choose("en", forcedStock, eng) == KEEP, "forced selection");
        check(choose("en", srt, selected) == KEEP, "ambiguous selection");
        check(choose("en") == KEEP, "empty");
        check(choose("en", srt) == KEEP, "no PGS");
        check(choose("en", new Track(null, "PGS", "eng", true, false, false, false))
                == KEEP, "do not infer PGS from a stray codec");
        List<Track> tracks = Arrays.asList(srt, eng);
        for (PgsPreference.Intent intent : Arrays.asList(MANUAL, OFF, UNKNOWN)) {
            PgsPreference item = new PgsPreference(true);
            check(item.choose(intent, "en", tracks) == KEEP, "protected " + intent);
            check(item.choose(AUTOMATIC, "en", tracks) == KEEP, "late callback " + intent);
        }
        PgsPreference item = new PgsPreference(true);
        item.cancel();
        check(item.choose(AUTOMATIC, "en", tracks) == KEEP, "manual during load");
        check(new PgsPreference(false).choose(AUTOMATIC, "en", tracks) == KEEP, "disabled");
    }

    // The fixture supplies match results. The production coordinator enforces the deadline.
    static String next(boolean enabled, boolean initiallyAbsent, int elapsedMs, String result) {
        Fixture clock = new Fixture();
        Autoplay next = new Autoplay(enabled, clock, clock.results::add);
        next.start(10_000);
        next.update(initiallyAbsent ? Autoplay.Stream.ABSENT : Autoplay.Stream.LOADING);
        clock.advance(elapsedMs);
        next.update("match".equals(result) ? Autoplay.Stream.MATCH
                : "empty".equals(result) ? Autoplay.Stream.EMPTY : Autoplay.Stream.MISMATCH);
        if (clock.results.size() != 1) throw new AssertionError("expected one outcome");
        if (clock.results.get(0) == Autoplay.Decision.PLAY_MATCH) return "play";
        return "empty".equals(result) ? "no streams" : "list";
    }

    static void autoplay() {
        check(next(false, true, 8000, "match").equals("list"), "stock delayed");
        check(next(true, true, 8000, "match").equals("play"), "pending until match");
        check(next(true, false, 0, "match").equals("play"), "ready");
        check(next(true, true, 2000, "different").equals("list"), "different group");
        check(next(true, true, 14000, "match").equals("list"), "late");
        check(next(true, true, 1000, "empty").equals("no streams"), "empty");
        check(!Autoplay.keepPending(true, false, true, false), "no revival after cancel");
        check(!Autoplay.keepPending(true, true, false, false), "resolved stock decision");
        check(Autoplay.keepPending(false, true, false, true), "stock wait");
    }

    public static void main(String[] args) {
        autoplay();
        subtitles();
        List<Track> tracks = new ArrayList<>();
        for (String entry : args) tracks.add(Fixture.track(entry));
        check(tracks.size() == 3, "fixture track count");
        check(new PgsPreference(true).choose(AUTOMATIC, "en-US", tracks) == 2, "English PGS");
        check(new PgsPreference(true).choose(AUTOMATIC, "fr", tracks) == 1, "French PGS");
        check(new PgsPreference(true).choose(AUTOMATIC, "es", tracks) == KEEP, "fallback");
        System.out.println(checks + " playback checks passed");
        System.out.println("8s delayed match: control = stream list, autoplay = play episode 2");
        System.out.println("Fixture: English = PGS #3, French = PGS #2, Spanish = stock");
    }
}
