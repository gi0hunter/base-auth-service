package com.company.auth.auth;

import com.company.auth.config.AuthProperties;
import com.company.auth.dto.AuthResponse;
import com.company.auth.dto.LoginRequest;
import com.company.auth.dto.RefreshTokenRequest;
import com.company.auth.dto.RegisterRequest;
import com.company.auth.security.JwtService;
import com.company.auth.user.*;
import io.jsonwebtoken.Claims;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final UserAccountRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final AuthProperties authProperties;

    public AuthService(AuthenticationManager authenticationManager,
                       PasswordEncoder passwordEncoder,
                       UserAccountRepository userRepository,
                       RoleRepository roleRepository,
                       RefreshTokenRepository refreshTokenRepository,
                       JwtService jwtService,
                       AuthProperties authProperties) {
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtService = jwtService;
        this.authProperties = authProperties;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("email already registered");
        }

        RoleEntity userRole = roleRepository.findByName("USER")
                .orElseGet(() -> roleRepository.save(new RoleEntity(null, "USER", "Default application user")));

        UserAccountEntity user = new UserAccountEntity();
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        user.setRoles(Set.of(userRole));
        UserAccountEntity saved = userRepository.save(user);
        return issueTokens(saved);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.password())
        );
        UserAccountEntity user = userRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("invalid credentials"));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        Claims claims = jwtService.parseRefreshClaims(request.refreshToken());
        String tokenId = claims.getId();
        RefreshTokenEntity persistedToken = refreshTokenRepository.findByTokenIdAndRevokedFalse(tokenId)
                .orElseThrow(() -> new IllegalArgumentException("refresh token not found or revoked"));

        if (persistedToken.getExpiresAt().isBefore(OffsetDateTime.now())) {
            throw new IllegalArgumentException("refresh token expired");
        }

        persistedToken.setRevoked(true);
        UserAccountEntity user = persistedToken.getUser();
        return issueTokens(user);
    }

    public AuthResponse me(UserPrincipal principal) {
        return new AuthResponse(null, null, "Bearer", authProperties.accessTokenMinutes() * 60,
                new AuthResponse.UserResponse(principal.userId(), principal.getUsername(),
                        principal.getAuthorities().stream().map(a -> a.getAuthority()).collect(Collectors.toSet())));
    }

    private AuthResponse issueTokens(UserAccountEntity user) {
        UserPrincipal principal = UserPrincipal.fromEntity(user);
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = jwtService.generateRefreshToken(principal);
        Claims refreshClaims = jwtService.parseRefreshClaims(refreshToken);

        RefreshTokenEntity tokenEntity = new RefreshTokenEntity();
        tokenEntity.setUser(user);
        tokenEntity.setTokenId(refreshClaims.getId());
        tokenEntity.setExpiresAt(OffsetDateTime.ofInstant(refreshClaims.getExpiration().toInstant(), OffsetDateTime.now().getOffset()));
        refreshTokenRepository.save(tokenEntity);

        return new AuthResponse(
                accessToken,
                refreshToken,
                "Bearer",
                authProperties.accessTokenMinutes() * 60,
                new AuthResponse.UserResponse(user.getId(), user.getEmail(),
                        user.getRoles().stream().map(RoleEntity::getName).collect(Collectors.toSet()))
        );
    }
}
