package com.suvrat.auth.controller;

import com.suvrat.auth.service.AuthService;
import com.suvrat.auth.dto.RegisterRequest;
import com.suvrat.auth.dto.AuthRequest;
import com.suvrat.auth.dto.AuthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Map;

import static com.suvrat.constants.ApiUrlConstant.AUTH_LOGIN;

@RestController
@RequestMapping(AUTH_LOGIN)
@RequiredArgsConstructor
@ConditionalOnProperty(name = "security.enabled", havingValue = "true")
@Tag(
        name = "Auth Controller",
        description = "Authentication Controller"
)
public class AuthController {

    private final AuthService service;

    @PostMapping("/register")
    @Operation(summary = "Register new user")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request) {
        return ResponseEntity.ok(service.register(request));
    }

    @PostMapping("/authenticate")
    @Operation(summary = "Authenticate user")
    public ResponseEntity<AuthResponse> authenticate(@RequestBody AuthRequest request) {
        return ResponseEntity.ok(service.authenticate(request));
    }

    @PostMapping("/refresh-token")
    @Operation(summary = "Get refresh token")
    public void refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        service.refreshToken(request, response);
    }

    @PostMapping("/changePassword")
    @Operation(summary = "Change Password")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestBody AuthRequest request, HttpServletRequest httpRequest) throws IOException {
        return ResponseEntity.ok(service.changePassword(request, httpRequest));
    }

    @PostMapping("/logOut")
    @Operation(summary = "Log Out")
    public ResponseEntity<Map<String, Object>> logOut(HttpServletRequest request) throws IOException {
        return ResponseEntity.ok(service.logOut(request));
    }

    @GetMapping("/isValid")
    @Operation(summary = "Is Valid Token")
    public ResponseEntity<Boolean> isValidToken(@RequestParam String token) throws IOException {
        return ResponseEntity.ok(service.isValid(token));
    }

}