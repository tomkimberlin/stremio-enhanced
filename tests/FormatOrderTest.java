import java.util.Arrays;
import java.util.List;
import tv.enhancements.PgsPreference;
import tv.enhancements.PgsPreference.Track;
import tv.enhancements.SubtitleFormat;
import static tv.enhancements.SubtitleFormat.*;

/** Run the same ordered decision code used in the native build without an emulator. */
public final class FormatOrderTest {
    static int checks;
    static void check(boolean ok) {
        if (!ok) throw new AssertionError("ordered format check " + (checks + 1));
        checks++;
    }
    static Track track(SubtitleFormat format, String language, boolean supported, boolean forced, boolean selected) {
        return new Track(format.mime(), null, language, supported, forced, selected, false);
    }
    public static void main(String[] args) {
        for (Object invalid : new Object[]{null, false, 1, "", "NONE", "foo", "PGS,", "PGS, SRT", ",ASS",
                "SRT,PGS,SRT", "PGS,UNKNOWN", "PGS,NONE", new String(new char[129])})
            check(FormatOrder.read(invalid).empty());
        FormatOrder old = FormatOrder.read("PGS");
        check(old.values.equals(Arrays.asList(PGS)) && old.append(PGS) == old);
        FormatOrder order = old.append(ASS).append(SRT);
        check(old.encode().equals("PGS") && FormatOrder.read(order.encode()).values.equals(order.values));
        check(order.encode().equals("PGS,ASS,SRT"));
        check(order.edit(ASS, "up").encode().equals("ASS,PGS,SRT"));
        check(order.edit(ASS, "down").encode().equals("PGS,SRT,ASS"));
        check(order.edit(ASS, "remove").encode().equals("PGS,SRT"));
        check(order.edit(PGS, "up") == order && order.edit(SRT, "down") == order);
        check(order.edit(DVB, "remove") == order && order.edit(PGS, "unknown") == order);
        check(old.edit(PGS, "remove").empty());
        FormatOrder all = FormatOrder.EMPTY;
        for (SubtitleFormat format : values()) all = all.append(format).append(format);
        check(all.values.size() == 10 && FormatOrder.read(all.encode()).values.equals(all.values));
        try { all.values.clear(); throw new AssertionError("mutable order"); }
        catch (UnsupportedOperationException expected) { checks++; }
        Track srt = track(SRT, "en", true, false, true);
        Track french = track(PGS, "fra", true, false, false);
        Track ass = track(ASS, "eng", true, false, false);
        Track pgs = track(PGS, "eng", true, false, false);
        List<Track> tracks = Arrays.asList(srt, french, ass, pgs);
        check(order.choose(SRT, "en", tracks) == 3);
        check(order.edit(ASS, "up").choose(SRT, "en", tracks) == 2);
        check(FormatOrder.read("SRT,PGS").choose(SRT, "en", tracks) == PgsPreference.KEEP);
        check(FormatOrder.EMPTY.choose(SRT, "en", tracks) == PgsPreference.KEEP);
        check(FormatOrder.read("WEBVTT,TTML").choose(SRT, "en", tracks) == PgsPreference.KEEP);
        check(order.choose(SRT, "en", Arrays.asList(srt, french, ass)) == 2);
        check(order.choose(SRT, "en", Arrays.asList(srt, french)) == PgsPreference.KEEP);
        // Two deliveries can improve a provisional selection twice, never demote it.
        Track provisional = track(ASS, "eng", true, false, true);
        Track previous = track(SRT, "en", true, false, false);
        check(order.choose(ASS, "en", Arrays.asList(previous, french, provisional)) == PgsPreference.KEEP);
        check(order.choose(ASS, "en", Arrays.asList(previous, french, provisional, pgs)) == 3);
        check(order.choose(SRT, "en", Arrays.asList(track(SRT, "en", true, true, true), ass, pgs))
                == PgsPreference.KEEP);
        check(order.choose(SRT, "en", Arrays.asList(srt, provisional, pgs)) == PgsPreference.KEEP);
        check(order.choose(VOBSUB, "eng", Arrays.asList(track(VOBSUB, "eng", true, false, true),
                french, previous)) == 2);
        check(order.choose(SRT, "zh-Hant", Arrays.asList(track(SRT, "zh-Hant", true, false, true),
                track(PGS, "zh-Hans", true, false, false), track(ASS, "zh-Hant", true, false, false))) == 2);
        for (Track invalid : new Track[]{track(PGS,"en",false,false,false), track(PGS,"en",true,true,false),
                track(PGS,null,true,false,false), track(PGS,"und",true,false,false),
                new Track("application/x-media3-cues", null, "en", true, false, false, false)}) {
            check(order.choose(SRT, "en", Arrays.asList(srt, invalid, ass)) == 2);
            check(order.choose(SRT, "en", Arrays.asList(srt, invalid)) == PgsPreference.KEEP);
        }
        // Cover every ordered pair, including bitmap, text and broadcast caption types.
        for (SubtitleFormat first : all.values) for (SubtitleFormat second : all.values) {
            if (first == second) continue;
            FormatOrder pair = FormatOrder.EMPTY.append(first).append(second);
            SubtitleFormat original = SRT;
            for (SubtitleFormat possible : all.values)
                if (possible != first && possible != second) { original = possible; break; }
            Track base = track(original, "en", true, false, true);
            Track low = track(second, "en", true, false, false);
            Track high = track(first, "eng", true, false, false);
            check(pair.choose(original, "en", Arrays.asList(base, low, high)) == 2);
            check(pair.choose(original, "en", Arrays.asList(base, low, track(first, "fr", true, false, false))) == 1);
            check(pair.choose(original, "en", Arrays.asList(base, low, track(first, "en", false, false, false))) == 1);
            check(pair.choose(first, "en", Arrays.asList(track(first, "en", true, false, true), low))
                    == PgsPreference.KEEP);
        }
        System.out.println(checks + " order, legacy and eligibility checks passed");
    }
}
