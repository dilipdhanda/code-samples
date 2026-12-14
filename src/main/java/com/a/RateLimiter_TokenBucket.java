package com.a;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/* The Token Bucket algorithm is the industry standard for interviews because it is memory-efficient, handles
traffic bursts smoothly, and naturally solves fixed-window boundary spikes
 */
public class RateLimiter_TokenBucket {

    // 1. Configuration per API or Tier
    static class RateConfig {
        final int capacity;           // Max burst size
        final double refillPerMillis; // Tokens added per ms

        RateConfig(int capacity, int tokensPerSecond) {
            this.capacity = capacity;
            this.refillPerMillis = tokensPerSecond / 1000.0;
        }
    }

    // 2. Per-User Runtime State
    static class TokenBucket {
        double tokens;
        long lastRefillTime;

        TokenBucket(int capacity, long now) {
            this.tokens = capacity;
            this.lastRefillTime = now;
        }
    }

    // 3. Core Rate Limiter Engine
    static class RateLimiter {
        private final Map<String, RateConfig> configs =
                new ConcurrentHashMap<>();
        private final Map<String, TokenBucket> buckets =
                new ConcurrentHashMap<>();

        public void configureApi(String api, RateConfig cfg) {
            configs.put(api, cfg);
        }

        public boolean allowRequest(String userId, String api) {
            RateConfig cfg = configs.get(api);
            if (cfg == null) {
                return true; // Or false if strict allowlist
            }

            String key = userId + ":" + api;
            long now = System.currentTimeMillis();

            TokenBucket bucket = buckets.computeIfAbsent(
                    key,
                    k -> new TokenBucket(cfg.capacity, now)
            );

            // Fine-grained lock: only blocks same user+api
            synchronized (bucket) {
                refill(bucket, cfg, now);

                if (bucket.tokens >= 1.0) {
                    bucket.tokens -= 1.0;
                    return true;
                }
                return false;
            }
        }

        private void refill(
                TokenBucket bucket,
                RateConfig cfg,
                long now
        ) {
            long elapsed = now - bucket.lastRefillTime;
            if (elapsed > 0) {
                double added = elapsed * cfg.refillPerMillis;
                bucket.tokens = Math.min(
                        cfg.capacity,
                        bucket.tokens + added
                );
                bucket.lastRefillTime = now;
            }
        }
    }

    // 4. Local Test Harness
    public static void main(String[] args)
            throws InterruptedException {

        RateLimiter limiter = new RateLimiter();
        // Burst of 3 requests, refills 1 token per second
        limiter.configureApi(
                "createOrder",
                new RateConfig(3, 1)
        );

        String user = "user_42";

        System.out.println("--- Burst of 4 calls ---");
        for (int i = 1; i <= 4; i++) {
            boolean ok = limiter.allowRequest(
                    user,
                    "createOrder"
            );
            System.out.println("Call " + i + ": " + ok);
        }

        System.out.println("--- Waiting 1.1 seconds ---");
        Thread.sleep(1100);

        boolean afterWait = limiter.allowRequest(
                user,
                "createOrder"
        );
        System.out.println("Call 5: " + afterWait);
    }
}

