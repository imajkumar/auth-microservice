package com.bellpatra.auth.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * User Event DTO for Kafka messaging
 * 
 * This class represents user-related events that are published to Kafka
 * for other microservices to consume and react to user lifecycle events.
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {
    
    /**
     * Unique event ID
     */
    private String eventId;
    
    /**
     * Event type
     */
    private EventType eventType;
    
    /**
     * User ID associated with the event
     */
    private UUID userId;
    
    /**
     * Username
     */
    private String username;
    
    /**
     * Email address
     */
    private String email;
    
    /**
     * Event timestamp
     */
    private LocalDateTime timestamp;
    
    /**
     * Additional event data as JSON string
     */
    private String eventData;
    
    /**
     * Source service that generated the event
     */
    private String sourceService;
    
    /**
     * Event version for schema evolution
     */
    private String eventVersion;
    
    /**
     * Correlation ID for tracing
     */
    private String correlationId;
    
    /**
     * User Event Types
     */
    public enum EventType {
        USER_REGISTERED("user.registered"),
        USER_ACTIVATED("user.activated"),
        USER_DEACTIVATED("user.deactivated"),
        USER_DELETED("user.deleted"),
        USER_UPDATED("user.updated"),
        USER_LOGIN("user.login"),
        USER_LOGOUT("user.logout"),
        PASSWORD_CHANGED("password.changed"),
        PASSWORD_RESET("password.reset"),
        PROFILE_UPDATED("profile.updated"),
        ROLE_ASSIGNED("role.assigned"),
        ROLE_REVOKED("role.revoked"),
        PERMISSION_GRANTED("permission.granted"),
        PERMISSION_REVOKED("permission.revoked");
        
        private final String eventName;
        
        EventType(String eventName) {
            this.eventName = eventName;
        }
        
        public String getEventName() {
            return eventName;
        }
    }
    
    /**
     * Creates a new UserEvent with default values
     */
    public static UserEvent create(EventType eventType, UUID userId, String username, String email) {
        return UserEvent.builder()
                .eventId(UUID.randomUUID().toString())
                .eventType(eventType)
                .userId(userId)
                .username(username)
                .email(email)
                .timestamp(LocalDateTime.now())
                .sourceService("auth-service")
                .eventVersion("1.0")
                .build();
    }
}
