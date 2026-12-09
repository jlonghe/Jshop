package com.jshop.auth.api;

import com.jshop.auth.config.AuthProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthConfigController {

    private final AuthProperties properties;

    public AuthConfigController(AuthProperties properties) {
        this.properties = properties;
    }

    @GetMapping("/config")
    public AuthConfigResponse config() {
        return new AuthConfigResponse(
                properties.issuerUri(), properties.clientId());
    }

    public record AuthConfigResponse(String issuerUri, String clientId) {
    }
}
