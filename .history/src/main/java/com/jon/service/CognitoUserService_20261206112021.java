package com.jon.service;

import java.security.KeyStore.Entry.Attribute;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.jon.config.CognitoProperties;
import com.jon.model.LoginRequest;
import com.jon.model.LoginResponse;
import com.jon.model.RegisterRequest;
import com.jon.model.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminCreateUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminSetUserPasswordRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthResponse;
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

    @Override
    public LoginResponse login(LoginRequest request) {
        InitiateAuthResponse response = cognito.initiateAuth(InitiateAuthRequest.builder()
                .authFlow(AuthFlowType.USER_PASSWORD_AUTH)
                .clientId(props.getClientId())
                .authParameters(Map.of(
                        "USERNAME", request.getUsername(),
                        "PASSWORD", request.getPassword()))
                .build());

        AuthenticationResultType result = response.authenticationResult();
        if (result == null) {
            // Happens if Cognito wants an extra step, like MFA or a new password.
            throw new IllegalStateException(
                    "Login needs an extra step: " + response.challengeNameAsString());
        }

        return LoginResponse.builder()
                .accessToken(result.accessToken())
                .idToken(result.idToken())
                .refreshToken(result.refreshToken())
                .tokenType(result.tokenType())
                .expiresIn(result.expiresIn())
                .build();
    }

}
