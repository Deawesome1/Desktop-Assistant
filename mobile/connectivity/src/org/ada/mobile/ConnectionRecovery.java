package org.ada.mobile;

/** Per-loop retry policy. Neither probes nor recovery resubmit an execution. */
public final class ConnectionRecovery {
    private long delayMs;
    private final long initialMs;
    private final long maximumMs;

    public ConnectionRecovery(long initialMs, long maximumMs) {
        if (initialMs <= 0 || maximumMs < initialMs) throw new IllegalArgumentException();
        this.initialMs = initialMs;
        this.maximumMs = maximumMs;
        reset();
    }

    public void reset() { delayMs = initialMs; }

    public long retryDelay() {
        long next = delayMs;
        delayMs = delayMs >= maximumMs - delayMs ? maximumMs : delayMs * 2;
        return next;
    }
}
