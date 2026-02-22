package com.dotastats.service;

import com.dotastats.exception.RateLimitException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class RateLimiter {

    private final ConcurrentLinkedQueue<Long> requestTimestamps = new ConcurrentLinkedQueue<>();

    @Value("${opendota.rate-limit-per-minute}")
    private int limit;

    public synchronized void acquire() {
        long now = System.currentTimeMillis();
        long windowStart = now - 60_000;

        // Remove timestamps older than 60 seconds
        while (!requestTimestamps.isEmpty() && requestTimestamps.peek() < windowStart) {
            requestTimestamps.poll();
        }

        if (requestTimestamps.size() >= limit) {
            throw new RateLimitException("Rate limit of " + limit + " requests per minute exceeded");
        }

        requestTimestamps.add(now);
    }
}
