package com.jon.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;

@Data
@Configuration
@ConfigurationProperties(prefix = "cognito.client")

public class CognitoConfiguration {
    private String key;
    private String secret;
    private String region;
    private String poolId;
    private String clientId;

    public AwsCredentials getAwsCredentials() {
        System.out.println("Region: " + region);
        System.out.println("Pool ID: " + poolId);
        return AwsBasicCredentials.create(key, secret);
    }

    public AwsCredentialsProvider getCredentialsProvider() {
        // No keys set (e.g. on ECS with a task role)? Use AWS's default chain instead.
        if (!StringUtils.hasText(key) || !StringUtils.hasText(secret)) {
            return DefaultCredentialsProvider.builder().build();
        }
        return StaticCredentialsProvider.create(getAwsCredentials());
    }
}