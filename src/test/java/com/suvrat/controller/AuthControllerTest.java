package com.suvrat.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.suvrat.auth.controller.AuthController;
import com.suvrat.auth.dto.AuthRequest;
import com.suvrat.auth.dto.AuthResponse;
import com.suvrat.auth.dto.RegisterRequest;
import com.suvrat.auth.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@AutoConfigureMockMvc(addFilters = false)
@WebMvcTest(value = AuthController.class)
@ActiveProfiles("test")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private AuthService authService;

    @Test
    void testRegister() throws Exception {
        RegisterRequest request = new RegisterRequest();
        request.setMailId("testuser");
        request.setPassword("password");

        AuthResponse response = new AuthResponse();
        response.setToken("sampleToken");

        when(authService.register(any(RegisterRequest.class))).thenReturn(response);

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("sampleToken"));

        verify(authService, times(1)).register(any(RegisterRequest.class));
    }

    @Test
    void testAuthenticate() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUserName("testuser");
        request.setPassword("password");

        AuthResponse response = new AuthResponse();
        response.setToken("authToken");

        when(authService.authenticate(any(AuthRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("authToken"));

        verify(authService, times(1)).authenticate(any(AuthRequest.class));
    }

    @Test
    void testRefreshToken() throws Exception {
        mockMvc.perform(post("/auth/refresh-token"))
                .andExpect(status().isOk());

        verify(authService, times(1)).refreshToken(any(), any());
    }

    @Test
    void testChangePassword() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUserName("testuser");
        request.setPassword("newPassword");

        Map<String, Object> response = Map.of("status", "success");

        when(authService.changePassword(any(AuthRequest.class), any())).thenReturn(response);

        mockMvc.perform(post("/auth/changePassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));

        verify(authService, times(1)).changePassword(any(AuthRequest.class), any());
    }

    @Test
    void testLogOut() throws Exception {
        Map<String, Object> response = Map.of("status", "logged out");

        when(authService.logOut(any())).thenReturn(response);

        mockMvc.perform(post("/auth/logOut"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("logged out"));

        verify(authService, times(1)).logOut(any());
    }

    @Test
    void testIsValidToken() throws Exception {
        when(authService.isValid(anyString())).thenReturn(true);

        mockMvc.perform(get("/auth/isValid")
                        .param("token", "sampleToken"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        verify(authService, times(1)).isValid(anyString());
    }
}