package com.example.playgroundAngular.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
}