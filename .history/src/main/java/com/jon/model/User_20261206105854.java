package com.jon.model;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor 

// API returning to useer.
public class User {
    private String id;
    private String username;
    private String email;
    private String status;
    private boolean enabled;
    private Instant createdAt;
    private Instant modifiedAt;
}
