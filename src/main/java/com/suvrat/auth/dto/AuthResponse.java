package com.suvrat.auth.dto;

import com.suvrat.auth.token.TokenType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private String refreshToken;
    private Collection<? extends GrantedAuthority> authorities;
    private TokenType tokenType;
    private Long expiresIn;
}
