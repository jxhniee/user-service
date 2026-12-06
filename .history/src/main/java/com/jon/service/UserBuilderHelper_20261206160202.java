package com.jon.service;

import org.springframework.stereotype.Component;

import com.jon.model.User;

import software.amazon.awssdk.services.cognitoidentityprovider.model.AdminGetUserResponse;
import software.amazon.awssdk.services.cognitoidentityprovider.model.AttributeType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.UserType;
import software.amazon.awssdk.services.cognitoidentityprovider.model.GetUserResponse;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class UserBuilderHelper {
    private static final String ID = "sub";
    private static final String EMAIL = "email";

    // ListUsers
    public User build(UserType u) {
        return build(u.username(), u.attributes(), u.userStatusAsString(),
                u.enabled(), u.userCreateDate(), u.userLastModifiedDate());
    }

    // AdminGetUser
    public User build(AdminGetUserResponse rslts) {
        return build(rslts.username(), rslts.userAttributes(), rslts.userStatusAsString(),
                rslts.enabled(), rslts.userCreateDate(), rslts.userLastModifiedDate());
    }

    public User build(GetUserResponse rslts) {
        return  build(rslts.username(), rslts.userAttributes(), null, null, null, null);
    }

    private User build(String username, List<AttributeType> attributes, String status, Boolean enabled, Instant created, Instant modified) {
        Map<String, String> attrs = new HashMap<>();
        
        for (AttributeType a : attributes) { attrs.put(a.name(), a.value()); }

        return User.builder()
                .id(attrs.get(ID))
                .username(username)
                .email(attrs.get(EMAIL))
                .status(status)
                .enabled(enabled)
                .createdAt(created)
                .modifiedAt(modified)
                .build();
    }

}
