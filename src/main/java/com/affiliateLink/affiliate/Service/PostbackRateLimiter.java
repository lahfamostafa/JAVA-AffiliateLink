package com.affiliateLink.affiliate.Service;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PostbackRateLimiter {

    private static final long WINDOW_NANOS = Duration.ofMinutes(1).toNanos();

    private final int limitPerMinute;
    private final Deque<Attempt> attempts = new ArrayDeque<>();
    private final Map<Long, Integer> countsByAdvertiser = new HashMap<>();

    public PostbackRateLimiter(
            @Value("${affiliate.postback.rate-limit-per-minute}") int limitPerMinute) {
        if (limitPerMinute < 1) {
            throw new IllegalArgumentException(
                    "affiliate.postback.rate-limit-per-minute doit être supérieur à zéro.");
        }
        this.limitPerMinute = limitPerMinute;
    }

    // synchronized كتضمن أن Thread واحد فقط يدخل لهاد méthode في نفس اللحظة بالنسبة لنفس instance ديال الكلاس.
    public synchronized Decision tryAcquire(Long advertiserId) {
        long now = System.nanoTime();
        removeExpiredAttempts(now - WINDOW_NANOS);

        int currentCount = countsByAdvertiser.getOrDefault(advertiserId, 0);
        if (currentCount >= limitPerMinute) {
            long oldestAttempt = attempts.stream()
                    .filter(attempt -> attempt.advertiserId().equals(advertiserId))
                    .mapToLong(Attempt::timestampNanos)
                    .findFirst()
                    .orElseThrow();

            long remainingNanos = oldestAttempt + WINDOW_NANOS - now;
            long retryAfterSeconds = Math.max(
                    1,
                    (remainingNanos + 999_999_999L) / 1_000_000_000L);

            return new Decision(false, retryAfterSeconds);
        }

        attempts.addLast(new Attempt(advertiserId, now));
        countsByAdvertiser.put(advertiserId, currentCount + 1);
        return new Decision(true, 0);
    }

    private void removeExpiredAttempts(long cutoffNanos) {
        while (!attempts.isEmpty()
                && attempts.peekFirst().timestampNanos() <= cutoffNanos) {
            Attempt expired = attempts.removeFirst();
            Long advertiserId = expired.advertiserId();
            int remainingCount = countsByAdvertiser.get(advertiserId) - 1;

            if (remainingCount == 0) {
                countsByAdvertiser.remove(advertiserId);
            } else {
                countsByAdvertiser.put(advertiserId, remainingCount);
            }
        }
    }

    private record Attempt(Long advertiserId, long timestampNanos) {}

    public record Decision(boolean allowed, long retryAfterSeconds) {}
}