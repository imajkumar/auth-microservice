package com.bellpatra.auth.repository;

import com.bellpatra.auth.entity.Permission;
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
 * Permission Repository
 * 
 * Provides data access methods for Permission entity
 * Includes custom queries for permission management and authorization
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    /**
     * Finds permission by name
     * Used for permission-based authentication
     */
    Optional<Permission> findByName(String name);

    /**
     * Finds permissions by resource
     * Used for resource-based permission management
     */
    List<Permission> findByResource(String resource);

    /**
     * Finds permissions by resource with pagination
     * Used for resource-based permission management with pagination
     */
    Page<Permission> findByResource(String resource, Pageable pageable);

    /**
     * Finds permissions by action
     * Used for action-based permission management
     */
    List<Permission> findByAction(String action);

    /**
     * Finds permissions by action with pagination
     * Used for action-based permission management with pagination
     */
    Page<Permission> findByAction(String action, Pageable pageable);

    /**
     * Finds permissions by resource and action
     * Used for specific permission management
     */
    Optional<Permission> findByResourceAndAction(String resource, String action);

    /**
     * Finds permissions by category
     * Used for permission categorization
     */
    List<Permission> findByCategory(String category);

    /**
     * Finds permissions by category with pagination
     * Used for permission categorization with pagination
     */
    Page<Permission> findByCategory(String category, Pageable pageable);

    /**
     * Finds permissions by active status
     * Used for active permission management
     */
    List<Permission> findByActive(Boolean active);

    /**
     * Finds permissions by active status with pagination
     * Used for active permission management with pagination
     */
    Page<Permission> findByActive(Boolean active, Pageable pageable);

    /**
     * Finds permissions by system permission status
     * Used for system permission management
     */
    List<Permission> findBySystemPermission(Boolean systemPermission);

    /**
     * Finds permissions by search term
     * Used for permission search functionality
     */
    @Query("SELECT p FROM Permission p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.displayName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.resource) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.action) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Permission> findBySearchTerm(@Param("searchTerm") String searchTerm);

    /**
     * Finds permissions by search term with pagination
     * Used for permission search functionality with pagination
     */
    @Query("SELECT p FROM Permission p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.displayName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.resource) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.action) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Permission> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Finds permissions by creation date
     * Used for permission analysis
     */
    List<Permission> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Finds permissions by creation date with pagination
     * Used for permission analysis with pagination
     */
    Page<Permission> findByCreatedAtAfter(LocalDateTime date, Pageable pageable);

    /**
     * Finds permissions by creation date range
     * Used for permission analysis
     */
    List<Permission> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Finds permissions by role
     * Used for role-based permission queries
     */
    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.id = :roleId")
    List<Permission> findByRoleId(@Param("roleId") Long roleId);

    /**
     * Finds permissions by role with pagination
     * Used for role-based permission queries with pagination
     */
    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.id = :roleId")
    Page<Permission> findByRoleId(@Param("roleId") Long roleId, Pageable pageable);

    /**
     * Finds permissions by role name
     * Used for role-based permission queries
     */
    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.name = :roleName")
    List<Permission> findByRoleName(@Param("roleName") String roleName);

    /**
     * Finds permissions by role name with pagination
     * Used for role-based permission queries with pagination
     */
    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.name = :roleName")
    Page<Permission> findByRoleName(@Param("roleName") String roleName, Pageable pageable);

    /**
     * Finds permissions not assigned to any role
     * Used for permission management
     */
    @Query("SELECT p FROM Permission p WHERE p.roles IS EMPTY")
    List<Permission> findUnassignedPermissions();

    /**
     * Finds permissions not assigned to any role with pagination
     * Used for permission management with pagination
     */
    @Query("SELECT p FROM Permission p WHERE p.roles IS EMPTY")
    Page<Permission> findUnassignedPermissions(Pageable pageable);

    /**
     * Counts permissions by resource
     * Used for statistics
     */
    Long countByResource(String resource);

    /**
     * Counts permissions by action
     * Used for statistics
     */
    Long countByAction(String action);

    /**
     * Counts permissions by category
     * Used for statistics
     */
    Long countByCategory(String category);

    /**
     * Counts permissions by active status
     * Used for statistics
     */
    Long countByActive(Boolean active);

    /**
     * Counts permissions by system permission status
     * Used for statistics
     */
    Long countBySystemPermission(Boolean systemPermission);

    /**
     * Counts permissions created in a specific period
     * Used for analytics
     */
    Long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Counts permissions by role
     * Used for role statistics
     */
    @Query("SELECT COUNT(p) FROM Permission p JOIN p.roles r WHERE r.id = :roleId")
    Long countByRoleId(@Param("roleId") Long roleId);

    /**
     * Counts unassigned permissions
     * Used for permission management statistics
     */
    @Query("SELECT COUNT(p) FROM Permission p WHERE p.roles IS EMPTY")
    Long countUnassignedPermissions();

    /**
     * Checks if permission name exists
     * Used for validation
     */
    boolean existsByName(String name);

    /**
     * Checks if permission exists by name and different ID
     * Used for update validation
     */
    boolean existsByNameAndIdNot(String name, Long id);

    /**
     * Checks if permission exists by resource and action
     * Used for validation
     */
    boolean existsByResourceAndAction(String resource, String action);

    /**
     * Checks if permission exists by resource and action and different ID
     * Used for update validation
     */
    boolean existsByResourceAndActionAndIdNot(String resource, String action, Long id);

    /**
     * Checks if permission has roles
     * Used for deletion validation
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Role r JOIN r.permissions p WHERE p.id = :permissionId")
    boolean hasRoles(@Param("permissionId") Long permissionId);

    /**
     * Updates permission's active status
     * Used for permission management
     */
    @Modifying
    @Query("UPDATE Permission p SET p.active = :active WHERE p.id = :permissionId")
    void updateActiveStatus(@Param("permissionId") Long permissionId, @Param("active") Boolean active);

    /**
     * Updates permission's category
     * Used for permission management
     */
    @Modifying
    @Query("UPDATE Permission p SET p.category = :category WHERE p.id = :permissionId")
    void updateCategory(@Param("permissionId") Long permissionId, @Param("category") String category);

    /**
     * Soft deletes permission
     * Used for permission deletion
     */
    @Modifying
    @Query("UPDATE Permission p SET p.deleted = true, p.deletedAt = :deletedAt, p.deletedBy = :deletedBy, p.active = false WHERE p.id = :permissionId")
    void softDeletePermission(@Param("permissionId") Long permissionId, @Param("deletedAt") LocalDateTime deletedAt, @Param("deletedBy") String deletedBy);

    /**
     * Restores soft deleted permission
     * Used for permission restoration
     */
    @Modifying
    @Query("UPDATE Permission p SET p.deleted = false, p.deletedAt = NULL, p.deletedBy = NULL, p.active = true WHERE p.id = :permissionId")
    void restorePermission(@Param("permissionId") Long permissionId);

    /**
     * Finds permissions by multiple criteria
     * Used for advanced search
     */
    @Query("SELECT p FROM Permission p WHERE " +
           "(:active IS NULL OR p.active = :active) AND " +
           "(:systemPermission IS NULL OR p.systemPermission = :systemPermission) AND " +
           "(:resource IS NULL OR p.resource = :resource) AND " +
           "(:action IS NULL OR p.action = :action) AND " +
           "(:category IS NULL OR p.category = :category) AND " +
           "(:searchTerm IS NULL OR " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.displayName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.resource) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.action) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Permission> findByCriteria(@Param("active") Boolean active,
                                    @Param("systemPermission") Boolean systemPermission,
                                    @Param("resource") String resource,
                                    @Param("action") String action,
                                    @Param("category") String category,
                                    @Param("searchTerm") String searchTerm,
                                    Pageable pageable);

    /**
     * Finds permissions requiring attention
     * Used for permission management monitoring
     */
    @Query("SELECT p FROM Permission p WHERE " +
           "p.active = true AND " +
           "p.deleted = false AND " +
           "p.roles IS EMPTY")
    List<Permission> findPermissionsRequiringAttention();

    /**
     * Finds permissions by resource pattern
     * Used for resource-based queries
     */
    @Query("SELECT p FROM Permission p WHERE p.resource LIKE :pattern")
    List<Permission> findByResourcePattern(@Param("pattern") String pattern);

    /**
     * Finds permissions by action pattern
     * Used for action-based queries
     */
    @Query("SELECT p FROM Permission p WHERE p.action LIKE :pattern")
    List<Permission> findByActionPattern(@Param("pattern") String pattern);

    /**
     * Finds all unique resources
     * Used for resource management
     */
    @Query("SELECT DISTINCT p.resource FROM Permission p WHERE p.active = true ORDER BY p.resource")
    List<String> findAllUniqueResources();

    /**
     * Finds all unique actions
     * Used for action management
     */
    @Query("SELECT DISTINCT p.action FROM Permission p WHERE p.active = true ORDER BY p.action")
    List<String> findAllUniqueActions();

    /**
     * Finds all unique categories
     * Used for category management
     */
    @Query("SELECT DISTINCT p.category FROM Permission p WHERE p.active = true AND p.category IS NOT NULL ORDER BY p.category")
    List<String> findAllUniqueCategories();
}
