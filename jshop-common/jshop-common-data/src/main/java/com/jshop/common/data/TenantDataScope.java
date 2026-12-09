package com.jshop.common.data;

import com.jshop.common.tenant.TenantContext;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * Defines the two supported data access scopes: the current tenant and an
 * explicitly requested platform-wide scope.
 */
public final class TenantDataScope {

    private static final ThreadLocal<Integer> PLATFORM_DEPTH = new ThreadLocal<>();

    private TenantDataScope() {
    }

    public static String requireTenant() {
        return TenantContext.require();
    }

    public static boolean isPlatformScope() {
        Integer depth = PLATFORM_DEPTH.get();
        return depth != null && depth > 0;
    }

    public static <T> T runAsPlatform(Supplier<T> action) {
        Objects.requireNonNull(action, "action must not be null");
        int previousDepth = currentDepth();
        PLATFORM_DEPTH.set(previousDepth + 1);
        try {
            return action.get();
        } finally {
            if (previousDepth == 0) {
                PLATFORM_DEPTH.remove();
            } else {
                PLATFORM_DEPTH.set(previousDepth);
            }
        }
    }

    public static void runAsPlatform(Runnable action) {
        Objects.requireNonNull(action, "action must not be null");
        runAsPlatform(() -> {
            action.run();
            return null;
        });
    }

    static void clearForTests() {
        PLATFORM_DEPTH.remove();
    }

    private static int currentDepth() {
        Integer depth = PLATFORM_DEPTH.get();
        return depth == null ? 0 : depth;
    }
}
