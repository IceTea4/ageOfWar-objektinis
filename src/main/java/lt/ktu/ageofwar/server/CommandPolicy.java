package lt.ktu.ageofwar.server;

import lt.ktu.ageofwar.common.Team;

import java.util.EnumMap;
import java.util.Map;

/**
 * Proxy - the access rule applied by {@link CommandAccessProxy}: one player may send at most one
 * command per server tick.
 * The server simulates 20 ticks per second (one every 50 ms) and broadcasts the state once per
 * tick, so a second command inside the same tick could not be seen by the player anyway. A human
 * click is never that fast, so the rule does not reject
 * legitimate actions - it only stops a flood from a modified or broken client.
 * Counts what it let through and what it blocked
 */
public final class CommandPolicy {
    // 50 ms - one command per tick
    public static final long MIN_INTERVAL_NANOS = 50_000_000L;

    private final long minIntervalNanos;
    private final Map<Team, Long> lastAllowedAt = new EnumMap<>(Team.class);
    private int allowed;
    private int blocked;

    public CommandPolicy() {
        this(MIN_INTERVAL_NANOS);
    }

    // Package-private: ProxyBenchmark passes 0 to switch the limit off and measure the proxy itself
    CommandPolicy(long minIntervalNanos) {
        this.minIntervalNanos = minIntervalNanos;
    }

    //Lets the command through if the team's previous one is old enough
    public synchronized boolean allows(Team team) {
        long now = System.nanoTime();
        Long last = lastAllowedAt.get(team);
        if (last != null && now - last < minIntervalNanos) {
            blocked++;
            return false;
        }
        lastAllowedAt.put(team, now);
        allowed++;
        return true;
    }

    public synchronized int getAllowedCount() {
        return allowed;
    }

    public synchronized int getBlockedCount() {
        return blocked;
    }

    /** New match: forget the windows and the counters. */
    public synchronized void reset() {
        lastAllowedAt.clear();
        allowed = 0;
        blocked = 0;
    }
}
