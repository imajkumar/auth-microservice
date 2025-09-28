package com.bellpatra.auth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

/**
 * Permission Entity - Represents granular permissions for authorization
 * 
 * Features:
 * - Fine-grained permission control
 * - Resource-based permissions
 * - Action-based permissions
 * - Audit fields for tracking
 * - Soft delete support
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "permissions",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "name")
       },
       indexes = {
           @Index(name = "idx_permission_name", columnList = "name"),
           @Index(name = "idx_permission_resource", columnList = "resource"),
           @Index(name = "idx_permission_action", columnList = "action")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    /**
     * Permission name - must be unique
     * Format: RESOURCE_ACTION (e.g., USER_CREATE, ORDER_READ, REPORT_DELETE)
     */
    @NotBlank(message = "Permission name is required")
    @Size(min = 3, max = 100, message = "Permission name must be between 3 and 100 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Permission name must be uppercase letters and underscores only")
    @Column(unique = true, nullable = false, length = 100)
    private String name;

    /**
     * Resource this permission applies to
     * Examples: USER, ORDER, REPORT, SETTINGS
     */
    @NotBlank(message = "Resource is required")
    @Size(max = 50, message = "Resource must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String resource;

    /**
     * Action this permission allows
     * Examples: CREATE, READ, UPDATE, DELETE, EXECUTE
     */
    @NotBlank(message = "Action is required")
    @Size(max = 50, message = "Action must not exceed 50 characters")
    @Column(nullable = false, length = 50)
    private String action;

    /**
     * Permission display name for UI
     */
    @NotBlank(message = "Display name is required")
    @Size(max = 100, message = "Display name must not exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String displayName;

    /**
     * Permission description
     */
    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(length = 500)
    private String description;

    /**
     * Permission category for grouping
     * Examples: USER_MANAGEMENT, ORDER_MANAGEMENT, SYSTEM_ADMIN
     */
    @Size(max = 50, message = "Category must not exceed 50 characters")
    @Column(length = 50)
    private String category;

    /**
     * Whether the permission is active
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Whether this is a system permission (cannot be deleted)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean systemPermission = false;

    /**
     * Roles that have this permission
     * Many-to-many relationship with Role entity
     */
    @ManyToMany(mappedBy = "permissions", fetch = FetchType.LAZY)
    private Set<Role> roles;

    /**
     * Audit fields - Creation timestamp
     */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Audit fields - Last update timestamp
     */
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * User who created this record
     */
    @Column(updatable = false)
    private String createdBy;

    /**
     * User who last updated this record
     */
    private String updatedBy;

    /**
     * Soft delete flag
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean deleted = false;

    /**
     * Soft delete timestamp
     */
    private LocalDateTime deletedAt;

    /**
     * User who deleted this record
     */
    private String deletedBy;

    // ===========================================
    // Business Logic Methods
    // ===========================================

    /**
     * Checks if the permission can be deleted
     */
    public boolean canBeDeleted() {
        return !systemPermission && (roles == null || roles.isEmpty());
    }

    /**
     * Soft delete the permission
     */
    public void softDelete(String deletedBy) {
        if (canBeDeleted()) {
            this.deleted = true;
            this.deletedAt = LocalDateTime.now();
            this.deletedBy = deletedBy;
            this.active = false;
        } else {
            throw new IllegalStateException("Cannot delete system permission or permission assigned to roles");
        }
    }

    /**
     * Restore soft deleted permission
     */
    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
        this.active = true;
    }

    /**
     * Deactivates the permission
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * Activates the permission
     */
    public void activate() {
        this.active = true;
    }

    /**
     * Checks if this permission matches the given resource and action
     */
    public boolean matches(String resource, String action) {
        return this.resource.equals(resource) && this.action.equals(action);
    }

    /**
     * Checks if this permission is for the given resource
     */
    public boolean isForResource(String resource) {
        return this.resource.equals(resource);
    }

    /**
     * Checks if this permission allows the given action
     */
    public boolean allowsAction(String action) {
        return this.action.equals(action);
    }

    /**
     * Predefined System Permissions
     */
    public static class SystemPermissions {
        
        // User Management Permissions
        public static final String USER_CREATE = "USER_CREATE";
        public static final String USER_READ = "USER_READ";
        public static final String USER_UPDATE = "USER_UPDATE";
        public static final String USER_DELETE = "USER_DELETE";
        public static final String USER_MANAGE_ROLES = "USER_MANAGE_ROLES";
        
        // Role Management Permissions
        public static final String ROLE_CREATE = "ROLE_CREATE";
        public static final String ROLE_READ = "ROLE_READ";
        public static final String ROLE_UPDATE = "ROLE_UPDATE";
        public static final String ROLE_DELETE = "ROLE_DELETE";
        
        // Permission Management Permissions
        public static final String PERMISSION_CREATE = "PERMISSION_CREATE";
        public static final String PERMISSION_READ = "PERMISSION_READ";
        public static final String PERMISSION_UPDATE = "PERMISSION_UPDATE";
        public static final String PERMISSION_DELETE = "PERMISSION_DELETE";
        
        // System Administration Permissions
        public static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";
        public static final String SYSTEM_CONFIG = "SYSTEM_CONFIG";
        public static final String SYSTEM_MONITOR = "SYSTEM_MONITOR";
        public static final String SYSTEM_BACKUP = "SYSTEM_BACKUP";
        
        // Authentication Permissions
        public static final String AUTH_MANAGE_SESSIONS = "AUTH_MANAGE_SESSIONS";
        public static final String AUTH_VIEW_LOGS = "AUTH_VIEW_LOGS";
        public static final String AUTH_RESET_PASSWORDS = "AUTH_RESET_PASSWORDS";
        
        // Audit Permissions
        public static final String AUDIT_READ = "AUDIT_READ";
        public static final String AUDIT_EXPORT = "AUDIT_EXPORT";
    }

    /**
     * Permission Categories
     */
    public static class Categories {
        public static final String USER_MANAGEMENT = "USER_MANAGEMENT";
        public static final String ROLE_MANAGEMENT = "ROLE_MANAGEMENT";
        public static final String PERMISSION_MANAGEMENT = "PERMISSION_MANAGEMENT";
        public static final String SYSTEM_ADMINISTRATION = "SYSTEM_ADMINISTRATION";
        public static final String AUTHENTICATION = "AUTHENTICATION";
        public static final String AUDIT = "AUDIT";
    }
}
