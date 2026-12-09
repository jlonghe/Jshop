package com.jshop.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jshop.auth")
public record AuthProperties(String issuerUri, String clientId) {
}
