package com.jshop.common.data;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.jshop.common.tenant.TenantContext;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class TenantDataScopeTest {

    @AfterEach
    void reset() {
        TenantContext.clear();
        TenantDataScope.clearForTests();
    }

    @Test
    void requiresTenantFromCurrentContext() {
        TenantContext.set("tenant-a");

        assertThat(TenantDataScope.requireTenant()).isEqualTo("tenant-a");
    }

    @Test
    void rejectsAccessWithoutTenantContext() {
        assertThatThrownBy(TenantDataScope::requireTenant)
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("tenant");
    }

    @Test
    void enablesPlatformScopeOnlyInsideExplicitBlock() {
        assertThat(TenantDataScope.isPlatformScope()).isFalse();

        boolean observedInside = TenantDataScope.runAsPlatform(TenantDataScope::isPlatformScope);

        assertThat(observedInside).isTrue();
        assertThat(TenantDataScope.isPlatformScope()).isFalse();
    }

    @Test
    void restoresPlatformScopeAfterFailure() {
        assertThatThrownBy(() -> TenantDataScope.runAsPlatform(() -> {
            throw new IllegalStateException("boom");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(TenantDataScope.isPlatformScope()).isFalse();
    }

    @Test
    void keepsNestedPlatformScopesBalanced() {
        boolean[] inner = {false};

        TenantDataScope.runAsPlatform(() -> {
            TenantDataScope.runAsPlatform(() -> inner[0] = TenantDataScope.isPlatformScope());
            assertThat(TenantDataScope.isPlatformScope()).isTrue();
        });

        assertThat(inner[0]).isTrue();
        assertThat(TenantDataScope.isPlatformScope()).isFalse();
    }

    @Test
    void platformScopeIsNotInheritedByOtherThreads() throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            TenantDataScope.runAsPlatform(() -> { });

            Boolean observed = executor.submit(TenantDataScope::isPlatformScope).get();

            assertThat(observed).isFalse();
        } finally {
            executor.shutdownNow();
        }
    }
}
