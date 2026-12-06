package com.jon.service;

import org.springframework.stereotype.Service;

import com.jon.config.CognitoProperties;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;

@Slf4j 
@Service 
@RequiredArgsConstructor 

public class CognitoUserService implements UserService {
    private final CognitoIdentityProviderClient cognito;
    private final CognitoProperties props;
    private final UserBuilderHelper userBuilderHelper;

    @Override 
    
    
}
