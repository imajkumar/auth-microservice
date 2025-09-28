package com.bellpatra.auth.service;

import com.bellpatra.auth.event.AuthEvent;
import com.bellpatra.auth.event.UserEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Event Publisher Service for Kafka messaging
 * 
 * This service handles publishing events to Kafka topics for other microservices
 * to consume and react to authentication and user lifecycle events.
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EventPublisherService {
    
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${app.kafka.topics.user-events}")
    private String userEventsTopic;
    
    @Value("${app.kafka.topics.auth-events}")
    private String authEventsTopic;
    
    @Value("${app.kafka.topics.security-events}")
    private String securityEventsTopic;
    
    @Value("${app.kafka.topics.audit-events}")
    private String auditEventsTopic;
    
    /**
     * Publishes a user event to Kafka
     */
    public void publishUserEvent(UserEvent userEvent) {
        try {
            String eventJson = objectMapper.writeValueAsString(userEvent);
            String key = userEvent.getUserId() != null ? userEvent.getUserId().toString() : "system";
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(userEventsTopic, key, eventJson);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("User event published successfully: {} to topic: {}", 
                            userEvent.getEventType().getEventName(), userEventsTopic);
                } else {
                    log.error("Failed to publish user event: {} to topic: {}", 
                            userEvent.getEventType().getEventName(), userEventsTopic, ex);
                }
            });
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize user event: {}", userEvent.getEventType().getEventName(), e);
        }
    }
    
    /**
     * Publishes an authentication event to Kafka
     */
    public void publishAuthEvent(AuthEvent authEvent) {
        try {
            String eventJson = objectMapper.writeValueAsString(authEvent);
            String key = authEvent.getUserId() != null ? authEvent.getUserId().toString() : "system";
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(authEventsTopic, key, eventJson);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Auth event published successfully: {} to topic: {}", 
                            authEvent.getEventType().getEventName(), authEventsTopic);
                } else {
                    log.error("Failed to publish auth event: {} to topic: {}", 
                            authEvent.getEventType().getEventName(), authEventsTopic, ex);
                }
            });
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize auth event: {}", authEvent.getEventType().getEventName(), e);
        }
    }
    
    /**
     * Publishes a security event to Kafka
     */
    public void publishSecurityEvent(AuthEvent securityEvent) {
        try {
            String eventJson = objectMapper.writeValueAsString(securityEvent);
            String key = securityEvent.getUserId() != null ? securityEvent.getUserId().toString() : "system";
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(securityEventsTopic, key, eventJson);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Security event published successfully: {} to topic: {}", 
                            securityEvent.getEventType().getEventName(), securityEventsTopic);
                } else {
                    log.error("Failed to publish security event: {} to topic: {}", 
                            securityEvent.getEventType().getEventName(), securityEventsTopic, ex);
                }
            });
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize security event: {}", securityEvent.getEventType().getEventName(), e);
        }
    }
    
    /**
     * Publishes an audit event to Kafka
     */
    public void publishAuditEvent(AuthEvent auditEvent) {
        try {
            String eventJson = objectMapper.writeValueAsString(auditEvent);
            String key = auditEvent.getUserId() != null ? auditEvent.getUserId().toString() : "system";
            
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(auditEventsTopic, key, eventJson);
            
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    log.info("Audit event published successfully: {} to topic: {}", 
                            auditEvent.getEventType().getEventName(), auditEventsTopic);
                } else {
                    log.error("Failed to publish audit event: {} to topic: {}", 
                            auditEvent.getEventType().getEventName(), auditEventsTopic, ex);
                }
            });
            
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize audit event: {}", auditEvent.getEventType().getEventName(), e);
        }
    }
    
    /**
     * Convenience method to publish user registration event
     */
    public void publishUserRegistered(UUID userId, String username, String email) {
        UserEvent event = UserEvent.create(UserEvent.EventType.USER_REGISTERED, userId, username, email);
        publishUserEvent(event);
    }
    
    /**
     * Convenience method to publish user login event
     */
    public void publishUserLogin(UUID userId, String username, String email, String ipAddress, String userAgent, boolean success) {
        AuthEvent event = AuthEvent.create(AuthEvent.EventType.LOGIN_SUCCESS, userId, username, email, success);
        event.setIpAddress(ipAddress);
        event.setUserAgent(userAgent);
        event.setSessionId(UUID.randomUUID().toString());
        
        if (success) {
            publishAuthEvent(event);
        } else {
            event.setEventType(AuthEvent.EventType.LOGIN_FAILED);
            publishSecurityEvent(event);
        }
    }
    
    /**
     * Convenience method to publish user logout event
     */
    public void publishUserLogout(UUID userId, String username, String email, String sessionId) {
        AuthEvent event = AuthEvent.create(AuthEvent.EventType.LOGOUT, userId, username, email, true);
        event.setSessionId(sessionId);
        publishAuthEvent(event);
    }
    
    /**
     * Convenience method to publish password reset event
     */
    public void publishPasswordReset(UUID userId, String username, String email, boolean success) {
        AuthEvent.EventType eventType = success ? AuthEvent.EventType.PASSWORD_RESET_SUCCESS : AuthEvent.EventType.PASSWORD_RESET_FAILED;
        AuthEvent event = AuthEvent.create(eventType, userId, username, email, success);
        publishAuthEvent(event);
    }
    
    /**
     * Convenience method to publish suspicious activity event
     */
    public void publishSuspiciousActivity(UUID userId, String username, String email, String reason, String ipAddress) {
        AuthEvent event = AuthEvent.create(AuthEvent.EventType.SUSPICIOUS_ACTIVITY, userId, username, email, false);
        event.setIpAddress(ipAddress);
        event.setFailureReason(reason);
        publishSecurityEvent(event);
    }
}
