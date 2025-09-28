package com.bellpatra.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT Service
 * 
 * Handles JWT token generation, validation, and extraction
 * Provides secure token management for authentication
 * 
 * @author Bellpatra Team
 * @version 1.0
 * @since 2024
 */
@Service
@Slf4j
public class JwtService {

    @Value("${app.jwt.secret}")
    private String secretKey;

    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    @Value("${app.jwt.refresh-expiration}")
    private long refreshExpiration;

    @Value("${app.jwt.header}")
    private String jwtHeader;

    @Value("${app.jwt.prefix}")
    private String jwtPrefix;

    /**
     * Extracts username from JWT token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts expiration date from JWT token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extracts a specific claim from JWT token
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extracts all claims from JWT token
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Checks if JWT token is expired
     */
    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Checks if JWT token is valid
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * Generates JWT token for user
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    /**
     * Generates JWT token with extra claims
     */
    public String generateToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, jwtExpiration);
    }

    /**
     * Generates refresh token
     */
    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails, refreshExpiration);
    }

    /**
     * Generates refresh token with extra claims
     */
    public String generateRefreshToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return buildToken(extraClaims, userDetails, refreshExpiration);
    }

    /**
     * Builds JWT token with specified claims and expiration
     */
    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expiration) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Gets signing key for JWT
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Extracts token from Authorization header
     */
    public String extractTokenFromHeader(String authHeader) {
        if (authHeader != null && authHeader.startsWith(jwtPrefix + " ")) {
            return authHeader.substring(jwtPrefix.length() + 1);
        }
        return null;
    }

    /**
     * Gets JWT header name
     */
    public String getJwtHeader() {
        return jwtHeader;
    }

    /**
     * Gets JWT prefix
     */
    public String getJwtPrefix() {
        return jwtPrefix;
    }

    /**
     * Gets JWT expiration time in milliseconds
     */
    public long getJwtExpiration() {
        return jwtExpiration;
    }

    /**
     * Gets refresh token expiration time in milliseconds
     */
    public long getRefreshExpiration() {
        return refreshExpiration;
    }

    /**
     * Extracts user ID from token
     */
    public Long extractUserId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("userId", Long.class);
    }

    /**
     * Extracts roles from token
     */
    @SuppressWarnings("unchecked")
    public java.util.List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("roles", java.util.List.class);
    }

    /**
     * Extracts permissions from token
     */
    @SuppressWarnings("unchecked")
    public java.util.List<String> extractPermissions(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("permissions", java.util.List.class);
    }

    /**
     * Extracts device ID from token
     */
    public String extractDeviceId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("deviceId", String.class);
    }

    /**
     * Extracts session ID from token
     */
    public String extractSessionId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("sessionId", String.class);
    }

    /**
     * Extracts remember me flag from token
     */
    public Boolean extractRememberMe(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("rememberMe", Boolean.class);
    }

    /**
     * Extracts token type from token
     */
    public String extractTokenType(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("tokenType", String.class);
    }

    /**
     * Extracts token family from token
     */
    public String extractTokenFamily(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("tokenFamily", String.class);
    }

    /**
     * Extracts token version from token
     */
    public Integer extractTokenVersion(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("tokenVersion", Integer.class);
    }

    /**
     * Extracts IP address from token
     */
    public String extractIpAddress(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("ipAddress", String.class);
    }

    /**
     * Extracts user agent from token
     */
    public String extractUserAgent(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("userAgent", String.class);
    }

    /**
     * Extracts scope from token
     */
    public String extractScope(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("scope", String.class);
    }

    /**
     * Extracts all custom claims from token
     */
    public Map<String, Object> extractAllCustomClaims(String token) {
        Claims claims = extractAllClaims(token);
        Map<String, Object> customClaims = new HashMap<>();
        
        // Extract common custom claims
        customClaims.put("userId", claims.get("userId"));
        customClaims.put("roles", claims.get("roles"));
        customClaims.put("permissions", claims.get("permissions"));
        customClaims.put("deviceId", claims.get("deviceId"));
        customClaims.put("sessionId", claims.get("sessionId"));
        customClaims.put("rememberMe", claims.get("rememberMe"));
        customClaims.put("tokenType", claims.get("tokenType"));
        customClaims.put("tokenFamily", claims.get("tokenFamily"));
        customClaims.put("tokenVersion", claims.get("tokenVersion"));
        customClaims.put("ipAddress", claims.get("ipAddress"));
        customClaims.put("userAgent", claims.get("userAgent"));
        customClaims.put("scope", claims.get("scope"));
        
        return customClaims;
    }

    /**
     * Validates token format
     */
    public boolean isValidTokenFormat(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            log.debug("Invalid token format: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Gets token expiration time in seconds
     */
    public long getTokenExpirationInSeconds(String token) {
        Date expiration = extractExpiration(token);
        return (expiration.getTime() - System.currentTimeMillis()) / 1000;
    }

    /**
     * Checks if token is about to expire (within 5 minutes)
     */
    public boolean isTokenAboutToExpire(String token) {
        long expirationInSeconds = getTokenExpirationInSeconds(token);
        return expirationInSeconds > 0 && expirationInSeconds < 300; // 5 minutes
    }

    /**
     * Gets token age in seconds
     */
    public long getTokenAgeInSeconds(String token) {
        Claims claims = extractAllClaims(token);
        Date issuedAt = claims.getIssuedAt();
        return (System.currentTimeMillis() - issuedAt.getTime()) / 1000;
    }
}
