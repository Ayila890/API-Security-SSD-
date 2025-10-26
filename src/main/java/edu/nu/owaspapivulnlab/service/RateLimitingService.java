package edu.nu.owaspapivulnlab.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.ConcurrentHashMap;

/**
 * FIX API4-Unrestricted Resource Consumption: Rate limiting service using Bucket4j
 * Prevents abuse and DoS attacks by limiting requests per time period
 */
@Service
public class RateLimitingService {
    
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    /**
     * FIX API4: Create bucket for login attempts - 5 attempts per minute per IP
     */
    public Bucket createLoginBucket() {
        Bandwidth limit = Bandwidth.classic(5, Refill.intervally(5, Duration.ofMinutes(1)));
        return Bucket4j.builder()
            .addLimit(limit)
            .build();
    }

    /**
     * FIX API4: Create bucket for transfer operations - 10 transfers per minute per user
     */
    public Bucket createTransferBucket() {
        Bandwidth limit = Bandwidth.classic(10, Refill.intervally(10, Duration.ofMinutes(1)));
        return Bucket4j.builder()
            .addLimit(limit)
            .build();
    }

    /**
     * FIX API4: Create bucket for general API operations - 100 requests per minute
     */
    public Bucket createGeneralBucket() {
        Bandwidth limit = Bandwidth.classic(100, Refill.intervally(100, Duration.ofMinutes(1)));
        return Bucket4j.builder()
            .addLimit(limit)
            .build();
    }

    /**
     * FIX API4: Get or create bucket for user and operation type
     */
    public Bucket getBucket(String userKey, String operationType) {
        String bucketKey = userKey + ":" + operationType;
        return buckets.computeIfAbsent(bucketKey, k -> {
            switch (operationType) {
                case "login":
                    return createLoginBucket();
                case "transfer":
                    return createTransferBucket();
                default:
                    return createGeneralBucket();
            }
        });
    }

    /**
     * FIX API4: Check if operation is allowed within rate limits
     */
    public boolean isAllowed(String userKey, String operationType) {
        Bucket bucket = getBucket(userKey, operationType);
        return bucket.tryConsume(1);
    }
}