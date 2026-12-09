package com.jshop.gateway.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import com.jshop.common.tenant.TenantContext;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

class TenantHeaderGlobalFilterTest {

    private final TenantHeaderGlobalFilter filter = new TenantHeaderGlobalFilter();

    @Test
    void replacesClientSuppliedTenantHeaderWithJwtClaim() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/orders")
                .header(TenantContext.HEADER_NAME, "attacker-tenant")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);
        AtomicReference<String> observed = new AtomicReference<>();

        run(filter, exchange, observed, authenticate("tenant-a"));

        assertThat(observed.get()).isEqualTo("tenant-a");
    }

    @Test
    void stripsTenantHeaderWhenNoTrustedIdentityExists() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/orders")
                .header(TenantContext.HEADER_NAME, "attacker-tenant")
                .build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);
        AtomicReference<String> observed = new AtomicReference<>();

        run(filter, exchange, observed, null);

        assertThat(observed.get()).isNull();
    }

    @Test
    void leavesTenantHeaderUnsetWhenJwtHasNoTenantClaim() {
        MockServerHttpRequest request = MockServerHttpRequest.get("/api/v1/orders").build();
        ServerWebExchange exchange = MockServerWebExchange.from(request);
        AtomicReference<String> observed = new AtomicReference<>();

        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("sub", "user-1")
                .build();

        run(filter, exchange, observed, new JwtAuthenticationToken(jwt));

        assertThat(observed.get()).isNull();
    }

    private void run(
            TenantHeaderGlobalFilter target,
            ServerWebExchange exchange,
            AtomicReference<String> observed,
            Authentication authentication) {
        Mono<Void> result = target.filter(
                exchange,
                current -> {
                    observed.set(current.getRequest().getHeaders()
                            .getFirst(TenantContext.HEADER_NAME));
                    return Mono.empty();
                });
        if (authentication != null) {
            result = result.contextWrite(
                    ReactiveSecurityContextHolder.withAuthentication(authentication));
        }
        result.block();
    }

    private Authentication authenticate(String tenantId) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("tenant_id", tenantId)
                .build();
        return new JwtAuthenticationToken(jwt);
    }
}
