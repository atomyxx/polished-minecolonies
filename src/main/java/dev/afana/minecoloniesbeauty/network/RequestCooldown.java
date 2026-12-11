package dev.afana.minecoloniesbeauty.network;

import java.util.Map;
import java.util.WeakHashMap;

/** Server-thread-only limiter. Rejected retries do not postpone the next allowed request. */
public final class RequestCooldown<T> {
    private final Map<T, Long> accepted = new WeakHashMap<>();
    private final int interval;

    public RequestCooldown(int interval) {
        if (interval < 1) throw new IllegalArgumentException("Positive interval required");
        this.interval = interval;
    }

    public boolean allow(T sender, long tick) {
        var previous = accepted.get(sender);
        if (previous != null && tick >= previous && tick - previous < interval) return false;
        accepted.put(sender, tick);
        return true;
    }
}
