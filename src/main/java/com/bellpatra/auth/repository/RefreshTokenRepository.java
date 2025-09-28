package com.bellpatra.auth.repository;

import com.bellpatra.auth.entity.RefreshToken;
import com.bellpatra.auth.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * RefreshToken Repository
 * 
 * Provides data access methods for RefreshToken entity
 * Includes custom queries for token management and cleanup
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    /**
     * Finds refresh token by token string
     * Used for token validation
     */
    Optional<RefreshToken> findByToken(String token);

    /**
     * Finds refresh tokens by user
     * Used for user session management
     */
    List<RefreshToken> findByUser(User user);

    /**
     * Finds refresh tokens by user with pagination
     * Used for user session management with pagination
     */
    Page<RefreshToken> findByUser(User user, Pageable pageable);

    /**
     * Finds refresh tokens by user and device
     * Used for device-specific session management
     */
    Optional<RefreshToken> findByUserAndDeviceId(User user, String deviceId);

    /**
     * Finds refresh tokens by user and active status
     * Used for active session management
     */
    List<RefreshToken> findByUserAndActive(User user, Boolean active);

    /**
     * Finds refresh tokens by user and remember me status
     * Used for remember me session management
     */
    List<RefreshToken> findByUserAndRememberMe(User user, Boolean rememberMe);

    /**
     * Finds refresh tokens by device ID
     * Used for device management
     */
    List<RefreshToken> findByDeviceId(String deviceId);

    /**
     * Finds refresh tokens by IP address
     * Used for security monitoring
     */
    List<RefreshToken> findByIpAddress(String ipAddress);

    /**
     * Finds refresh tokens by token family
     * Used for token rotation
     */
    List<RefreshToken> findByTokenFamily(String tokenFamily);

    /**
     * Finds active refresh tokens
     * Used for session management
     */
    List<RefreshToken> findByActive(Boolean active);

    /**
     * Finds expired refresh tokens
     * Used for cleanup
     */
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.expiresAt < :now")
    List<RefreshToken> findExpiredTokens(@Param("now") LocalDateTime now);

    /**
     * Finds refresh tokens expiring soon
     * Used for cleanup and notifications
     */
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.expiresAt BETWEEN :now AND :expiryTime")
    List<RefreshToken> findTokensExpiringSoon(@Param("now") LocalDateTime now, @Param("expiryTime") LocalDateTime expiryTime);

    /**
     * Finds refresh tokens by user and expiry range
     * Used for session analysis
     */
    @Query("SELECT rt FROM RefreshToken rt WHERE rt.user = :user AND rt.expiresAt BETWEEN :startTime AND :endTime")
    List<RefreshToken> findByUserAndExpiryRange(@Param("user") User user, 
                                               @Param("startTime") LocalDateTime startTime, 
                                               @Param("endTime") LocalDateTime endTime);

    /**
     * Finds refresh tokens by last used date
     * Used for session analysis
     */
    List<RefreshToken> findByLastUsedAtAfter(LocalDateTime date);

    /**
     * Finds refresh tokens by last used date with pagination
     * Used for session analysis with pagination
     */
    Page<RefreshToken> findByLastUsedAtAfter(LocalDateTime date, Pageable pageable);

    /**
     * Finds refresh tokens by creation date
     * Used for session analysis
     */
    List<RefreshToken> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Finds refresh tokens by creation date with pagination
     * Used for session analysis with pagination
     */
    Page<RefreshToken> findByCreatedAtAfter(LocalDateTime date, Pageable pageable);

    /**
     * Finds refresh tokens by version
     * Used for token rotation analysis
     */
    List<RefreshToken> findByVersion(Integer version);

    /**
     * Finds refresh tokens by scope
     * Used for permission management
     */
    List<RefreshToken> findByScopeContaining(String scope);

    /**
     * Finds refresh tokens by user agent
     * Used for device analysis
     */
    List<RefreshToken> findByUserAgentContaining(String userAgent);

    /**
     * Counts refresh tokens by user
     * Used for session limits
     */
    Long countByUser(User user);

    /**
     * Counts active refresh tokens by user
     * Used for active session limits
     */
    Long countByUserAndActive(User user, Boolean active);

    /**
     * Counts refresh tokens by device
     * Used for device limits
     */
    Long countByDeviceId(String deviceId);

    /**
     * Counts refresh tokens by IP address
     * Used for security monitoring
     */
    Long countByIpAddress(String ipAddress);

    /**
     * Counts expired refresh tokens
     * Used for cleanup statistics
     */
    @Query("SELECT COUNT(rt) FROM RefreshToken rt WHERE rt.expiresAt < :now")
    Long countExpiredTokens(@Param("now") LocalDateTime now);

    /**
     * Checks if token exists
     * Used for validation
     */
    boolean existsByToken(String token);

    /**
     * Checks if user has active tokens
     * Used for session validation
     */
    boolean existsByUserAndActive(User user, Boolean active);

    /**
     * Checks if device has active tokens
     * Used for device validation
     */
    boolean existsByDeviceIdAndActive(String deviceId, Boolean active);

    /**
     * Updates token's last used time
     * Used for session tracking
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.lastUsedAt = :lastUsedAt WHERE rt.id = :tokenId")
    void updateLastUsedTime(@Param("tokenId") Long tokenId, @Param("lastUsedAt") LocalDateTime lastUsedAt);

    /**
     * Revokes token
     * Used for session termination
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.active = false WHERE rt.id = :tokenId")
    void revokeToken(@Param("tokenId") Long tokenId);

    /**
     * Revokes all tokens for a user
     * Used for logout all sessions
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.active = false WHERE rt.user = :user")
    void revokeAllUserTokens(@Param("user") User user);

    /**
     * Revokes all tokens for a device
     * Used for device logout
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.active = false WHERE rt.deviceId = :deviceId")
    void revokeAllDeviceTokens(@Param("deviceId") String deviceId);

    /**
     * Revokes all tokens in a family
     * Used for token rotation
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.active = false WHERE rt.tokenFamily = :tokenFamily")
    void revokeAllTokensInFamily(@Param("tokenFamily") String tokenFamily);

    /**
     * Deletes expired tokens
     * Used for cleanup
     */
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.expiresAt < :now")
    void deleteExpiredTokens(@Param("now") LocalDateTime now);

    /**
     * Deletes old tokens
     * Used for cleanup
     */
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.createdAt < :cutoffDate")
    void deleteOldTokens(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Soft deletes token
     * Used for token deletion
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.deleted = true, rt.deletedAt = :deletedAt, rt.deletedBy = :deletedBy, rt.active = false WHERE rt.id = :tokenId")
    void softDeleteToken(@Param("tokenId") Long tokenId, @Param("deletedAt") LocalDateTime deletedAt, @Param("deletedBy") String deletedBy);

    /**
     * Restores soft deleted token
     * Used for token restoration
     */
    @Modifying
    @Query("UPDATE RefreshToken rt SET rt.deleted = false, rt.deletedAt = NULL, rt.deletedBy = NULL, rt.active = true WHERE rt.id = :tokenId")
    void restoreToken(@Param("tokenId") Long tokenId);

    /**
     * Finds tokens by multiple criteria
     * Used for advanced search
     */
    @Query("SELECT rt FROM RefreshToken rt WHERE " +
           "(:user IS NULL OR rt.user = :user) AND " +
           "(:active IS NULL OR rt.active = :active) AND " +
           "(:rememberMe IS NULL OR rt.rememberMe = :rememberMe) AND " +
           "(:deviceId IS NULL OR rt.deviceId = :deviceId) AND " +
           "(:ipAddress IS NULL OR rt.ipAddress = :ipAddress) AND " +
           "(:expired IS NULL OR " +
           "(:expired = true AND rt.expiresAt < :now) OR " +
           "(:expired = false AND rt.expiresAt >= :now))")
    Page<RefreshToken> findByCriteria(@Param("user") User user,
                                      @Param("active") Boolean active,
                                      @Param("rememberMe") Boolean rememberMe,
                                      @Param("deviceId") String deviceId,
                                      @Param("ipAddress") String ipAddress,
                                      @Param("expired") Boolean expired,
                                      @Param("now") LocalDateTime now,
                                      Pageable pageable);

    /**
     * Finds tokens requiring attention
     * Used for security monitoring
     */
    @Query("SELECT rt FROM RefreshToken rt WHERE " +
           "rt.active = true AND " +
           "rt.expiresAt > :now AND " +
           "(rt.failedAttempts > 0 OR " +
           "rt.lastUsedAt < :inactiveThreshold OR " +
           "rt.createdAt < :oldThreshold)")
    List<RefreshToken> findTokensRequiringAttention(@Param("now") LocalDateTime now,
                                                    @Param("inactiveThreshold") LocalDateTime inactiveThreshold,
                                                    @Param("oldThreshold") LocalDateTime oldThreshold);
}
