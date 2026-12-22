package com.example.demo.Security;

import java.util.List;

public record JwtDTO(String token, String type, String username, List<String> roles) {
    public JwtDTO(String token, String username, List<String> roles) {
        this(token, "Bearer", username, roles);
    }
}