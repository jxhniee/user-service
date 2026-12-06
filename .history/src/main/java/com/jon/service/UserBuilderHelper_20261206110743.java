package com.jon.service;

import org.springframework.stereotype.Component;

import com.jon.model.User;

import software.amazon.awssdk.services.cognitoidentityprovider.model.UserType;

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
    public User build(AdminGetUserReponse rslts) {
        return build(rslts.username(), rslts.userAttributes(), rslts.userStatusAsString(),
                rslts.enabled(), rslts.userCreateDate(), rslts.userLastModifiedDate());
    }
    

}
