import java.util.Arrays;
import tv.enhancements.PgsPreference;
import tv.enhancements.PgsPreference.Track;
import static tv.enhancements.SubtitleFormat.*;

/** The example in the README. The player already chose English SRT automatically. */
public final class PreferenceExample {
    public static void main(String[] args) {
        FormatOrder order = FormatOrder.read("PGS,ASS,SRT");
        Track englishText = new Track(SRT.mime(), null, "eng", true, false, true, true);
        Track frenchBitmap = new Track(PGS.mime(), null, "fr", true, false, false, false);
        Track englishStyled = new Track(ASS.mime(), null, "en", true, false, false, false);
        int selected = order.choose(SRT, "en", Arrays.asList(englishText, frenchBitmap, englishStyled));
        if (selected != 2) throw new AssertionError("language and format preference");
        if (order.choose(SRT, "en", Arrays.asList(englishText, frenchBitmap)) != PgsPreference.KEEP)
            throw new AssertionError("stock fallback");
        System.out.println("English ASS wins. Without it, English SRT stays selected.");
    }
}
