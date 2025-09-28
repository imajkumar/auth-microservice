package com.bellpatra.auth.service;

import com.bellpatra.auth.entity.User;
import com.bellpatra.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * User Service
 * 
 * Implements UserDetailsService for Spring Security
 * Provides user management functionality
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Loading user by username: {}", username);
        
        User user = userRepository.findByUsernameOrEmailOrPhone(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        
        if (user.getDeleted()) {
            throw new UsernameNotFoundException("User account is deleted: " + username);
        }
        
        log.debug("User loaded successfully: {}", username);
        return user;
    }

    /**
     * Loads user by username or email
     */
    public UserDetails loadUserByUsernameOrEmail(String identifier) throws UsernameNotFoundException {
        log.debug("Loading user by username or email: {}", identifier);
        
        User user = userRepository.findByUsernameOrEmail(identifier)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + identifier));
        
        if (user.getDeleted()) {
            throw new UsernameNotFoundException("User account is deleted: " + identifier);
        }
        
        log.debug("User loaded successfully: {}", identifier);
        return user;
    }

    /**
     * Loads user by email
     */
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        log.debug("Loading user by email: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        
        if (user.getDeleted()) {
            throw new UsernameNotFoundException("User account is deleted: " + email);
        }
        
        log.debug("User loaded successfully: {}", email);
        return user;
    }

    /**
     * Loads user by phone
     */
    public UserDetails loadUserByPhone(String phone) throws UsernameNotFoundException {
        log.debug("Loading user by phone: {}", phone);
        
        User user = userRepository.findByPhone(phone)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + phone));
        
        if (user.getDeleted()) {
            throw new UsernameNotFoundException("User account is deleted: " + phone);
        }
        
        log.debug("User loaded successfully: {}", phone);
        return user;
    }

    /**
     * Loads user by Google ID
     */
    public UserDetails loadUserByGoogleId(String googleId) throws UsernameNotFoundException {
        log.debug("Loading user by Google ID: {}", googleId);
        
        User user = userRepository.findByGoogleId(googleId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + googleId));
        
        if (user.getDeleted()) {
            throw new UsernameNotFoundException("User account is deleted: " + googleId);
        }
        
        log.debug("User loaded successfully: {}", googleId);
        return user;
    }

    /**
     * Loads user by LDAP DN
     */
    public UserDetails loadUserByLdapDn(String ldapDn) throws UsernameNotFoundException {
        log.debug("Loading user by LDAP DN: {}", ldapDn);
        
        User user = userRepository.findByLdapDn(ldapDn)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + ldapDn));
        
        if (user.getDeleted()) {
            throw new UsernameNotFoundException("User account is deleted: " + ldapDn);
        }
        
        log.debug("User loaded successfully: {}", ldapDn);
        return user;
    }

    /**
     * Checks if user exists by username
     */
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    /**
     * Checks if user exists by email
     */
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Checks if user exists by phone
     */
    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }

    /**
     * Checks if user exists by Google ID
     */
    public boolean existsByGoogleId(String googleId) {
        return userRepository.existsByGoogleId(googleId);
    }

    /**
     * Checks if user exists by LDAP DN
     */
    public boolean existsByLdapDn(String ldapDn) {
        return userRepository.existsByLdapDn(ldapDn);
    }

    /**
     * Finds user by username
     */
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    /**
     * Finds user by email
     */
    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    /**
     * Finds user by phone
     */
    public User findByPhone(String phone) {
        return userRepository.findByPhone(phone).orElse(null);
    }

    /**
     * Finds user by Google ID
     */
    public User findByGoogleId(String googleId) {
        return userRepository.findByGoogleId(googleId).orElse(null);
    }

    /**
     * Finds user by LDAP DN
     */
    public User findByLdapDn(String ldapDn) {
        return userRepository.findByLdapDn(ldapDn).orElse(null);
    }

    /**
     * Finds user by username or email or phone
     */
    public User findByUsernameOrEmailOrPhone(String identifier) {
        return userRepository.findByUsernameOrEmailOrPhone(identifier).orElse(null);
    }

    /**
     * Saves user
     */
    public User save(User user) {
        return userRepository.save(user);
    }

    /**
     * Updates user
     */
    public User update(User user) {
        return userRepository.save(user);
    }

    /**
     * Deletes user
     */
    public void delete(User user) {
        userRepository.delete(user);
    }

    /**
     * Soft deletes user
     */
    public void softDelete(User user, String deletedBy) {
        user.softDelete(deletedBy);
        userRepository.save(user);
    }

    /**
     * Restores soft deleted user
     */
    public void restore(User user) {
        user.restore();
        userRepository.save(user);
    }
}
