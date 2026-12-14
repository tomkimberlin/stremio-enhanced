package tv.enhancements;

import java.util.function.Consumer;

/** One transition per item. All calls and timer callbacks run on the same player thread. */
public final class Autoplay {
    public enum Stream { ABSENT, LOADING, MATCH, MISMATCH, EMPTY }
    public enum Decision { PLAY_MATCH, STOCK }
    public static final long MAX_WAIT_MS = 10_000;

    public interface Scheduler {
        /** Nonnegative monotonic milliseconds. */
        long nowMs();

        /** Enqueue once at or after the deadline. Return a handle that cancels the timer. */
        Runnable at(long deadlineMs, Runnable callback);
    }

    private final boolean enabled;
    private final Scheduler clock;
    private final Consumer<Decision> finish;
    private boolean started, closed;
    private long deadline, lastTime;
    private Runnable cancelTimer;

    public Autoplay(boolean enabled, Scheduler clock, Consumer<Decision> finish) {
        this.enabled = enabled;
        this.clock = clock;
        this.finish = finish;
    }

    /** Start only for a host-requested transition. Never reset or extend the original deadline. */
    public void start(long originalDeadlineMs) {
        if (started || closed) return;
        started = true;
        lastTime = clock.nowMs();
        if (lastTime < 0 || originalDeadlineMs <= lastTime) {
            complete(Decision.STOCK);
            return;
        }
        deadline = lastTime + Math.min(MAX_WAIT_MS, originalDeadlineMs - lastTime);
        cancelTimer = clock.at(deadline, () -> complete(Decision.STOCK));
    }

    /** The host supplies the match result. A delayed timer cannot let a late match through. */
    public void update(Stream stream) {
        if (!started || closed) return;
        long now = clock.nowMs();
        if (now < lastTime || now >= deadline) {
            complete(Decision.STOCK);
            return;
        }
        lastTime = now;
        if (keepPending(enabled, true, stream == Stream.ABSENT, stream == Stream.LOADING)) return;
        complete(stream == Stream.MATCH ? Decision.PLAY_MATCH : Decision.STOCK);
    }

    public void cancel() {
        if (closed) return;
        closed = true;
        if (cancelTimer != null) cancelTimer.run();
        cancelTimer = null;
    }

    private void complete(Decision decision) {
        if (closed) return;
        cancel();
        finish.accept(decision);
    }

    // Timer cancellation and the host's final ownership checks can consume time.
    boolean beforeDeadline() {
        long now = clock.nowMs();
        return started && now >= lastTime && now < deadline;
    }

    /** One branch only, retained for baseline comparisons. Use start/update for lifecycle events. */
    public static boolean keepPending(boolean enabled, boolean wasPending,
            boolean lastUsedStreamAbsent, boolean stockWouldWait) {
        return wasPending && (stockWouldWait || (enabled && lastUsedStreamAbsent));
    }
}
