package com.bellpatra.auth.repository;

import com.bellpatra.auth.entity.AuditLog;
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
import java.util.UUID;

/**
 * AuditLog Repository
 * 
 * Provides data access methods for AuditLog entity
 * Includes custom queries for audit trail and security monitoring
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {

    /**
     * Finds audit logs by user
     * Used for user activity tracking
     */
    List<AuditLog> findByUser(User user);

    /**
     * Finds audit logs by user with pagination
     * Used for user activity tracking with pagination
     */
    Page<AuditLog> findByUser(User user, Pageable pageable);

    /**
     * Finds audit logs by event type
     * Used for event-specific analysis
     */
    List<AuditLog> findByEventType(AuditLog.EventType eventType);

    /**
     * Finds audit logs by event type with pagination
     * Used for event-specific analysis with pagination
     */
    Page<AuditLog> findByEventType(AuditLog.EventType eventType, Pageable pageable);

    /**
     * Finds audit logs by event category
     * Used for category-specific analysis
     */
    List<AuditLog> findByCategory(AuditLog.EventCategory category);

    /**
     * Finds audit logs by event category with pagination
     * Used for category-specific analysis with pagination
     */
    Page<AuditLog> findByCategory(AuditLog.EventCategory category, Pageable pageable);

    /**
     * Finds audit logs by status
     * Used for status-specific analysis
     */
    List<AuditLog> findByStatus(AuditLog.EventStatus status);

    /**
     * Finds audit logs by status with pagination
     * Used for status-specific analysis with pagination
     */
    Page<AuditLog> findByStatus(AuditLog.EventStatus status, Pageable pageable);

    /**
     * Finds audit logs by severity level
     * Used for security monitoring
     */
    List<AuditLog> findBySeverity(AuditLog.SeverityLevel severity);

    /**
     * Finds audit logs by severity level with pagination
     * Used for security monitoring with pagination
     */
    Page<AuditLog> findBySeverity(AuditLog.SeverityLevel severity, Pageable pageable);

    /**
     * Finds audit logs by IP address
     * Used for security monitoring
     */
    List<AuditLog> findByIpAddress(String ipAddress);

    /**
     * Finds audit logs by IP address with pagination
     * Used for security monitoring with pagination
     */
    Page<AuditLog> findByIpAddress(String ipAddress, Pageable pageable);

    /**
     * Finds audit logs by device ID
     * Used for device monitoring
     */
    List<AuditLog> findByDeviceId(String deviceId);

    /**
     * Finds audit logs by device ID with pagination
     * Used for device monitoring with pagination
     */
    Page<AuditLog> findByDeviceId(String deviceId, Pageable pageable);

    /**
     * Finds audit logs by session ID
     * Used for session monitoring
     */
    List<AuditLog> findBySessionId(String sessionId);

    /**
     * Finds audit logs by session ID with pagination
     * Used for session monitoring with pagination
     */
    Page<AuditLog> findBySessionId(String sessionId, Pageable pageable);

    /**
     * Finds audit logs by request ID
     * Used for request tracing
     */
    List<AuditLog> findByRequestId(String requestId);

    /**
     * Finds audit logs by request ID with pagination
     * Used for request tracing with pagination
     */
    Page<AuditLog> findByRequestId(String requestId, Pageable pageable);

    /**
     * Finds audit logs by resource
     * Used for resource monitoring
     */
    List<AuditLog> findByResource(String resource);

    /**
     * Finds audit logs by resource with pagination
     * Used for resource monitoring with pagination
     */
    Page<AuditLog> findByResource(String resource, Pageable pageable);

    /**
     * Finds audit logs by action
     * Used for action monitoring
     */
    List<AuditLog> findByAction(String action);

    /**
     * Finds audit logs by action with pagination
     * Used for action monitoring with pagination
     */
    Page<AuditLog> findByAction(String action, Pageable pageable);

    /**
     * Finds audit logs by timestamp range
     * Used for time-based analysis
     */
    List<AuditLog> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * Finds audit logs by timestamp range with pagination
     * Used for time-based analysis with pagination
     */
    Page<AuditLog> findByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * Finds audit logs by timestamp after
     * Used for recent activity analysis
     */
    List<AuditLog> findByTimestampAfter(LocalDateTime timestamp);

    /**
     * Finds audit logs by timestamp after with pagination
     * Used for recent activity analysis with pagination
     */
    Page<AuditLog> findByTimestampAfter(LocalDateTime timestamp, Pageable pageable);

    /**
     * Finds audit logs by timestamp before
     * Used for historical analysis
     */
    List<AuditLog> findByTimestampBefore(LocalDateTime timestamp);

    /**
     * Finds audit logs by timestamp before with pagination
     * Used for historical analysis with pagination
     */
    Page<AuditLog> findByTimestampBefore(LocalDateTime timestamp, Pageable pageable);

    /**
     * Finds audit logs requiring attention
     * Used for security monitoring
     */
    List<AuditLog> findByRequiresAttention(Boolean requiresAttention);

    /**
     * Finds audit logs requiring attention with pagination
     * Used for security monitoring with pagination
     */
    Page<AuditLog> findByRequiresAttention(Boolean requiresAttention, Pageable pageable);

    /**
     * Finds reviewed audit logs
     * Used for audit management
     */
    List<AuditLog> findByReviewed(Boolean reviewed);

    /**
     * Finds reviewed audit logs with pagination
     * Used for audit management with pagination
     */
    Page<AuditLog> findByReviewed(Boolean reviewed, Pageable pageable);

    /**
     * Finds audit logs by reviewed by
     * Used for audit management
     */
    List<AuditLog> findByReviewedBy(String reviewedBy);

    /**
     * Finds audit logs by reviewed by with pagination
     * Used for audit management with pagination
     */
    Page<AuditLog> findByReviewedBy(String reviewedBy, Pageable pageable);

    /**
     * Finds audit logs by review date range
     * Used for audit management
     */
    List<AuditLog> findByReviewedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * Finds audit logs by review date range with pagination
     * Used for audit management with pagination
     */
    Page<AuditLog> findByReviewedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * Finds security events
     * Used for security monitoring
     */
    @Query("SELECT al FROM AuditLog al WHERE al.category = 'SECURITY' OR al.severity IN ('HIGH', 'CRITICAL') OR al.requiresAttention = true")
    List<AuditLog> findSecurityEvents();

    /**
     * Finds security events with pagination
     * Used for security monitoring with pagination
     */
    @Query("SELECT al FROM AuditLog al WHERE al.category = 'SECURITY' OR al.severity IN ('HIGH', 'CRITICAL') OR al.requiresAttention = true")
    Page<AuditLog> findSecurityEvents(Pageable pageable);

    /**
     * Finds failed events
     * Used for error monitoring
     */
    @Query("SELECT al FROM AuditLog al WHERE al.status IN ('FAILURE', 'ERROR')")
    List<AuditLog> findFailedEvents();

    /**
     * Finds failed events with pagination
     * Used for error monitoring with pagination
     */
    @Query("SELECT al FROM AuditLog al WHERE al.status IN ('FAILURE', 'ERROR')")
    Page<AuditLog> findFailedEvents(Pageable pageable);

    /**
     * Finds events by search term
     * Used for search functionality
     */
    @Query("SELECT al FROM AuditLog al WHERE " +
           "LOWER(al.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.details) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.errorMessage) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.resource) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.action) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<AuditLog> findBySearchTerm(@Param("searchTerm") String searchTerm);

    /**
     * Finds events by search term with pagination
     * Used for search functionality with pagination
     */
    @Query("SELECT al FROM AuditLog al WHERE " +
           "LOWER(al.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.details) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.errorMessage) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.resource) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.action) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<AuditLog> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Counts audit logs by event type
     * Used for statistics
     */
    Long countByEventType(AuditLog.EventType eventType);

    /**
     * Counts audit logs by event category
     * Used for statistics
     */
    Long countByCategory(AuditLog.EventCategory category);

    /**
     * Counts audit logs by status
     * Used for statistics
     */
    Long countByStatus(AuditLog.EventStatus status);

    /**
     * Counts audit logs by severity level
     * Used for statistics
     */
    Long countBySeverity(AuditLog.SeverityLevel severity);

    /**
     * Counts audit logs by user
     * Used for user statistics
     */
    Long countByUser(User user);

    /**
     * Counts audit logs by IP address
     * Used for security statistics
     */
    Long countByIpAddress(String ipAddress);

    /**
     * Counts audit logs by device ID
     * Used for device statistics
     */
    Long countByDeviceId(String deviceId);

    /**
     * Counts audit logs in time range
     * Used for time-based statistics
     */
    Long countByTimestampBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * Counts security events
     * Used for security statistics
     */
    @Query("SELECT COUNT(al) FROM AuditLog al WHERE al.category = 'SECURITY' OR al.severity IN ('HIGH', 'CRITICAL') OR al.requiresAttention = true")
    Long countSecurityEvents();

    /**
     * Counts failed events
     * Used for error statistics
     */
    @Query("SELECT COUNT(al) FROM AuditLog al WHERE al.status IN ('FAILURE', 'ERROR')")
    Long countFailedEvents();

    /**
     * Counts events requiring attention
     * Used for security statistics
     */
    Long countByRequiresAttention(Boolean requiresAttention);

    /**
     * Counts reviewed events
     * Used for audit statistics
     */
    Long countByReviewed(Boolean reviewed);

    /**
     * Updates audit log review status
     * Used for audit management
     */
    @Modifying
    @Query("UPDATE AuditLog al SET al.reviewed = :reviewed, al.reviewedBy = :reviewedBy, al.reviewedAt = :reviewedAt, al.reviewNotes = :reviewNotes WHERE al.id = :auditLogId")
    void updateReviewStatus(@Param("auditLogId") Long auditLogId, 
                           @Param("reviewed") Boolean reviewed, 
                           @Param("reviewedBy") String reviewedBy, 
                           @Param("reviewedAt") LocalDateTime reviewedAt, 
                           @Param("reviewNotes") String reviewNotes);

    /**
     * Marks events as requiring attention
     * Used for security management
     */
    @Modifying
    @Query("UPDATE AuditLog al SET al.requiresAttention = true WHERE al.id = :auditLogId")
    void markAsRequiringAttention(@Param("auditLogId") Long auditLogId);

    /**
     * Marks events as not requiring attention
     * Used for security management
     */
    @Modifying
    @Query("UPDATE AuditLog al SET al.requiresAttention = false WHERE al.id = :auditLogId")
    void markAsNotRequiringAttention(@Param("auditLogId") Long auditLogId);

    /**
     * Deletes old audit logs
     * Used for cleanup
     */
    @Modifying
    @Query("DELETE FROM AuditLog al WHERE al.timestamp < :cutoffDate")
    void deleteOldAuditLogs(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * Finds audit logs by multiple criteria
     * Used for advanced search
     */
    @Query("SELECT al FROM AuditLog al WHERE " +
           "(:user IS NULL OR al.user = :user) AND " +
           "(:eventType IS NULL OR al.eventType = :eventType) AND " +
           "(:category IS NULL OR al.category = :category) AND " +
           "(:status IS NULL OR al.status = :status) AND " +
           "(:severity IS NULL OR al.severity = :severity) AND " +
           "(:ipAddress IS NULL OR al.ipAddress = :ipAddress) AND " +
           "(:deviceId IS NULL OR al.deviceId = :deviceId) AND " +
           "(:requiresAttention IS NULL OR al.requiresAttention = :requiresAttention) AND " +
           "(:reviewed IS NULL OR al.reviewed = :reviewed) AND " +
           "(:startTime IS NULL OR al.timestamp >= :startTime) AND " +
           "(:endTime IS NULL OR al.timestamp <= :endTime) AND " +
           "(:searchTerm IS NULL OR " +
           "LOWER(al.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.details) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.errorMessage) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.resource) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(al.action) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<AuditLog> findByCriteria(@Param("user") User user,
                                  @Param("eventType") AuditLog.EventType eventType,
                                  @Param("category") AuditLog.EventCategory category,
                                  @Param("status") AuditLog.EventStatus status,
                                  @Param("severity") AuditLog.SeverityLevel severity,
                                  @Param("ipAddress") String ipAddress,
                                  @Param("deviceId") String deviceId,
                                  @Param("requiresAttention") Boolean requiresAttention,
                                  @Param("reviewed") Boolean reviewed,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime,
                                  @Param("searchTerm") String searchTerm,
                                  Pageable pageable);

    /**
     * Finds recent events for a user
     * Used for user activity monitoring
     */
    @Query("SELECT al FROM AuditLog al WHERE al.user = :user AND al.timestamp >= :since ORDER BY al.timestamp DESC")
    List<AuditLog> findRecentEventsForUser(@Param("user") User user, @Param("since") LocalDateTime since);

    /**
     * Finds events by IP address in time range
     * Used for security monitoring
     */
    @Query("SELECT al FROM AuditLog al WHERE al.ipAddress = :ipAddress AND al.timestamp BETWEEN :startTime AND :endTime ORDER BY al.timestamp DESC")
    List<AuditLog> findByIpAddressInTimeRange(@Param("ipAddress") String ipAddress, 
                                              @Param("startTime") LocalDateTime startTime, 
                                              @Param("endTime") LocalDateTime endTime);

    /**
     * Finds events by device ID in time range
     * Used for device monitoring
     */
    @Query("SELECT al FROM AuditLog al WHERE al.deviceId = :deviceId AND al.timestamp BETWEEN :startTime AND :endTime ORDER BY al.timestamp DESC")
    List<AuditLog> findByDeviceIdInTimeRange(@Param("deviceId") String deviceId, 
                                             @Param("startTime") LocalDateTime startTime, 
                                             @Param("endTime") LocalDateTime endTime);
}
