package com.jon.controller;

import com.jon.model.LoginRequest;
import com.jon.model.LoginResponse;
import com.jon.model.RegisterRequest;
import com.jon.model.User;
import com.jon.model.UserPage;
import com.jon.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor 
public class UserController {
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<User> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/users")
    public UserPage listUsers(@RequestParam(defaultValue = "10") int limit,
                              @RequestParam(required = false) String token) {
        return userService.listUsers(limit, token);
    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable String id) {
        return userService.getUserById(id);
    }

    @GetMapping("/profile")
    public User profile(@RequestHeader("Authorization") String auth) {
        String token = auth.replaceFirst("(?!)^Bearer", "");
        return userService.getProfile(token);
    }
    
}
