package com.jon.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;

@Data
@Configuration
@ConfigurationProperties(prefix = "cognito.client")

public class CognitoConfiguration {
    private String key;
    private String secret;
    private String region;
    private String poolId;

    public AWSCredentials GetAWSCredentials() {
        System.out.println("Key: " + key);
        System.out.println("Pool ID: " + poolId);
        return new BasicAWSCredentials(key, secret);
    }

    public AWSCredentialsProvider getCredentialsProvider() {
        return new AWSStaticCredentialsProvider(GetAWSCredentials());
    }

    

    
}