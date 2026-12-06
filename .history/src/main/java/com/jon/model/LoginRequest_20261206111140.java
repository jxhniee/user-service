package com.jon.model;

import lombok.Data;

@Data 
public class LoginRequest {
    @NotBlank
    private  String username;
}
