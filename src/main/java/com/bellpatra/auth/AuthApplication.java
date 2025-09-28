package com.bellpatra.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Chakra ERP Authentication Microservice
 * 
 * A comprehensive authentication microservice providing:
 * - User registration and login
 * - JWT token management
 * - 4-digit PIN system
 * - Google OAuth2 integration
 * - LDAP support (future)
 * - Role-based access control
 * - Security audit logging
 * - Multi-device session management
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@SpringBootApplication
@EnableCaching
@EnableAsync
@EnableScheduling
public class AuthApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthApplication.class, args);
	}

}
