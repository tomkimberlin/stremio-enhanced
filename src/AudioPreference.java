import java.util.Locale;
import java.util.MissingResourceException;
import java.util.regex.Pattern;

/** Apply only to automatic audio picks. No dependence on the Android player. */
final class AudioPreference {
    private AudioPreference() {}

    // Media3 C.ROLE_FLAG_COMMENTARY and C.ROLE_FLAG_DESCRIBES_VIDEO.
    private static final int SPECIAL_ROLES = (1 << 3) | (1 << 9);
    private static final Pattern LABEL = Pattern.compile(
            "\\b(?:commentar(?:y|ies)|commentaire[s]?|kommentar[e]?|comentarios?|comentários?|"
            + "director['’]?s? comments|audio[ -]?description|descriptive audio|described video|"
            + "audio described|visually impaired)\\b",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    static boolean special(boolean commentary, int roles, String label) {
        return commentary || (roles & SPECIAL_ROLES) != 0 || label != null && LABEL.matcher(label).find();
    }

    private static String language(String tag) {
        if (tag == null) return "";
        Locale locale = Locale.forLanguageTag(tag.trim().replace('_', '-'));
        String code = locale.getLanguage();
        if (code.isEmpty() || code.equals("und") || code.equals("mul") || code.equals("zxx")
                || code.equals("none") || code.equals("mis")) return "";
        try {
            return locale.getISO3Language() + ":" + locale.getScript() + ":" + locale.getCountry()
                    + ":" + locale.getVariant();
        } catch (MissingResourceException unknown) {
            return "";
        }
    }

    static boolean sameLanguage(String original, String candidate) {
        String key = language(original);
        return !key.isEmpty() && key.equals(language(candidate));
    }
}
