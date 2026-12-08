# Jshop Platform

多租户跨境 B2C 电商平台的基础工程。

当前骨架包含：

- Java 21 + Spring Boot 4.0.10 + Spring Cloud 2025.1.5 的 Maven 多模块版本矩阵
- 租户上下文 `TenantContext`
- 业务接口租户请求头校验与上下文透传 `TenantIdFilter`
- 最小可运行的 `jshop-user-service` 参考服务

## 本地构建

```powershell
mvn test
```

## 本地运行

```powershell
mvn -pl jshop-user-service -am spring-boot:run
```

服务默认监听 `8081`。业务接口需要携带租户请求头：

```powershell
curl.exe -H "X-Tenant-Id: tenant-a" http://localhost:8081/api/v1/tenant/echo
```

健康检查不需要租户请求头：

```powershell
curl.exe http://localhost:8081/actuator/health
```
