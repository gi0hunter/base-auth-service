package com.company.auth.security;

import com.company.auth.config.AuthProperties;
import com.company.auth.user.UserPrincipal;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.UUID;

@Service
public class JwtService {

    private final AuthProperties authProperties;

    public JwtService(AuthProperties authProperties) {
        this.authProperties = authProperties;
    }

    public String generateAccessToken(UserPrincipal principal) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(authProperties.accessTokenMinutes(), ChronoUnit.MINUTES);
        return Jwts.builder()
                .subject(principal.getUsername())
                .issuer(authProperties.issuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .id(UUID.randomUUID().toString())
                .claims(Map.of(
                        "userId", principal.userId(),
                        "roles", principal.getAuthorities().stream().map(a -> a.getAuthority()).toList()
                ))
                .signWith(accessSecretKey())
                .compact();
    }

    public String generateRefreshToken(UserPrincipal principal) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(authProperties.refreshTokenDays(), ChronoUnit.DAYS);
        return Jwts.builder()
                .subject(principal.getUsername())
                .issuer(authProperties.issuer())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .id(UUID.randomUUID().toString())
                .claims(Map.of("type", "refresh", "userId", principal.userId()))
                .signWith(refreshSecretKey())
                .compact();
    }

    public String extractUsernameFromAccessToken(String token) {
        return parseAccessClaims(token).getSubject();
    }

    public Claims parseRefreshClaims(String token) {
        return Jwts.parser().verifyWith(refreshSecretKey()).build().parseSignedClaims(token).getPayload();
    }

    public boolean isAccessTokenValid(String token, UserPrincipal principal) {
        var claims = parseAccessClaims(token);
        return claims.getSubject().equals(principal.getUsername()) && claims.getExpiration().after(new Date());
    }

    private Claims parseAccessClaims(String token) {
        return Jwts.parser().verifyWith(accessSecretKey()).build().parseSignedClaims(token).getPayload();
    }

    private SecretKey accessSecretKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(authProperties.accessTokenSecret()));
    }

    private SecretKey refreshSecretKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(authProperties.refreshTokenSecret()));
    }
}
