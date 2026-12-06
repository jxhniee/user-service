package com.jon.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;


@Data
@ConfigurationProperties(prefix = "cognito")
public class CognitoProperties {
    private String accessKey;
    private String secretKey;
    private String region;
    private String userPoolId;
    private String clientId;
}
