# Jshop Platform

多租户跨境 B2C 电商平台的基础工程。当前阶段已经完成网关、认证接入、租户上下文、JWT 租户校验和用户服务参考实现，后续继续补齐商家、商品、订单、支付和跨境税务等领域服务。

## 技术栈

| 组件 | 当前版本或用途 |
|---|---|
| JDK | Java 21 LTS |
| 构建工具 | Maven 3.10.2 |
| 基础框架 | Spring Boot 4.0.10 |
| 微服务基础 | Spring Cloud 2025.1.5 |
| API 网关 | Spring Cloud Gateway 5.0.5，WebFlux |
| Web 服务 | Spring MVC / Tomcat 11 |
| 安全 | Spring Security、OAuth2 Resource Server |
| 身份平台 | Keycloak，规划中，尚未实际部署 |
| 测试 | JUnit 5、AssertJ、Spring Boot Test |
| 数据访问 | MySQL + MyBatis，规划中，尚未接入 |

项目根 [pom.xml](pom.xml) 统一管理版本，所有模块统一使用 Java 21。

## 项目结构

```text
jshop-platform
├── pom.xml
├── README.md
├── jshop-common
│   ├── pom.xml
│   ├── jshop-common-core
│   ├── jshop-common-web
│   ├── jshop-common-security
│   └── jshop-common-data
├── jshop-gateway
├── jshop-auth-service
└── jshop-user-service
```

## 模块说明

| 模块 | 作用 |
|---|---|
| `jshop-common-core` | 提供 `TenantContext`，保存当前线程的租户标识，不依赖 Spring Web |
| `jshop-common-web` | 提供 Servlet 服务的租户请求头校验与上下文透传 `TenantIdFilter` |
| `jshop-common-security` | 提供 JWT Resource Server 配置，校验 JWT 租户 claim 与服务租户头是否一致 |
| `jshop-common-data` | 提供当前租户访问和显式平台数据范围的边界，后续接入 MyBatis 租户拦截 |
| `jshop-gateway` | 统一入口、路由、JWT 认证、租户头清洗与可信租户头重建 |
| `jshop-auth-service` | 对前端提供 Keycloak 连接配置，不自行实现账号密码和 Token 签发 |
| `jshop-user-service` | 当前用户服务参考实现，提供租户回显接口 |

## 模块依赖关系

内部依赖关系如下：

```text
jshop-user-service
└── jshop-common-web
    └── jshop-common-core

jshop-gateway
└── jshop-common-core

jshop-common-security
└── jshop-common-core

jshop-common-data
└── jshop-common-core
```

`jshop-auth-service` 当前没有内部模块依赖，保持为独立平台服务。

## 运行时服务

| 服务 | 端口 | 说明 |
|---|---:|---|
| `jshop-gateway` | 8080 | API 网关 |
| `jshop-auth-service` | 9090 | Keycloak 接入配置 |
| `jshop-user-service` | 8081 | 用户服务参考实现 |

## 请求链路

```mermaid
flowchart TD
    CLIENT["客户端"] --> GW["Gateway :8080"]
    GW -->|"/api/v1/auth/**"| AUTH["Auth Service :9090"]
    GW -->|"/api/v1/tenant/**"| TENANT["租户过滤器"]
    TENANT -->|"有可信 JWT"| INJECT["根据 tenant_id claim 写入 X-Tenant-Id"]
    INJECT --> USER["User Service :8081"]
    USER --> CTX["TenantContext"]
    CTX --> RESULT["返回 tenantId"]
    TENANT -->|"local 模式或无可信 JWT"| STRIP["剥离 X-Tenant-Id"]
    STRIP --> USER
    USER --> REJECT["返回 400"]
```

当前本地验证链路中，认证服务可以直接访问，也可以经网关访问；用户服务业务接口必须带租户头。网关在本地模式下仍会剥离客户端伪造的租户头，因此不能通过网关绕过租户边界。

## 构建与测试

执行完整测试：

```powershell
mvn clean test
```

只编译：

```powershell
mvn clean compile
```

打包可执行服务：

```powershell
mvn clean package -DskipTests
```

当前共有 30 个测试，覆盖租户上下文、过滤器、JWT 租户校验、数据访问边界、网关启动、认证服务配置和用户服务 HTTP 接口。

## 在 IDEA 中启动

### 1. 配置 JDK

`File → Project Structure → Project`：

- Project SDK：JDK 21
- Language level：21

### 2. 配置 Maven

`Settings → Build, Execution, Deployment → Build Tools → Maven`：

- Maven home：本机 Maven 3.10.2，或 IDEA 自带的 Maven
- User settings file：`C:\Users\Administrator\.m2\settings.xml`
- Local repository：`C:\Users\Administrator\.m2\repository`

### 3. 启动服务

依次运行以下启动类：

```text
jshop-auth-service/src/main/java/com/jshop/auth/AuthServiceApplication.java
jshop-user-service/src/main/java/com/jshop/user/UserServiceApplication.java
jshop-gateway/src/main/java/com/jshop/gateway/GatewayApplication.java
```

网关在没有 Keycloak 时必须使用 `local` profile：

- IDEA Ultimate：Run/Debug Configurations → Spring Boot → GatewayApplication → Active profiles 填 `local`
- IDEA Community：Program arguments 添加 `--spring.profiles.active=local`

配置位置：

- [Gateway 正式配置](jshop-gateway/src/main/resources/application.yml)
- [Gateway 本地配置](jshop-gateway/src/main/resources/application-local.yml)

## 使用 Jar 启动

先打包：

```powershell
mvn clean package -DskipTests
```

分别启动三个服务：

```powershell
java -jar "jshop-auth-service\target\jshop-auth-service-0.1.0-SNAPSHOT.jar"
java -jar "jshop-user-service\target\jshop-user-service-0.1.0-SNAPSHOT.jar"
java -jar "jshop-gateway\target\jshop-gateway-0.1.0-SNAPSHOT.jar" --spring.profiles.active=local
```

建议先启动认证服务和用户服务，再启动网关。

## 手工验证

认证配置直连：

```powershell
curl.exe http://localhost:9090/api/v1/auth/config
```

经网关访问认证配置：

```powershell
curl.exe http://localhost:8080/api/v1/auth/config
```

网关健康检查：

```powershell
curl.exe http://localhost:8080/actuator/health
```

用户服务直连，需要租户头：

```powershell
curl.exe -H "X-Tenant-Id: tenant-a" http://localhost:8081/api/v1/tenant/echo
```

经网关访问业务接口：

```powershell
curl.exe -H "X-Tenant-Id: tenant-a" http://localhost:8080/api/v1/tenant/echo
```

本地模式预期结果：

| 请求 | 预期结果 |
|---|---|
| 认证服务配置直连 | 200 |
| 认证服务配置经网关 | 200 |
| 网关健康检查 | 200，`status=UP` |
| 用户服务带租户头直连 | 200，返回 `tenantId` |
| 网关业务接口带租户头 | 400，因为本地模式没有可信 JWT |

## 网关安全模式

### 本地模式

用于本地开发，不需要 Keycloak：

```powershell
java -jar "jshop-gateway\target\jshop-gateway-0.1.0-SNAPSHOT.jar" --spring.profiles.active=local
```

该模式关闭网关认证，但仍会移除客户端传入的 `X-Tenant-Id`。因此通过网关访问业务服务会得到 400，这是预期的安全行为。

### 正式模式

正式模式默认开启 JWT 校验。启动前同时配置认证签发方：

```powershell
$env:JSHOP_SECURITY_ENABLED = "true"
$env:SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI = "http://localhost:8180/realms/jshop"
```

认证配置默认值：

```text
issuerUri: http://localhost:8180/realms/jshop
clientId:  jshop-web
```

正式模式下，网关只接受有效 JWT，并从 JWT 的 `tenant_id` claim 重建下游租户头。

## 环境变量

| 环境变量 | 默认值 | 作用 |
|---|---|---|
| `JSHOP_SECURITY_ENABLED` | `true` | 是否开启网关 JWT 校验 |
| `SPRING_SECURITY_OAUTH2_RESOURCESERVER_JWT_ISSUER_URI` | 无 | 网关和下游服务使用的 JWT issuer |
| `JSHOP_AUTH_ISSUER_URI` | `http://localhost:8180/realms/jshop` | 认证服务返回给前端的 Keycloak issuer |
| `JSHOP_AUTH_CLIENT_ID` | `jshop-web` | 认证服务返回给前端的客户端 ID |
| `JSHOP_USER_SERVICE_URI` | `http://localhost:8081` | 网关到用户服务的地址 |
| `JSHOP_AUTH_SERVICE_URI` | `http://localhost:9090` | 网关到认证服务的地址 |

## 测试覆盖

| 模块 | 测试数 | 覆盖内容 |
|---|---:|---|
| `jshop-common-core` | 6 | 租户上下文设置、读取、清理、异常 |
| `jshop-common-web` | 5 | 租户头校验、过滤、清理 |
| `jshop-common-security` | 5 | JWT 租户 claim 与租户头一致性 |
| `jshop-common-data` | 6 | 当前租户和平台级数据范围 |
| `jshop-gateway` | 4 | 租户头重建、网关启动和本地路由 |
| `jshop-auth-service` | 1 | Keycloak 配置接口 |
| `jshop-user-service` | 3 | 租户回显、缺失租户头和健康检查 |

## 当前限制

- Keycloak 尚未部署，无法测试真实登录和 Token 签发。
- `jshop-common-security` 尚未接入 `jshop-user-service`，用户服务目前只校验租户头。
- `jshop-common-data` 尚未接入 MySQL/MyBatis，数据库租户隔离还没有落地。
- 尚未实现商家、商品、库存、订单、支付、履约和跨境税务服务。
- 尚未加入 Dockerfile、Kubernetes 清单、Redis、RocketMQ 和 Elasticsearch。

## 仓库

GitHub 仓库地址：

```text
https://github.com/jlonghe/Jshop
```
