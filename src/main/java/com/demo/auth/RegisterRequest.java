package com.demo.auth;

import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String mailId;
    private String password;
    private String role;
}
