package com.a;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/* Sliding Window Log algorithm is the clearest way to implement exact rate limiting—it records the timestamp
of every allowed request in a queue and evicts timestamps older than the rolling time window.
 */
public class RateLimiter_SlidingWindow {

    // 1. Configuration per API
    static class WindowConfig {
        final int maxRequests;
        final long windowMillis;

        WindowConfig(int maxRequests, long windowMillis) {
            this.maxRequests = maxRequests;
            this.windowMillis = windowMillis;
        }
    }

    // 2. Per-User Request Log (Timestamps)
    static class RequestLog {
        // Stores timestamps in chronological order
        final Deque<Long> timestamps = new ArrayDeque<>();
    }

    // 3. Core Sliding Window Engine
    static class SlidingWindowRateLimiter {
        private final Map<String, WindowConfig> configs =
                new ConcurrentHashMap<>();
        private final Map<String, RequestLog> logs =
                new ConcurrentHashMap<>();

        public void configureApi(
                String api,
                WindowConfig cfg
        ) {
            configs.put(api, cfg);
        }

        public boolean allowRequest(
                String userId,
                String api
        ) {
            WindowConfig cfg = configs.get(api);
            if (cfg == null) {
                return true;
            }

            String key = userId + ":" + api;
            long now = System.currentTimeMillis();

            RequestLog log = logs.computeIfAbsent(
                    key,
                    k -> new RequestLog()
            );

            // Fine-grained lock per user+api
            synchronized (log) {
                long cutoff = now - cfg.windowMillis;

                // Evict expired timestamps from head
                while (!log.timestamps.isEmpty()
                        && log.timestamps.peekFirst() <= cutoff) {
                    log.timestamps.pollFirst();
                }

                // Check remaining count inside rolling window
                if (log.timestamps.size() < cfg.maxRequests) {
                    log.timestamps.addLast(now);
                    return true;
                }
                return false;
            }
        }
    }

    // 4. Local Test Harness
    public static void main(String[] args)
            throws InterruptedException {

        SlidingWindowRateLimiter limiter =
                new SlidingWindowRateLimiter();

        // Allow max 3 requests per 2000ms (2 seconds)
        limiter.configureApi(
                "createOrder",
                new WindowConfig(3, 2000)
        );

        String user = "user_42";

        System.out.println("--- 3 quick calls (Allowed) ---");
        for (int i = 1; i <= 3; i++) {
            System.out.println(
                    "Call " + i + ": " +
                            limiter.allowRequest(user, "createOrder")
            );
            Thread.sleep(300); // Space calls 300ms apart
        }

        // 900ms elapsed total; window is 2000ms -> rejected
        System.out.println(
                "Call 4 (Immediate): " +
                        limiter.allowRequest(user, "createOrder")
        );

        // Wait 1200ms so the 1st call expires (>2000ms)
        System.out.println("--- Waiting 1.2 seconds ---");
        Thread.sleep(1200);

        System.out.println(
                "Call 5 (1st expired): " +
                        limiter.allowRequest(user, "createOrder")
        );
    }
}

