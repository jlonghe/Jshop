package com.jshop.gateway.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Local-only fallback. The gateway still strips client-supplied tenant headers,
 * so business services reject requests that are not authenticated.
 */
@Configuration
@EnableWebFluxSecurity
@ConditionalOnProperty(
        prefix = "jshop.security",
        name = "enabled",
        havingValue = "false",
        matchIfMissing = false)
public class GatewayLocalSecurityConfiguration {

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchange -> exchange.anyExchange().permitAll());
        return http.build();
    }
}
