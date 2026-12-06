package com.jon.model;

import lombok.Data;

@Data 
public class LoginRequest {
    @NoteBlank
    private  String username;
}
