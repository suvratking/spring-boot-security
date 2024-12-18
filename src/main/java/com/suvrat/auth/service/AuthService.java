package com.suvrat.auth.service;

import com.suvrat.auth.dto.AuthRequest;
import com.suvrat.auth.dto.AuthResponse;
import com.suvrat.auth.dto.RegisterRequest;
import com.suvrat.auth.repository.RoleRepository;
import com.suvrat.auth.repository.TokenRepository;
import com.suvrat.auth.repository.UserRepository;
import com.suvrat.auth.entity.BaseUser;
import com.suvrat.auth.entity.Token;
import com.suvrat.auth.token.TokenType;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "security.enabled", havingValue = "true")
public class AuthService {

    private final UserRepository repository;
    private final TokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final RoleRepository roleRepository;

    public AuthResponse register(RegisterRequest request) {
        repository.findByMailId(request.getMailId()).ifPresent(user -> {
            throw new RuntimeException("User Present with mail id = " + request.getMailId());
        });
        var roles = request.getRoles().stream().map(id -> roleRepository.findById(id).orElse(null)).filter(Objects::nonNull).collect(Collectors.toSet());
        var user = BaseUser.builder()
                .name(request.getName())
                .mailId(request.getMailId())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(roles)
                .build();
        var savedUser = repository.save(user);
        var jwtToken = jwtService.generateToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);
        var token = saveUserToken(savedUser, jwtToken);
        return AuthResponse.builder()
                .token(jwtToken)
                .tokenType(token.getTokenType())
                .refreshToken(refreshToken)
                .authorities(generateGrantedAuthorities(user))
                .build();
    }

    public AuthResponse authenticate(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUserName(),
                        request.getPassword()
                )
        );
        var user = repository.findByMailId(request.getUserName()).orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);
        revokeAllUserTokens(user);
        var token = saveUserToken(user, jwtToken);
        return AuthResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .tokenType(token.getTokenType())
                .authorities(generateGrantedAuthorities(user))
                .build();
    }

    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        var refreshToken = getToken(request);
        var mailId = extractUserName(request);
        if (mailId != null) {
            var user = this.repository.findByMailId(mailId).orElseThrow(() -> new UsernameNotFoundException("No user found with id = " + mailId));
            if (jwtService.isTokenValid(refreshToken, user)) {
                var accessToken = jwtService.generateToken(user);
                revokeAllUserTokens(user);
                var token = saveUserToken(user, accessToken);
                var authResponse = AuthResponse.builder()
                        .token(accessToken)
                        .refreshToken(refreshToken)
                        .tokenType(token.getTokenType())
                        .authorities(generateGrantedAuthorities(user))
                        .build();
                new ObjectMapper().writeValue(response.getOutputStream(), authResponse);
            }
        }
    }

    private Set<GrantedAuthority> generateGrantedAuthorities(BaseUser user) {
        return user.getAuthorities().stream().map(role -> new SimpleGrantedAuthority(role.toString())).collect(Collectors.toSet());
    }

    private Token saveUserToken(BaseUser user, String jwtToken) {
        var token = Token.builder()
                .user(user)
                .token(jwtToken)
                .tokenType(TokenType.BEARER)
                .expired(false)
                .revoked(false)
                .build();
        return tokenRepository.save(token);
    }

    private void revokeAllUserTokens(BaseUser user) {
        var validUserTokens = tokenRepository.findByUserIdAndRevokedAndExpired(user.getId(), false, false);
        if (validUserTokens.isEmpty())
            return;
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }

    public Map<String, Object> changePassword(AuthRequest request, HttpServletRequest httpRequest) {
        var mailId = extractUserName(httpRequest);
        var token = getToken(httpRequest);
        var user = repository.findByMailId(mailId).orElseThrow(() -> new UsernameNotFoundException("No user found with id = " + mailId));
        if (jwtService.isTokenValid(token, user) && isTokenValid(getToken(httpRequest))) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            revokeAllUserTokens(user);
            return Map.of("status", true);
        }
        throw new AuthenticationCredentialsNotFoundException("Unauthorized");
    }

    public Map<String, Object> logOut(HttpServletRequest request) {
        var mailId = extractUserName(request);
        var token = getToken(request);
        var user = repository.findByMailId(mailId).orElseThrow(() -> new UsernameNotFoundException("No user found with id = " + mailId));
        if (jwtService.isTokenValid(token, user) && isTokenValid(getToken(request))) {
            revokeAllUserTokens(user);
            jwtService.expireToken(token);
            return Map.of("status", true);
        }
        throw new AuthenticationCredentialsNotFoundException("Unauthorized");
    }

    private String getToken(HttpServletRequest httpRequest) {
        final var authHeader = httpRequest.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new AuthenticationCredentialsNotFoundException("Unauthorized");
        }
        return authHeader.substring(7);
    }

    private String extractUserName(HttpServletRequest httpRequest) {
        var token = getToken(httpRequest);
        return jwtService.extractUsername(token);
    }

    private boolean isTokenValid(String jwt) {
        return tokenRepository.findByToken(jwt)
                .map(t -> !t.isExpired() && !t.isRevoked())
                .orElse(false);
    }

    public Boolean isValid(String token) {
        try {
            var username = jwtService.extractUsername(token);
            return repository.findByMailId(username).filter(user -> jwtService.isTokenValid(token, user)).isPresent();
        } catch (Exception e) {
            return false;
        }
    }
}
