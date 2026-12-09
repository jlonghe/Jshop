package com.jshop.common.security.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import com.jshop.common.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

class TenantClaimFilterTest {

    private final TenantClaimFilter filter = new TenantClaimFilter();

    @AfterEach
    void cleanup() {
        SecurityContextHolder.clearContext();
        TenantContext.clear();
    }

    @Test
    void acceptsMatchingTenantHeaderAndJwtClaim() throws Exception {
        TenantContext.set("tenant-a");
        authenticate("tenant-a");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/orders");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] invoked = {false};

        filter.doFilter(request, response, (req, res) -> invoked[0] = true);

        assertThat(invoked[0]).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void rejectsHeaderThatDoesNotMatchJwtClaim() throws Exception {
        TenantContext.set("tenant-a");
        authenticate("tenant-b");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/orders");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] invoked = {false};

        filter.doFilter(request, response, (req, res) -> invoked[0] = true);

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(invoked[0]).isFalse();
    }

    @Test
    void rejectsJwtWithoutTenantClaim() throws Exception {
        authenticateWithoutTenant();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/orders");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> { });

        assertThat(response.getStatus()).isEqualTo(403);
    }

    @Test
    void bindsTenantFromJwtWhenHeaderContextIsMissing() throws Exception {
        authenticate("tenant-c");
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/orders");
        MockHttpServletResponse response = new MockHttpServletResponse();
        String[] observed = new String[1];

        filter.doFilter(request, response, (req, res) -> observed[0] = TenantContext.get());

        assertThat(observed[0]).isEqualTo("tenant-c");
        assertThat(TenantContext.get()).isNull();
    }

    @Test
    void passesThroughWhenRequestIsNotAuthenticated() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] invoked = {false};

        filter.doFilter(request, response, (req, res) -> invoked[0] = true);

        assertThat(invoked[0]).isTrue();
    }

    private void authenticate(String tenantId) {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("tenant_id", tenantId)
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }

    private void authenticateWithoutTenant() {
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "none")
                .claim("sub", "user-1")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
    }
}
