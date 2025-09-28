package com.bellpatra.auth.repository;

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
 * User Repository
 * 
 * Provides data access methods for User entity
 * Includes custom queries for authentication and user management
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    /**
     * Finds user by username
     * Used for username-based authentication
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds user by email
     * Used for email-based authentication
     */
    Optional<User> findByEmail(String email);

    /**
     * Finds user by phone
     * Used for phone-based authentication
     */
    Optional<User> findByPhone(String phone);

    /**
     * Finds user by Google ID
     * Used for OAuth2 authentication
     */
    Optional<User> findByGoogleId(String googleId);

    /**
     * Finds user by LDAP DN
     * Used for LDAP authentication
     */
    Optional<User> findByLdapDn(String ldapDn);

    /**
     * Finds user by email verification token
     * Used for email verification process
     */
    Optional<User> findByEmailVerificationToken(String token);

    /**
     * Finds user by password reset token
     * Used for password reset process
     */
    Optional<User> findByPasswordResetToken(String token);

    /**
     * Finds user by username or email
     * Used for flexible login
     */
    @Query("SELECT u FROM User u WHERE u.username = :identifier OR u.email = :identifier")
    Optional<User> findByUsernameOrEmail(@Param("identifier") String identifier);

    /**
     * Finds user by username, email, or phone
     * Used for flexible login
     */
    @Query("SELECT u FROM User u WHERE u.username = :identifier OR u.email = :identifier OR u.phone = :identifier")
    Optional<User> findByUsernameOrEmailOrPhone(@Param("identifier") String identifier);

    /**
     * Finds users by status
     * Used for user management
     */
    List<User> findByStatus(User.UserStatus status);

    /**
     * Finds users by status with pagination
     * Used for user management with pagination
     */
    Page<User> findByStatus(User.UserStatus status, Pageable pageable);

    /**
     * Finds users by role
     * Used for role-based queries
     */
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    List<User> findByRoleName(@Param("roleName") String roleName);

    /**
     * Finds users by role with pagination
     * Used for role-based queries with pagination
     */
    @Query("SELECT u FROM User u JOIN u.roles r WHERE r.name = :roleName")
    Page<User> findByRoleName(@Param("roleName") String roleName, Pageable pageable);

    /**
     * Finds users by email verification status
     * Used for email verification management
     */
    List<User> findByEmailVerified(Boolean emailVerified);

    /**
     * Finds users by remember me status
     * Used for session management
     */
    List<User> findByRememberMe(Boolean rememberMe);

    /**
     * Finds users created after a specific date
     * Used for analytics and reporting
     */
    List<User> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Finds users created between two dates
     * Used for analytics and reporting
     */
    List<User> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Finds users by last login date
     * Used for user activity tracking
     */
    List<User> findByLastLoginAtAfter(LocalDateTime date);

    /**
     * Finds users who haven't logged in for a specific period
     * Used for inactive user management
     */
    List<User> findByLastLoginAtBefore(LocalDateTime date);

    /**
     * Finds users with failed login attempts
     * Used for security monitoring
     */
    List<User> findByFailedLoginAttemptsGreaterThan(Integer attempts);

    /**
     * Finds users with locked accounts
     * Used for account management
     */
    @Query("SELECT u FROM User u WHERE u.status = 'LOCKED' OR (u.lockedUntil IS NOT NULL AND u.lockedUntil > :now)")
    List<User> findLockedUsers(@Param("now") LocalDateTime now);

    /**
     * Finds users by search term
     * Used for user search functionality
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.phone) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<User> findBySearchTerm(@Param("searchTerm") String searchTerm);

    /**
     * Finds users by search term with pagination
     * Used for user search functionality with pagination
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.phone) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<User> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Counts users by status
     * Used for statistics
     */
    Long countByStatus(User.UserStatus status);

    /**
     * Counts users by email verification status
     * Used for statistics
     */
    Long countByEmailVerified(Boolean emailVerified);

    /**
     * Counts users created in a specific period
     * Used for analytics
     */
    Long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Checks if username exists
     * Used for validation
     */
    boolean existsByUsername(String username);

    /**
     * Checks if email exists
     * Used for validation
     */
    boolean existsByEmail(String email);

    /**
     * Checks if phone exists
     * Used for validation
     */
    boolean existsByPhone(String phone);

    /**
     * Checks if Google ID exists
     * Used for OAuth2 validation
     */
    boolean existsByGoogleId(String googleId);

    /**
     * Checks if email verification token exists
     * Used for email verification validation
     */
    boolean existsByEmailVerificationToken(String token);

    /**
     * Checks if password reset token exists
     * Used for password reset validation
     */
    boolean existsByPasswordResetToken(String token);

    /**
     * Updates user's last login time
     * Used for login tracking
     */
    @Modifying
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime WHERE u.id = :userId")
    void updateLastLoginTime(@Param("userId") UUID userId, @Param("loginTime") LocalDateTime loginTime);

    /**
     * Updates user's failed login attempts
     * Used for security tracking
     */
    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = :attempts WHERE u.id = :userId")
    void updateFailedLoginAttempts(@Param("userId") UUID userId, @Param("attempts") Integer attempts);

    /**
     * Resets user's failed login attempts
     * Used for security management
     */
    @Modifying
    @Query("UPDATE User u SET u.failedLoginAttempts = 0, u.lockedUntil = NULL WHERE u.id = :userId")
    void resetFailedLoginAttempts(@Param("userId") UUID userId);

    /**
     * Locks user account
     * Used for security management
     */
    @Modifying
    @Query("UPDATE User u SET u.status = 'LOCKED', u.lockedUntil = :lockedUntil WHERE u.id = :userId")
    void lockUserAccount(@Param("userId") UUID userId, @Param("lockedUntil") LocalDateTime lockedUntil);

    /**
     * Unlocks user account
     * Used for security management
     */
    @Modifying
    @Query("UPDATE User u SET u.status = 'ACTIVE', u.lockedUntil = NULL, u.failedLoginAttempts = 0 WHERE u.id = :userId")
    void unlockUserAccount(@Param("userId") UUID userId);

    /**
     * Updates user's email verification status
     * Used for email verification process
     */
    @Modifying
    @Query("UPDATE User u SET u.emailVerified = :verified, u.emailVerificationToken = NULL, u.emailVerificationExpiry = NULL WHERE u.id = :userId")
    void updateEmailVerificationStatus(@Param("userId") UUID userId, @Param("verified") Boolean verified);

    /**
     * Updates user's password
     * Used for password change
     */
    @Modifying
    @Query("UPDATE User u SET u.password = :password WHERE u.id = :userId")
    void updatePassword(@Param("userId") UUID userId, @Param("password") String password);

    /**
     * Soft deletes user
     * Used for user deletion
     */
    @Modifying
    @Query("UPDATE User u SET u.deleted = true, u.deletedAt = :deletedAt, u.deletedBy = :deletedBy, u.status = 'INACTIVE' WHERE u.id = :userId")
    void softDeleteUser(@Param("userId") UUID userId, @Param("deletedAt") LocalDateTime deletedAt, @Param("deletedBy") String deletedBy);

    /**
     * Restores soft deleted user
     * Used for user restoration
     */
    @Modifying
    @Query("UPDATE User u SET u.deleted = false, u.deletedAt = NULL, u.deletedBy = NULL, u.status = 'ACTIVE' WHERE u.id = :userId")
    void restoreUser(@Param("userId") UUID userId);

    /**
     * Finds active users (not deleted and active status)
     * Used for general queries
     */
    @Query("SELECT u FROM User u WHERE u.deleted = false AND u.status = 'ACTIVE'")
    List<User> findActiveUsers();

    /**
     * Finds active users with pagination
     * Used for general queries with pagination
     */
    @Query("SELECT u FROM User u WHERE u.deleted = false AND u.status = 'ACTIVE'")
    Page<User> findActiveUsers(Pageable pageable);

    /**
     * Finds users by multiple criteria
     * Used for advanced search
     */
    @Query("SELECT u FROM User u WHERE " +
           "(:status IS NULL OR u.status = :status) AND " +
           "(:emailVerified IS NULL OR u.emailVerified = :emailVerified) AND " +
           "(:rememberMe IS NULL OR u.rememberMe = :rememberMe) AND " +
           "(:searchTerm IS NULL OR " +
           "LOWER(u.username) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<User> findByCriteria(@Param("status") User.UserStatus status,
                              @Param("emailVerified") Boolean emailVerified,
                              @Param("rememberMe") Boolean rememberMe,
                              @Param("searchTerm") String searchTerm,
                              Pageable pageable);
}
