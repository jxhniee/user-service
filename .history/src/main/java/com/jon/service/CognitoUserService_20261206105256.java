package com.jon.service;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j 
@Service 
@RequiredArgsConstructor 

public class CognitoUserService implements UserService {
    private final CognitioIdentityProvierClient cognito;
    
    
}
