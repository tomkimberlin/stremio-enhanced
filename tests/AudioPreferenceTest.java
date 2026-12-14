/** Role flags, common container titles and the same-language fallback boundary. */
public final class AudioPreferenceTest {
    private static int checks;

    private static void check(boolean result) {
        if (!result) throw new AssertionError("audio preference check " + (checks + 1));
        checks++;
    }

    public static void main(String[] args) {
        for (String name : new String[]{"Director Commentary", "COMMENTARY", "Audio Description",
                "Descriptive Audio", "Audiodescription", "Director’s Comments", "Visually Impaired",
                "Commentaires", "Kommentar", "Comentarios", "Comentários"})
            check(AudioPreference.special(false, 0, name));
        for (String name : new String[]{null, "Director's Cut", "Original", "Dolby Atmos", "Dialogue",
                "AD", "EN", "Main Audio", "Descriptive", "Extended Cut"})
            check(!AudioPreference.special(false, 0, name));
        check(AudioPreference.special(true, 0, null));
        check(AudioPreference.special(false, 8, null));
        check(AudioPreference.special(false, 512, null));
        check(!AudioPreference.special(false, 16, null));
        check(AudioPreference.sameLanguage("en", "eng"));
        check(AudioPreference.sameLanguage("pt-BR", "pt_br"));
        check(!AudioPreference.sameLanguage("pt-BR", "pt-PT"));
        check(!AudioPreference.sameLanguage("zh-Hant", "zh-Hans"));
        for (String tag : new String[]{null, "", "und", "zxx", "none", "mul", "mis"})
            check(!AudioPreference.sameLanguage(tag, tag));
        System.out.println(checks + " audio preference checks passed");
    }
}
