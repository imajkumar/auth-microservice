package com.bellpatra.auth.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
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
 * Role Entity - Represents user roles for authorization
 * 
 * Features:
 * - Role-based access control (RBAC)
 * - Hierarchical role structure
 * - Permission management
 * - Audit fields for tracking
 * - Soft delete support
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Entity
@Table(name = "roles",
       uniqueConstraints = {
           @UniqueConstraint(columnNames = "name")
       },
       indexes = {
           @Index(name = "idx_role_name", columnList = "name"),
           @Index(name = "idx_role_status", columnList = "active")
       })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(columnDefinition = "uuid")
    private UUID id;

    /**
     * Role name - must be unique
     * Examples: ADMIN, USER, MANAGER, VIEWER
     */
    @NotBlank(message = "Role name is required")
    @Size(min = 2, max = 50, message = "Role name must be between 2 and 50 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Role name must be uppercase letters and underscores only")
    @Column(unique = true, nullable = false, length = 50)
    private String name;

    /**
     * Role display name for UI
     */
    @NotBlank(message = "Display name is required")
    @Size(max = 100, message = "Display name must not exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String displayName;

    /**
     * Role description
     */
    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(length = 500)
    private String description;

    /**
     * Role priority for hierarchical access
     * Higher number = higher priority
     */
    @Column(nullable = false)
    @Builder.Default
    private Integer priority = 0;

    /**
     * Whether the role is active
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Whether this is a system role (cannot be deleted)
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean systemRole = false;

    /**
     * Users assigned to this role
     * Many-to-many relationship with User entity
     */
    @ManyToMany(mappedBy = "roles", fetch = FetchType.LAZY)
    private Set<User> users;

    /**
     * Permissions associated with this role
     * Many-to-many relationship with Permission entity
     */
    @ManyToMany(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    private Set<Permission> permissions;

    /**
     * Parent role for hierarchical structure
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_role_id")
    private Role parentRole;

    /**
     * Child roles
     */
    @OneToMany(mappedBy = "parentRole", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<Role> childRoles;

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
     * Checks if the role has a specific permission
     */
    public boolean hasPermission(String permissionName) {
        return permissions.stream()
                .anyMatch(permission -> permission.getName().equals(permissionName));
    }

    /**
     * Checks if the role has any of the specified permissions
     */
    public boolean hasAnyPermission(String... permissionNames) {
        return permissions.stream()
                .anyMatch(permission -> 
                    java.util.Arrays.asList(permissionNames).contains(permission.getName()));
    }

    /**
     * Checks if the role has all of the specified permissions
     */
    public boolean hasAllPermissions(String... permissionNames) {
        return java.util.Arrays.asList(permissionNames).stream()
                .allMatch(permissionName -> hasPermission(permissionName));
    }

    /**
     * Checks if this role is a child of the specified role
     */
    public boolean isChildOf(Role parentRole) {
        Role current = this.parentRole;
        while (current != null) {
            if (current.equals(parentRole)) {
                return true;
            }
            current = current.parentRole;
        }
        return false;
    }

    /**
     * Checks if this role is a parent of the specified role
     */
    public boolean isParentOf(Role childRole) {
        return childRoles.contains(childRole) || 
               childRoles.stream().anyMatch(child -> child.isParentOf(childRole));
    }

    /**
     * Gets the role hierarchy level
     */
    public int getHierarchyLevel() {
        int level = 0;
        Role current = this.parentRole;
        while (current != null) {
            level++;
            current = current.parentRole;
        }
        return level;
    }

    /**
     * Checks if the role can be deleted
     */
    public boolean canBeDeleted() {
        return !systemRole && (users == null || users.isEmpty());
    }

    /**
     * Soft delete the role
     */
    public void softDelete(String deletedBy) {
        if (canBeDeleted()) {
            this.deleted = true;
            this.deletedAt = LocalDateTime.now();
            this.deletedBy = deletedBy;
            this.active = false;
        } else {
            throw new IllegalStateException("Cannot delete system role or role with assigned users");
        }
    }

    /**
     * Restore soft deleted role
     */
    public void restore() {
        this.deleted = false;
        this.deletedAt = null;
        this.deletedBy = null;
        this.active = true;
    }

    /**
     * Deactivates the role
     */
    public void deactivate() {
        this.active = false;
    }

    /**
     * Activates the role
     */
    public void activate() {
        this.active = true;
    }

    /**
     * Predefined System Roles
     */
    public static class SystemRoles {
        public static final String SUPER_ADMIN = "SUPER_ADMIN";
        public static final String ADMIN = "ADMIN";
        public static final String MANAGER = "MANAGER";
        public static final String USER = "USER";
        public static final String VIEWER = "VIEWER";
        public static final String GUEST = "GUEST";
    }
}
