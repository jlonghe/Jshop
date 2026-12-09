package com.jshop.common.security.tenant;

import com.jshop.common.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Verifies that the service-level tenant header agrees with the authenticated
 * JWT tenant claim.
 */
@Order(-90)
public class TenantClaimFilter extends OncePerRequestFilter {

    static final String TENANT_CLAIM = "tenant_id";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            filterChain.doFilter(request, response);
            return;
        }

        String claimTenant = jwtAuthentication.getToken().getClaimAsString(TENANT_CLAIM);
        if (claimTenant == null || claimTenant.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "JWT is missing the " + TENANT_CLAIM + " claim");
            return;
        }
        claimTenant = claimTenant.trim();

        String contextTenant = TenantContext.get();
        if (contextTenant != null && !contextTenant.equals(claimTenant)) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Tenant header does not match the JWT tenant claim");
            return;
        }

        boolean boundHere = contextTenant == null;
        if (boundHere) {
            TenantContext.set(claimTenant);
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            if (boundHere) {
                TenantContext.clear();
            }
        }
    }
}
