package com.bellpatra.auth.repository;

import com.bellpatra.auth.entity.Role;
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
 * Role Repository
 * 
 * Provides data access methods for Role entity
 * Includes custom queries for role management and authorization
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    /**
     * Finds role by name
     * Used for role-based authentication
     */
    Optional<Role> findByName(String name);

    /**
     * Finds roles by active status
     * Used for active role management
     */
    List<Role> findByActive(Boolean active);

    /**
     * Finds roles by active status with pagination
     * Used for active role management with pagination
     */
    Page<Role> findByActive(Boolean active, Pageable pageable);

    /**
     * Finds roles by system role status
     * Used for system role management
     */
    List<Role> findBySystemRole(Boolean systemRole);

    /**
     * Finds roles by priority
     * Used for hierarchical role management
     */
    List<Role> findByPriority(Integer priority);

    /**
     * Finds roles by priority range
     * Used for hierarchical role management
     */
    List<Role> findByPriorityBetween(Integer minPriority, Integer maxPriority);

    /**
     * Finds roles by category
     * Used for role categorization
     */
    List<Role> findByCategory(String category);

    /**
     * Finds roles by parent role
     * Used for hierarchical role management
     */
    List<Role> findByParentRole(Role parentRole);

    /**
     * Finds roles by parent role and active status
     * Used for hierarchical role management
     */
    List<Role> findByParentRoleAndActive(Role parentRole, Boolean active);

    /**
     * Finds root roles (no parent)
     * Used for hierarchical role management
     */
    @Query("SELECT r FROM Role r WHERE r.parentRole IS NULL")
    List<Role> findRootRoles();

    /**
     * Finds root roles with pagination
     * Used for hierarchical role management with pagination
     */
    @Query("SELECT r FROM Role r WHERE r.parentRole IS NULL")
    Page<Role> findRootRoles(Pageable pageable);

    /**
     * Finds child roles
     * Used for hierarchical role management
     */
    @Query("SELECT r FROM Role r WHERE r.parentRole = :parentRole")
    List<Role> findChildRoles(@Param("parentRole") Role parentRole);

    /**
     * Finds child roles with pagination
     * Used for hierarchical role management with pagination
     */
    @Query("SELECT r FROM Role r WHERE r.parentRole = :parentRole")
    Page<Role> findChildRoles(@Param("parentRole") Role parentRole, Pageable pageable);

    /**
     * Finds roles by search term
     * Used for role search functionality
     */
    @Query("SELECT r FROM Role r WHERE " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.displayName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Role> findBySearchTerm(@Param("searchTerm") String searchTerm);

    /**
     * Finds roles by search term with pagination
     * Used for role search functionality with pagination
     */
    @Query("SELECT r FROM Role r WHERE " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.displayName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Role> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Finds roles by creation date
     * Used for role analysis
     */
    List<Role> findByCreatedAtAfter(LocalDateTime date);

    /**
     * Finds roles by creation date with pagination
     * Used for role analysis with pagination
     */
    Page<Role> findByCreatedAtAfter(LocalDateTime date, Pageable pageable);

    /**
     * Finds roles by creation date range
     * Used for role analysis
     */
    List<Role> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Counts roles by active status
     * Used for statistics
     */
    Long countByActive(Boolean active);

    /**
     * Counts roles by system role status
     * Used for statistics
     */
    Long countBySystemRole(Boolean systemRole);

    /**
     * Counts roles by category
     * Used for statistics
     */
    Long countByCategory(String category);

    /**
     * Counts roles by parent role
     * Used for hierarchical statistics
     */
    Long countByParentRole(Role parentRole);

    /**
     * Counts roles created in a specific period
     * Used for analytics
     */
    Long countByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Checks if role name exists
     * Used for validation
     */
    boolean existsByName(String name);

    /**
     * Checks if role exists by name and different ID
     * Used for update validation
     */
    boolean existsByNameAndIdNot(String name, Long id);

    /**
     * Checks if role has users
     * Used for deletion validation
     */
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u JOIN u.roles r WHERE r.id = :roleId")
    boolean hasUsers(@Param("roleId") Long roleId);

    /**
     * Checks if role has child roles
     * Used for deletion validation
     */
    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM Role r WHERE r.parentRole.id = :roleId")
    boolean hasChildRoles(@Param("roleId") Long roleId);

    /**
     * Updates role's active status
     * Used for role management
     */
    @Modifying
    @Query("UPDATE Role r SET r.active = :active WHERE r.id = :roleId")
    void updateActiveStatus(@Param("roleId") Long roleId, @Param("active") Boolean active);

    /**
     * Updates role's priority
     * Used for hierarchical management
     */
    @Modifying
    @Query("UPDATE Role r SET r.priority = :priority WHERE r.id = :roleId")
    void updatePriority(@Param("roleId") Long roleId, @Param("priority") Integer priority);

    /**
     * Updates role's parent
     * Used for hierarchical management
     */
    @Modifying
    @Query("UPDATE Role r SET r.parentRole = :parentRole WHERE r.id = :roleId")
    void updateParentRole(@Param("roleId") Long roleId, @Param("parentRole") Role parentRole);

    /**
     * Soft deletes role
     * Used for role deletion
     */
    @Modifying
    @Query("UPDATE Role r SET r.deleted = true, r.deletedAt = :deletedAt, r.deletedBy = :deletedBy, r.active = false WHERE r.id = :roleId")
    void softDeleteRole(@Param("roleId") Long roleId, @Param("deletedAt") LocalDateTime deletedAt, @Param("deletedBy") String deletedBy);

    /**
     * Restores soft deleted role
     * Used for role restoration
     */
    @Modifying
    @Query("UPDATE Role r SET r.deleted = false, r.deletedAt = NULL, r.deletedBy = NULL, r.active = true WHERE r.id = :roleId")
    void restoreRole(@Param("roleId") Long roleId);

    /**
     * Finds roles by multiple criteria
     * Used for advanced search
     */
    @Query("SELECT r FROM Role r WHERE " +
           "(:active IS NULL OR r.active = :active) AND " +
           "(:systemRole IS NULL OR r.systemRole = :systemRole) AND " +
           "(:category IS NULL OR r.category = :category) AND " +
           "(:parentRole IS NULL OR r.parentRole = :parentRole) AND " +
           "(:minPriority IS NULL OR r.priority >= :minPriority) AND " +
           "(:maxPriority IS NULL OR r.priority <= :maxPriority) AND " +
           "(:searchTerm IS NULL OR " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.displayName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<Role> findByCriteria(@Param("active") Boolean active,
                              @Param("systemRole") Boolean systemRole,
                              @Param("category") String category,
                              @Param("parentRole") Role parentRole,
                              @Param("minPriority") Integer minPriority,
                              @Param("maxPriority") Integer maxPriority,
                              @Param("searchTerm") String searchTerm,
                              Pageable pageable);

    /**
     * Finds roles requiring attention
     * Used for role management monitoring
     */
    @Query("SELECT r FROM Role r WHERE " +
           "r.active = true AND " +
           "r.deleted = false AND " +
           "(r.users IS EMPTY OR " +
           "r.permissions IS EMPTY OR " +
           "r.createdAt < :oldThreshold)")
    List<Role> findRolesRequiringAttention(@Param("oldThreshold") LocalDateTime oldThreshold);

    /**
     * Finds roles by hierarchy level
     * Used for hierarchical analysis
     */
    @Query("SELECT r FROM Role r WHERE " +
           "(:level = 0 AND r.parentRole IS NULL) OR " +
           "(:level > 0 AND r.parentRole IS NOT NULL AND " +
           "r.parentRole IN (SELECT r2 FROM Role r2 WHERE r2.parentRole IS NULL))")
    List<Role> findByHierarchyLevel(@Param("level") Integer level);

    /**
     * Finds all roles in hierarchy
     * Used for hierarchical analysis
     */
    @Query("SELECT r FROM Role r WHERE r.parentRole IS NULL OR r.parentRole IN " +
           "(SELECT r2 FROM Role r2 WHERE r2.parentRole IS NULL)")
    List<Role> findAllInHierarchy();
}
