package com.bellpatra.auth.repository;

import com.bellpatra.auth.entity.Pin;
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
 * Pin Repository
 * 
 * Provides data access methods for Pin entity
 * Includes custom queries for PIN management and security
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface PinRepository extends JpaRepository<Pin, UUID> {

    /**
     * Finds PIN by user
     * Used for PIN validation
     */
    Optional<Pin> findByUser(User user);

    /**
     * Finds PIN by user and device
     * Used for device-specific PIN management
     */
    Optional<Pin> findByUserAndDeviceId(User user, String deviceId);

    /**
     * Finds PIN by user and active status
     * Used for active PIN management
     */
    Optional<Pin> findByUserAndActive(User user, Boolean active);

    /**
     * Finds PIN by user and purpose
     * Used for purpose-specific PIN management
     */
    Optional<Pin> findByUserAndPurpose(User user, Pin.PinPurpose purpose);

    /**
     * Finds PIN by user, device, and active status
     * Used for device-specific active PIN management
     */
    Optional<Pin> findByUserAndDeviceIdAndActive(User user, String deviceId, Boolean active);

    /**
     * Finds PINs by user
     * Used for user PIN management
     */
    List<Pin> findByUser(User user);

    /**
     * Finds PINs by user with pagination
     * Used for user PIN management with pagination
     */
    Page<Pin> findByUser(User user, Pageable pageable);

    /**
     * Finds PINs by device ID
     * Used for device management
     */
    List<Pin> findByDeviceId(String deviceId);

    /**
     * Finds PINs by purpose
     * Used for purpose-based queries
     */
    List<Pin> findByPurpose(Pin.PinPurpose purpose);

    /**
     * Finds PINs by active status
     * Used for active PIN management
     */
    List<Pin> findByActive(Boolean active);

    /**
     * Finds PINs by temporary status
     * Used for temporary PIN management
     */
    List<Pin> findByTemporary(Boolean temporary);

    /**
     * Finds PINs by IP address
     * Used for security monitoring
     */
    List<Pin> findByIpAddress(String ipAddress);

    /**
     * Finds expired PINs
     * Used for cleanup
     */
    @Query("SELECT p FROM Pin p WHERE p.expiresAt IS NOT NULL AND p.expiresAt < :now")
    List<Pin> findExpiredPins(@Param("now") LocalDateTime now);

    /**
     * Finds PINs expiring soon
     * Used for cleanup and notifications
     */
    @Query("SELECT p FROM Pin p WHERE p.expiresAt IS NOT NULL AND p.expiresAt BETWEEN :now AND :expiryTime")
    List<Pin> findPinsExpiringSoon(@Param("now") LocalDateTime now, @Param("expiryTime") LocalDateTime expiryTime);

    /**
     * Finds locked PINs
     * Used for security management
     */
    @Query("SELECT p FROM Pin p WHERE p.lockedUntil IS NOT NULL AND p.lockedUntil > :now")
    List<Pin> findLockedPins(@Param("now") LocalDateTime now);

    /**
     * Finds PINs by failed attempts
     * Used for security monitoring
     */
    List<Pin> findByFailedAttemptsGreaterThan(Integer attempts);

    /**
     * Finds PINs by version
     * Used for PIN rotation analysis
     */
    List<Pin> findByVersion(Integer version);

    /**
     * Finds PINs by user agent
     * Used for device analysis
     */
    List<Pin> findByUserAgentContaining(String userAgent);

    /**
     * Finds PINs by creation date
     * Used for PIN analysis
     */
    List<Pin> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Finds PINs by creation date with pagination
     * Used for PIN analysis with pagination
     */
    Page<Pin> findByCreatedAtAfter(LocalDateTime date, Pageable pageable);

    /**
     * Finds PINs by last used date
     * Used for PIN usage analysis
     */
    List<Pin> findByLastUsedAtAfter(LocalDateTime date);

    /**
     * Finds PINs by last used date with pagination
     * Used for PIN usage analysis with pagination
     */
    Page<Pin> findByLastUsedAtAfter(LocalDateTime date, Pageable pageable);

    /**
     * Finds PINs by user and expiry range
     * Used for PIN analysis
     */
    @Query("SELECT p FROM Pin p WHERE p.user = :user AND p.expiresAt BETWEEN :startTime AND :endTime")
    List<Pin> findByUserAndExpiryRange(@Param("user") User user, 
                                       @Param("startTime") LocalDateTime startTime, 
                                       @Param("endTime") LocalDateTime endTime);

    /**
     * Counts PINs by user
     * Used for PIN limits
     */
    Long countByUser(User user);

    /**
     * Counts active PINs by user
     * Used for active PIN limits
     */
    Long countByUserAndActive(User user, Boolean active);

    /**
     * Counts PINs by device
     * Used for device limits
     */
    Long countByDeviceId(String deviceId);

    /**
     * Counts PINs by purpose
     * Used for purpose-based limits
     */
    Long countByPurpose(Pin.PinPurpose purpose);

    /**
     * Counts PINs by IP address
     * Used for security monitoring
     */
    Long countByIpAddress(String ipAddress);

    /**
     * Counts expired PINs
     * Used for cleanup statistics
     */
    @Query("SELECT COUNT(p) FROM Pin p WHERE p.expiresAt IS NOT NULL AND p.expiresAt < :now")
    Long countExpiredPins(@Param("now") LocalDateTime now);

    /**
     * Counts locked PINs
     * Used for security statistics
     */
    @Query("SELECT COUNT(p) FROM Pin p WHERE p.lockedUntil IS NOT NULL AND p.lockedUntil > :now")
    Long countLockedPins(@Param("now") LocalDateTime now);

    /**
     * Checks if PIN exists for user
     * Used for validation
     */
    boolean existsByUser(User user);

    /**
     * Checks if PIN exists for user and device
     * Used for validation
     */
    boolean existsByUserAndDeviceId(User user, String deviceId);

    /**
     * Checks if active PIN exists for user
     * Used for validation
     */
    boolean existsByUserAndActive(User user, Boolean active);

    /**
     * Checks if PIN exists for user and purpose
     * Used for validation
     */
    boolean existsByUserAndPurpose(User user, Pin.PinPurpose purpose);

    /**
     * Updates PIN's last used time
     * Used for PIN tracking
     */
    @Modifying
    @Query("UPDATE Pin p SET p.lastUsedAt = :lastUsedAt WHERE p.id = :pinId")
    void updateLastUsedTime(@Param("pinId") Long pinId, @Param("lastUsedAt") LocalDateTime lastUsedAt);

    /**
     * Updates PIN's failed attempts
     * Used for security tracking
     */
    @Modifying
    @Query("UPDATE Pin p SET p.failedAttempts = :attempts WHERE p.id = :pinId")
    void updateFailedAttempts(@Param("pinId") Long pinId, @Param("attempts") Integer attempts);

    /**
     * Resets PIN's failed attempts
     * Used for security management
     */
    @Modifying
    @Query("UPDATE Pin p SET p.failedAttempts = 0, p.lockedUntil = NULL WHERE p.id = :pinId")
    void resetFailedAttempts(@Param("pinId") Long pinId);

    /**
     * Locks PIN
     * Used for security management
     */
    @Modifying
    @Query("UPDATE Pin p SET p.lockedUntil = :lockedUntil WHERE p.id = :pinId")
    void lockPin(@Param("pinId") Long pinId, @Param("lockedUntil") LocalDateTime lockedUntil);

    /**
     * Unlocks PIN
     * Used for security management
     */
    @Modifying
    @Query("UPDATE Pin p SET p.lockedUntil = NULL, p.failedAttempts = 0 WHERE p.id = :pinId")
    void unlockPin(@Param("pinId") Long pinId);

    /**
     * Deactivates PIN
     * Used for PIN management
     */
    @Modifying
    @Query("UPDATE Pin p SET p.active = false WHERE p.id = :pinId")
    void deactivatePin(@Param("pinId") Long pinId);

    /**
     * Activates PIN
     * Used for PIN management
     */
    @Modifying
    @Query("UPDATE Pin p SET p.active = true, p.failedAttempts = 0, p.lockedUntil = NULL WHERE p.id = :pinId")
    void activatePin(@Param("pinId") Long pinId);

    /**
     * Updates PIN version
     * Used for PIN rotation
     */
    @Modifying
    @Query("UPDATE Pin p SET p.version = :version WHERE p.id = :pinId")
    void updateVersion(@Param("pinId") Long pinId, @Param("version") Integer version);

    /**
     * Deletes expired PINs
     * Used for cleanup
     */
    @Modifying
    @Query("DELETE FROM Pin p WHERE p.expiresAt IS NOT NULL AND p.expiresAt < :now")
    void deleteExpiredPins(@Param("now") LocalDateTime now);

    /**
     * Deletes old PINs
     * Used for cleanup
     */
    @Modifying
    @Query("DELETE FROM Pin p WHERE p.createdAt < :cutoffDate")
    void deleteOldPins(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Soft deletes PIN
     * Used for PIN deletion
     */
    @Modifying
    @Query("UPDATE Pin p SET p.deleted = true, p.deletedAt = :deletedAt, p.deletedBy = :deletedBy, p.active = false WHERE p.id = :pinId")
    void softDeletePin(@Param("pinId") Long pinId, @Param("deletedAt") LocalDateTime deletedAt, @Param("deletedBy") String deletedBy);

    /**
     * Restores soft deleted PIN
     * Used for PIN restoration
     */
    @Modifying
    @Query("UPDATE Pin p SET p.deleted = false, p.deletedAt = NULL, p.deletedBy = NULL, p.active = true WHERE p.id = :pinId")
    void restorePin(@Param("pinId") Long pinId);

    /**
     * Finds PINs by multiple criteria
     * Used for advanced search
     */
    @Query("SELECT p FROM Pin p WHERE " +
           "(:user IS NULL OR p.user = :user) AND " +
           "(:active IS NULL OR p.active = :active) AND " +
           "(:temporary IS NULL OR p.temporary = :temporary) AND " +
           "(:purpose IS NULL OR p.purpose = :purpose) AND " +
           "(:deviceId IS NULL OR p.deviceId = :deviceId) AND " +
           "(:ipAddress IS NULL OR p.ipAddress = :ipAddress) AND " +
           "(:expired IS NULL OR " +
           "(:expired = true AND p.expiresAt IS NOT NULL AND p.expiresAt < :now) OR " +
           "(:expired = false AND (p.expiresAt IS NULL OR p.expiresAt >= :now))) AND " +
           "(:locked IS NULL OR " +
           "(:locked = true AND p.lockedUntil IS NOT NULL AND p.lockedUntil > :now) OR " +
           "(:locked = false AND (p.lockedUntil IS NULL OR p.lockedUntil <= :now)))")
    Page<Pin> findByCriteria(@Param("user") User user,
                             @Param("active") Boolean active,
                             @Param("temporary") Boolean temporary,
                             @Param("purpose") Pin.PinPurpose purpose,
                             @Param("deviceId") String deviceId,
                             @Param("ipAddress") String ipAddress,
                             @Param("expired") Boolean expired,
                             @Param("locked") Boolean locked,
                             @Param("now") LocalDateTime now,
                             Pageable pageable);

    /**
     * Finds PINs requiring attention
     * Used for security monitoring
     */
    @Query("SELECT p FROM Pin p WHERE " +
           "p.active = true AND " +
           "(p.expiresAt IS NULL OR p.expiresAt > :now) AND " +
           "(p.lockedUntil IS NULL OR p.lockedUntil <= :now) AND " +
           "(p.failedAttempts > 0 OR " +
           "p.lastUsedAt < :inactiveThreshold OR " +
           "p.createdAt < :oldThreshold)")
    List<Pin> findPinsRequiringAttention(@Param("now") LocalDateTime now,
                                         @Param("inactiveThreshold") LocalDateTime inactiveThreshold,
                                         @Param("oldThreshold") LocalDateTime oldThreshold);
}
