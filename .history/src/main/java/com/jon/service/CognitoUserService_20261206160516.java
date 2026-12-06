package com.jon.service;

import com.jon.config.CognitoConfiguration;
import com.jon.model.LoginRequest;
import com.jon.model.LoginResponse;
import com.jon.model.RegisterRequest;
import com.jon.model.User;
import com.jon.model.UserPage;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminCreateUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminSetUserPasswordRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthFlowType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AuthenticationResultType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.GetUserRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.GetUserResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.InitiateAuthResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersRequest;
import software.amazon.awssdk.services.cognitoidentityprovider.model.ListUsersResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.MessageActionType;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class CognitoUserService implements UserService {
        private final CognitoConfiguration configuration;
        private final UserBuilderHelper userBuilderHelper;
        private final CognitoIdentityProviderClient provider;

        public CognitoUserService(CognitoConfiguration configuration, UserBuilderHelper userBuilderHelper) {
                this.configuration = configuration;
                this.userBuilderHelper = userBuilderHelper;
                this.provider = constructProvider(configuration);
        }

        private CognitoIdentityProviderClient constructProvider(CognitoConfiguration configuration) {
                return CognitoIdentityProviderClient.builder()
                                .credentialsProvider(configuration.getCredentialsProvider())
                                .region(Region.of(configuration.getRegion()))
                                .build();
        }

        @Override
        public User register(RegisterRequest request) {
                // 1. Create the user (a weak password fails here, before the user exists)
                provider.adminCreateUser(AdminCreateUserRequest.builder()
                                .userPoolId(configuration.getPoolId())
                                .username(request.getUsername())
                                .temporaryPassword(request.getPassword())
                                .messageAction(MessageActionType.SUPPRESS)
                                .userAttributes(
                                                AttributeType.builder().name("email").value(request.getEmail()).build(),
                                                AttributeType.builder().name("email_verified").value("true").build())
                                .build());

                // 2. Make the password permanent so the user is CONFIRMED
                provider.adminSetUserPassword(AdminSetUserPasswordRequest.builder()
                                .userPoolId(configuration.getPoolId())
                                .username(request.getUsername())
                                .password(request.getPassword())
                                .permanent(true)
                                .build());

                // 3. Read it back so the response shows the final status
                return userBuilderHelper.build(provider.adminGetUser(AdminGetUserRequest.builder()
                                .userPoolId(configuration.getPoolId())
                                .username(request.getUsername())
                                .build()));
        }

        @Override
        public LoginResponse login(LoginRequest request) {
                InitiateAuthResponse response = provider.initiateAuth(InitiateAuthRequest.builder()
                                .authFlow(AuthFlowType.USER_PASSWORD_AUTH)
                                .clientId(configuration.getClientId())
                                .authParameters(Map.of(
                                                "USERNAME", request.getUsername(),
                                                "PASSWORD", request.getPassword()))
                                .build());

                AuthenticationResultType result = response.authenticationResult();
                if (result == null) {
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

        @Override
        public UserPage listUsers(int limit, String token) {
                int safeLimit = Math.max(1, Math.min(limit, 60));

                ListUsersResponse response = provider.listUsers(ListUsersRequest.builder()
                                .userPoolId(configuration.getPoolId())
                                .limit(safeLimit)
                                .paginationToken(decodeToken(token))
                                .build());

                return UserPage.builder()
                                .users(response.users().stream().map(userBuilderHelper::build).toList())
                                .nextTokens(encodeToken(response.paginationToken()))
                                .build();

        }

        @Override
        public User getUserById(String id) {
                if (!id.matches("[a-zA-Z0-9-]+")) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid user ID");
                }

                // AdminGetUser only works with usernames, so search by "sub" instead
                ListUsersResponse response = provider.listUsers(ListUsersRequest.builder()
                                .userPoolId(configuration.getPoolId())
                                .filter("sub = \"" + id + "\"")
                                .limit(1)
                                .build());

                return response.users().stream()
                                .findFirst()
                                .map(userBuilderHelper::build)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        }

        @Override 
        public User getProfile(String accessToken) {
                GetUserResponse response = provider.getUser(GetUserRequest.builder()
                .accessToken(accessToken)
                .build());
                return userBuilderHelper.build(response);
        }

        // Misc

        // Cognito's token can contain + / = which break in URLs, so make it URL-safe (the struggle was real)
        private String encodeToken(String token) {
                if (token == null)
                        return null;
                return Base64.getUrlEncoder().withoutPadding()
                                .encodeToString(token.getBytes(StandardCharsets.UTF_8));
        }

        private String decodeToken(String token) {
                if (token == null || token.isBlank())
                        return null;
                return new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
        }
}