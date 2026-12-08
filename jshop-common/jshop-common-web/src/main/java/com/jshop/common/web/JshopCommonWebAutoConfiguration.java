package com.jshop.common.web;

import com.jshop.common.web.tenant.TenantIdFilter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

/*
把租户过滤器做成自动配置，业务服务不需要手动声明
 */
@AutoConfiguration
@ConditionalOnClass(name = "jakarta.servlet.Filter")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class JshopCommonWebAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TenantIdFilter tenantIdFilter() {
        return new TenantIdFilter();
    }
}
