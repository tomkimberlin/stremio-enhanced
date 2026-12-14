import java.util.ArrayList;
import java.util.List;
import tv.enhancements.Autoplay;
import tv.enhancements.PgsPreference.Track;

/** Single-transition virtual clock. Tests may deliberately deliver the timer late. */
final class Fixture implements Autoplay.Scheduler {
    long now;
    long due;
    int schedules;
    Runnable timer;
    final List<Autoplay.Decision> results = new ArrayList<>();

    public long nowMs() { return now; }

    public Runnable at(long deadline, Runnable callback) {
        if (timer != null) throw new AssertionError("duplicate timer");
        schedules++;
        due = deadline;
        timer = callback;
        return () -> timer = null;
    }

    void advance(long time) {
        now = time;
        if (timer != null && now >= due) timer.run();
    }

    static Track track(String entry) {
        String[] m = entry.split(",", -1);
        return new Track(m[0], null, m[1], m[5].equals("1"), m[3].equals("1"),
                         m[4].equals("1"), m[2].equals("1"));
    }
}
