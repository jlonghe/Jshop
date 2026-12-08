package com.jshop.common.web.tenant;

import com.jshop.common.tenant.TenantContext;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Requires and propagates the tenant header for business API requests.
 */
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class TenantIdFilter extends OncePerRequestFilter {

    static final String API_PATH_PREFIX = "/api/";

    /**
     * Decide which requests need to be blocked
     * @param request current HTTP request
     * @return true or false
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !requestPath(request).startsWith(API_PATH_PREFIX);
    }

    /// 租户绑定和清理
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String tenantId = request.getHeader(TenantContext.HEADER_NAME);
        if (tenantId == null || tenantId.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Missing required header: " + TenantContext.HEADER_NAME);
            return;
        }

        TenantContext.set(tenantId.trim());
        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private String requestPath(HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        String contextPath = request.getContextPath();
        return contextPath.isEmpty() ? requestUri : requestUri.substring(contextPath.length());
    }
}
