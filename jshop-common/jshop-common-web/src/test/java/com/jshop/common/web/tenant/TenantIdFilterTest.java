package com.jshop.common.web.tenant;

import static org.assertj.core.api.Assertions.assertThat;

import com.jshop.common.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class TenantIdFilterTest {

    private final TenantIdFilter filter = new TenantIdFilter();

    @AfterEach
    void clearContext() {
        TenantContext.clear();
    }

    @Test
    void exposesTenantToTheRequestDuringFilterChain() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        request.addHeader(TenantContext.HEADER_NAME, "tenant-a");
        MockHttpServletResponse response = new MockHttpServletResponse();
        String[] observed = new String[1];

        filter.doFilter(request, response, (req, res) -> observed[0] = TenantContext.get());

        assertThat(observed[0]).isEqualTo("tenant-a");
        assertThat(TenantContext.get()).isNull();
    }

    @Test
    void rejectsBusinessRequestWithoutTenantHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] invoked = {false};

        filter.doFilter(request, response, (req, res) -> invoked[0] = true);

        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(invoked[0]).isFalse();
        assertThat(TenantContext.get()).isNull();
    }

    @Test
    void ignoresPathsOutsideApiPrefix() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/actuator/health");
        MockHttpServletResponse response = new MockHttpServletResponse();
        boolean[] invoked = {false};

        filter.doFilter(request, response, (req, res) -> invoked[0] = true);

        assertThat(invoked[0]).isTrue();
        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    void trimsTenantHeaderValue() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/products");
        request.addHeader(TenantContext.HEADER_NAME, "  tenant-c  ");
        MockHttpServletResponse response = new MockHttpServletResponse();
        String[] observed = new String[1];

        filter.doFilter(request, response, (req, res) -> observed[0] = TenantContext.get());

        assertThat(observed[0]).isEqualTo("tenant-c");
    }

    @Test
    void rejectsWhitespaceOnlyTenantHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/orders");
        request.addHeader(TenantContext.HEADER_NAME, "   ");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
        });

        assertThat(response.getStatus()).isEqualTo(400);
    }
}
