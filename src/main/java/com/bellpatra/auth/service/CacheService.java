package com.bellpatra.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Cache Service for Redis operations
 * 
 * This service provides caching functionality using Redis for:
 * - User session management
 * - JWT token blacklisting
 * - Rate limiting
 * - Temporary data storage
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CacheService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    
    // Cache key prefixes
    private static final String USER_SESSION_PREFIX = "user:session:";
    private static final String JWT_BLACKLIST_PREFIX = "jwt:blacklist:";
    private static final String RATE_LIMIT_PREFIX = "rate:limit:";
    private static final String USER_CACHE_PREFIX = "user:cache:";
    private static final String REFRESH_TOKEN_PREFIX = "refresh:token:";
    private static final String LOGIN_ATTEMPTS_PREFIX = "login:attempts:";
    
    /**
     * Stores a value in cache with TTL
     */
    public void set(String key, Object value, Duration ttl) {
        try {
            redisTemplate.opsForValue().set(key, value, ttl);
            log.debug("Cached value for key: {} with TTL: {}", key, ttl);
        } catch (Exception e) {
            log.error("Failed to cache value for key: {}", key, e);
        }
    }
    
    /**
     * Stores a value in cache with TTL in seconds
     */
    public void set(String key, Object value, long ttlSeconds) {
        set(key, value, Duration.ofSeconds(ttlSeconds));
    }
    
    /**
     * Retrieves a value from cache
     */
    public Optional<Object> get(String key) {
        try {
            Object value = redisTemplate.opsForValue().get(key);
            return Optional.ofNullable(value);
        } catch (Exception e) {
            log.error("Failed to retrieve value for key: {}", key, e);
            return Optional.empty();
        }
    }
    
    /**
     * Retrieves a value from cache with type casting
     */
    @SuppressWarnings("unchecked")
    public <T> Optional<T> get(String key, Class<T> type) {
        return get(key).map(value -> {
            if (type.isInstance(value)) {
                return (T) value;
            }
            return null;
        });
    }
    
    /**
     * Deletes a value from cache
     */
    public boolean delete(String key) {
        try {
            Boolean deleted = redisTemplate.delete(key);
            log.debug("Deleted cache key: {} - {}", key, deleted);
            return Boolean.TRUE.equals(deleted);
        } catch (Exception e) {
            log.error("Failed to delete cache key: {}", key, e);
            return false;
        }
    }
    
    /**
     * Checks if a key exists in cache
     */
    public boolean exists(String key) {
        try {
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("Failed to check existence of key: {}", key, e);
            return false;
        }
    }
    
    /**
     * Sets expiration for a key
     */
    public boolean expire(String key, Duration ttl) {
        try {
            Boolean expired = redisTemplate.expire(key, ttl);
            return Boolean.TRUE.equals(expired);
        } catch (Exception e) {
            log.error("Failed to set expiration for key: {}", key, e);
            return false;
        }
    }
    
    /**
     * Gets TTL for a key in seconds
     */
    public long getTtl(String key) {
        try {
            Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);
            return ttl != null ? ttl : -1;
        } catch (Exception e) {
            log.error("Failed to get TTL for key: {}", key, e);
            return -1;
        }
    }
    
    // ===========================================
    // User Session Management
    // ===========================================
    
    /**
     * Stores user session data
     */
    public void storeUserSession(UUID userId, String sessionId, Object sessionData, Duration ttl) {
        String key = USER_SESSION_PREFIX + userId + ":" + sessionId;
        set(key, sessionData, ttl);
    }
    
    /**
     * Retrieves user session data
     */
    public Optional<Object> getUserSession(UUID userId, String sessionId) {
        String key = USER_SESSION_PREFIX + userId + ":" + sessionId;
        return get(key);
    }
    
    /**
     * Deletes user session
     */
    public boolean deleteUserSession(UUID userId, String sessionId) {
        String key = USER_SESSION_PREFIX + userId + ":" + sessionId;
        return delete(key);
    }
    
    // ===========================================
    // JWT Token Management
    // ===========================================
    
    /**
     * Blacklists a JWT token
     */
    public void blacklistJwtToken(String token, Duration ttl) {
        String key = JWT_BLACKLIST_PREFIX + token;
        set(key, "blacklisted", ttl);
    }
    
    /**
     * Checks if a JWT token is blacklisted
     */
    public boolean isJwtTokenBlacklisted(String token) {
        String key = JWT_BLACKLIST_PREFIX + token;
        return exists(key);
    }
    
    // ===========================================
    // Rate Limiting
    // ===========================================
    
    /**
     * Increments rate limit counter
     */
    public long incrementRateLimit(String identifier, Duration window) {
        String key = RATE_LIMIT_PREFIX + identifier;
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count == 1) {
                // Set expiration only on first increment
                expire(key, window);
            }
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Failed to increment rate limit for: {}", identifier, e);
            return 0;
        }
    }
    
    /**
     * Gets current rate limit count
     */
    public long getRateLimitCount(String identifier) {
        String key = RATE_LIMIT_PREFIX + identifier;
        return get(key, Long.class).orElse(0L);
    }
    
    /**
     * Resets rate limit counter
     */
    public boolean resetRateLimit(String identifier) {
        String key = RATE_LIMIT_PREFIX + identifier;
        return delete(key);
    }
    
    // ===========================================
    // User Data Caching
    // ===========================================
    
    /**
     * Caches user data
     */
    public void cacheUserData(UUID userId, Object userData, Duration ttl) {
        String key = USER_CACHE_PREFIX + userId;
        set(key, userData, ttl);
    }
    
    /**
     * Retrieves cached user data
     */
    public Optional<Object> getCachedUserData(UUID userId) {
        String key = USER_CACHE_PREFIX + userId;
        return get(key);
    }
    
    /**
     * Invalidates user cache
     */
    public boolean invalidateUserCache(UUID userId) {
        String key = USER_CACHE_PREFIX + userId;
        return delete(key);
    }
    
    // ===========================================
    // Refresh Token Management
    // ===========================================
    
    /**
     * Caches refresh token data
     */
    public void cacheRefreshToken(String token, Object tokenData, Duration ttl) {
        String key = REFRESH_TOKEN_PREFIX + token;
        set(key, tokenData, ttl);
    }
    
    /**
     * Retrieves cached refresh token data
     */
    public Optional<Object> getCachedRefreshToken(String token) {
        String key = REFRESH_TOKEN_PREFIX + token;
        return get(key);
    }
    
    /**
     * Invalidates refresh token cache
     */
    public boolean invalidateRefreshToken(String token) {
        String key = REFRESH_TOKEN_PREFIX + token;
        return delete(key);
    }
    
    // ===========================================
    // Login Attempts Tracking
    // ===========================================
    
    /**
     * Records a login attempt
     */
    public long recordLoginAttempt(String identifier, Duration window) {
        String key = LOGIN_ATTEMPTS_PREFIX + identifier;
        try {
            Long count = redisTemplate.opsForValue().increment(key);
            if (count == 1) {
                // Set expiration only on first increment
                expire(key, window);
            }
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("Failed to record login attempt for: {}", identifier, e);
            return 0;
        }
    }
    
    /**
     * Gets login attempt count
     */
    public long getLoginAttemptCount(String identifier) {
        String key = LOGIN_ATTEMPTS_PREFIX + identifier;
        return get(key, Long.class).orElse(0L);
    }
    
    /**
     * Resets login attempt count
     */
    public boolean resetLoginAttempts(String identifier) {
        String key = LOGIN_ATTEMPTS_PREFIX + identifier;
        return delete(key);
    }
    
    // ===========================================
    // Utility Methods
    // ===========================================
    
    /**
     * Clears all cache entries with a specific pattern
     */
    public void clearPattern(String pattern) {
        try {
            redisTemplate.delete(redisTemplate.keys(pattern));
            log.info("Cleared cache entries matching pattern: {}", pattern);
        } catch (Exception e) {
            log.error("Failed to clear cache pattern: {}", pattern, e);
        }
    }
    
    /**
     * Gets cache statistics
     */
    public String getCacheStats() {
        try {
            return "Cache service is operational";
        } catch (Exception e) {
            log.error("Failed to get cache stats", e);
            return "Cache service error";
        }
    }
}
