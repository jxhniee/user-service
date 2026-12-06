package com.jon.service;

import org.springframework.stereotype.Service;

import com.jon.config.CognitoProperties;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminCreateUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminSetUserPasswordRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.MessageActionType;

@Slf4j 
@Service 
@RequiredArgsConstructor 

public class CognitoUserService implements UserService {
    private final CognitoIdentityProviderClient cognito;
    private final CognitoProperties props;
    private final UserBuilderHelper userBuilderHelper;

    @Override 
  public User register(RegisterRequest request) {
        cognito.adminCreateUser(AdminCreateUserRequest.builder()
                .userPoolId(props.getUserPoolId())
                .username(request.getUsername())
                .temporaryPassword(request.getPassword())
                .messageAction(MessageActionType.SUPPRESS) // don't send a welcome email
                .userAttributes(
                        AttributeType.builder().name("email").value(request.getEmail()).build(),
                        AttributeType.builder().name("email_verified").value("true").build())
                .build());

        cognito.adminSetUserPassword(AdminSetUserPasswordRequest.builder()
                .userPoolId(props.getUserPoolId())
                .username(request.getUsername())
                .password(request.getPassword())
                .permanent(true)
                .build());

        log.info("Registered user {}", request.getUsername());

        return userBuilderHelper.build(cognito.adminGetUser(AdminGetUserRequest.builder()
                .userPoolId(props.getUserPoolId())
                .username(request.getUsername())
                .build()));
    }
    
}
