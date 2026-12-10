package com.qadam.security;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * Allows at most "limit" calls per "windowMillis" for each key (for example an IP address + a URL).
 * Pure Java and thread-safe. The clock is injected so tests do not have to wait.
 */
public final class SlidingWindowRateLimiter {

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final int limit;
    private final long windowMillis;
    private final LongSupplier clock;
    private final Map<String, Deque<Long>> calls = new HashMap<>();

    public SlidingWindowRateLimiter(int limit, long windowMillis, LongSupplier clock) {
        this.limit = limit;
        this.windowMillis = windowMillis;
        this.clock = clock;
    }

    /** Records a call and returns true if it is allowed, false if the limit is already reached. */
    public synchronized boolean tryAcquire(String key) {
        long now = clock.getAsLong();
        if (calls.size() > CLEANUP_THRESHOLD) {
            calls.values().removeIf(q -> q.isEmpty() || now - q.peekLast() >= windowMillis);
        }
        Deque<Long> queue = calls.computeIfAbsent(key, k -> new ArrayDeque<>());
        while (!queue.isEmpty() && now - queue.peekFirst() >= windowMillis) {
            queue.pollFirst();
        }
        if (queue.size() >= limit) {
            return false;
        }
        queue.addLast(now);
        return true;
    }
}
