package com.jshop.user.api;

import com.jshop.common.tenant.TenantContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tenant")
public class TenantEchoController {

    @GetMapping("/echo")
    public TenantEchoResponse echo() {
        return new TenantEchoResponse(TenantContext.require());
    }

    public record TenantEchoResponse(String tenantId) {
    }
}
