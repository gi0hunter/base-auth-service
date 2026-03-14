package com.company.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.auth")
public record AuthProperties(
        String issuer,
        String accessTokenSecret,
        String refreshTokenSecret,
        long accessTokenMinutes,
        long refreshTokenDays
) {
}
