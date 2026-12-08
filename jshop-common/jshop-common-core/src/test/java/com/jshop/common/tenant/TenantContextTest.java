package com.jshop.common.tenant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TenantContextTest {

    /// 每次都清理上下文，防止测试之间互相污染
    @AfterEach
    void clearContext() {
        TenantContext.clear();
    }

    @Test
    void returnsNullWhenNoTenantIsBound() {
        assertThat(TenantContext.get()).isNull();
    }

    @Test
    void bindsTenantToCurrentThread() {
        TenantContext.set("tenant-a");

        assertThat(TenantContext.get()).isEqualTo("tenant-a");
    }

    @Test
    void rejectsBlankTenantId() {
        assertThatThrownBy(() -> TenantContext.set("  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tenantId");
    }

    @Test
    void clearRemovesBoundTenant() {
        TenantContext.set("tenant-a");

        TenantContext.clear();

        assertThat(TenantContext.get()).isNull();
    }

    @Test
    void requireFailsWhenNoTenantIsBound() {
        assertThatThrownBy(TenantContext::require)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("tenant");
    }

    @Test
    void requireReturnsBoundTenant() {
        TenantContext.set("tenant-b");

        assertThat(TenantContext.require()).isEqualTo("tenant-b");
    }
}
