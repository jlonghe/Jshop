package com.jshop.gateway.tenant;

import com.jshop.common.tenant.TenantContext;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Removes any client-supplied tenant header and rebuilds it from the trusted JWT.
 */
@Component
public class TenantHeaderGlobalFilter implements GlobalFilter, Ordered {

    static final String TENANT_CLAIM = "tenant_id";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerWebExchange sanitized = withoutTenantHeader(exchange);
        return ReactiveSecurityContextHolder.getContext()
                .map(context -> context.getAuthentication())
                .filter(JwtAuthenticationToken.class::isInstance)
                .cast(JwtAuthenticationToken.class)
                .flatMap(authentication -> Mono.justOrEmpty(
                        authentication.getToken().getClaimAsString(TENANT_CLAIM)))
                .filter(StringUtils::hasText)
                .map(String::trim)
                .map(tenantId -> withTenantHeader(sanitized, tenantId))
                .defaultIfEmpty(sanitized)
                .flatMap(chain::filter);
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 20;
    }

    private ServerWebExchange withoutTenantHeader(ServerWebExchange exchange) {
        return exchange.mutate()
                .request(exchange.getRequest().mutate()
                        .headers(headers -> headers.remove(TenantContext.HEADER_NAME))
                        .build())
                .build();
    }

    private ServerWebExchange withTenantHeader(
            ServerWebExchange exchange, String tenantId) {
        return exchange.mutate()
                .request(exchange.getRequest().mutate()
                        .headers(headers ->
                                headers.set(TenantContext.HEADER_NAME, tenantId))
                        .build())
                .build();
    }
}
