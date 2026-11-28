//think like a jwt is a "WristBand" and this is the machine to generate 
package com.ankit.HealthCare_Backend.authentication.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import java.time.Duration;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.GrantedAuthority;
import java.util.stream.Collectors;

@Service
// @RequiredArgsConstructor
public class JwtService {

    // The SECRET_KEY is injected from our AppProperties
    private final String SECRET_KEY;
    private final long EXPIRATION_MS;
    private final RedisTemplate<String, String> redisTemplate;

    public JwtService(AppProperties appProperties, RedisTemplate<String, String> redisTemplate) {
        this.SECRET_KEY = appProperties.getJwt().getSecret();
        this.EXPIRATION_MS = appProperties.getJwt().getExpirationMs();
        this.redisTemplate = redisTemplate;
    }

    // find the username from the token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public List<GrantedAuthority> extractAuthorities(String token) {
        Claims claims = extractClaims(token);
        Object roles = claims.get("roles");
        if (roles instanceof Collection<?> roleCollection) {
            return roleCollection.stream()
                    .map(String::valueOf)
                    .map(SimpleGrantedAuthority::new)
                    .map(GrantedAuthority.class::cast)
                    .toList();
        }

        Object role = claims.get("role");
        if (role == null) return List.of();
        String authority = String.valueOf(role);
        if (!authority.startsWith("ROLE_")) authority = "ROLE_" + authority;
        return List.of(new SimpleGrantedAuthority(authority));
    }

    private Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // Token Generator
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim("roles", userDetails.getAuthorities().stream()
                        .map(grantedAuthority -> grantedAuthority.getAuthority())
                        .collect(Collectors.toList()))
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_MS))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // Check token owner matches the UserDetails
    // Check token is not expired.
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    // black list the token
    public void blacklistToken(String token) {
        long remainingMs = getExpirationFromToken(token).getTime() - System.currentTimeMillis();
        if (remainingMs > 0) {
            redisTemplate.opsForValue().set("blacklist:" + token, "true", Duration.ofMillis(remainingMs));
        }
    }

    public boolean isTokenBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey("blacklist:" + token));
    }

    // matches the current time with the expiration time
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    // This generic helper avoids duplicating parsing code.
    private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claimsResolver.apply(claims);
    }

    // Decodes your base64 SECRET_KEY into raw bytes.
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Date getExpirationFromToken(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

}
