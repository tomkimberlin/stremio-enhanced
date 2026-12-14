import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import tv.enhancements.PgsPreference;
import tv.enhancements.SubtitleFormat;

/** Immutable, highest priority first. The old single-format key is already a valid one-item order. */
final class FormatOrder {
    static final FormatOrder EMPTY = new FormatOrder(Collections.<SubtitleFormat>emptyList());
    final List<SubtitleFormat> values;

    private FormatOrder(List<SubtitleFormat> list) { values = Collections.unmodifiableList(list); }

    static FormatOrder read(Object stored) {
        if (!(stored instanceof String) || ((String) stored).length() > 128) return EMPTY;
        ArrayList<SubtitleFormat> result = new ArrayList<>();
        for (String name : ((String) stored).split(",", -1)) {
            SubtitleFormat format;
            try { format = SubtitleFormat.valueOf(name); }
            catch (IllegalArgumentException unknown) { return EMPTY; }
            if (format == SubtitleFormat.NONE || result.contains(format)) return EMPTY;
            result.add(format);
        }
        return new FormatOrder(result);
    }

    String encode() {
        StringBuilder data = new StringBuilder();
        for (SubtitleFormat format : values) {
            if (data.length() > 0) data.append(',');
            data.append(format.name());
        }
        return data.toString();
    }

    boolean empty() { return values.isEmpty(); }

    FormatOrder append(SubtitleFormat format) {
        if (format == null || format == SubtitleFormat.NONE || values.contains(format)) return this;
        ArrayList<SubtitleFormat> result = new ArrayList<>(values);
        result.add(format);
        return new FormatOrder(result);
    }

    FormatOrder edit(SubtitleFormat format, String action) {
        int index = values.indexOf(format);
        if (index < 0) return this;
        ArrayList<SubtitleFormat> result = new ArrayList<>(values);
        if ("remove".equals(action)) result.remove(index);
        else if ("up".equals(action) && index > 0) Collections.swap(result, index, index - 1);
        else if ("down".equals(action) && index + 1 < result.size()) Collections.swap(result, index, index + 1);
        else return this;
        return result.isEmpty() ? EMPTY : new FormatOrder(result);
    }

    /** A preferred track already selected outranks any later entry. No match means keep stock. */
    int choose(SubtitleFormat selected, String language, List<PgsPreference.Track> tracks) {
        for (SubtitleFormat preferred : values) {
            if (preferred == selected) return PgsPreference.KEEP;
            int index = new PgsPreference(preferred).choose(PgsPreference.Intent.AUTOMATIC, language, tracks);
            if (index != PgsPreference.KEEP) return index;
        }
        return PgsPreference.KEEP;
    }
}
