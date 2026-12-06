package com.jon.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.cognitoidentityprovider.CognitoIdentityProviderClient;

@Slf4j
@Configuration
@EnableConfigurationProperties(CognitoProperties.class)
public class CognitoConfig {

    @Bean
    public CognitoIdentityProviderClient cognitoClient(CognitoProperties props) {
        // Safe to log: region and pool ID are not secrets. Never log the keys.
        log.info("Configuring Cognito client: region={}, userPoolId={}, clientId={}",
                props.getRegion(), props.getUserPoolId(), props.getClientId());

        return CognitoIdentityProviderClient.builder()
                .region(Region.of(props.getRegion()))
                .credentialsProvider(credentials(props))
                .build();
    }

    private AwsCredentialsProvider credentials(CognitoProperties props) {
        // If access keys were provided through env vars, use them.
        if (StringUtils.hasText(props.getAccessKey()) && StringUtils.hasText(props.getSecretKey())) {
            log.info("Using access keys from environment variables");
            return StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(props.getAccessKey(), props.getSecretKey()));
        }
        // Otherwise fall back to AWS's default chain (for example an ECS task role).
        log.info("No access keys set, using the default AWS credentials chain");
        return DefaultCredentialsProvider.builder().build();
    }
}
