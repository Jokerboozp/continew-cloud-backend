# 木兰低空平台后端

基于 Spring Cloud Alibaba 的微服务后端工程，采用 PostgreSQL 16+ / PostGIS、Redis、Nacos 与 Sa-Token 构建。

## 核心技术栈

| 分类 | 组件名称 | 版本 | 说明 |
| --- | --- | --- | --- |
| 运行基线 | JDK | 17 LTS（兼容 JDK 21） | 字节码基线 Java 17 |
| 构建工具 | Maven | 3.9+ | Enforcer + Spotless + Checkstyle + SpotBugs 静态门禁 |
| 基础框架 | Spring Boot | 3.5.16 | 核心运行框架 |
| 微服务套件 | Spring Cloud | 2025.0.1 | WebFlux 网关与服务治理 |
| 阿里生态 | Spring Cloud Alibaba | 2025.0.0.0 | Nacos Client 3.0.3 + Sentinel 1.8.9 |
| 网关组件 | Spring Cloud Gateway | WebFlux | 统一入口、鉴权、限流与聚合文档 |
| 服务调用 | OpenFeign + LoadBalancer | BOM 管理 | 透传 `Same-Token` / `X-Tenant-Id` / `Authorization` / `X-Trace-Id` |
| 认证鉴权 | Sa-Token | 1.45.0 | 网关与下游服务双向防绕过 |
| 持久层 | MyBatis-Plus + Liquibase | 3.5.17 | 全量 PostgreSQL 16+ / PostGIS，独立分库 |
| 接口文档 | SpringDoc + NextDoc4j | 1.4.1 / Gateway 1.2.0 | 网关统一聚合文档 `http://localhost:8000/doc.html` |
| 基础设施 | PostgreSQL 16 + Redis 7.4 + Nacos 3.0.3 | Docker Compose | 单机一键启动 |

## 快速开始

### 1. 启动基础设施

```bash
cd docker
docker compose up -d
```

### 2. 编译与校验

```bash
# 完整构建、单元测试与静态门禁校验
./mvnw verify -T 4

# 自动修复代码格式
./mvnw test-compile -Pformat -T 4
```

### 3. 启动顺序

1. 系统服务（端口 `8001`）
2. 网关服务（端口 `8000`，聚合文档 `http://localhost:8000/doc.html`）
3. `mulan-*` 低空业务微服务（按需启动）
4. AI 对话服务（可选，端口 `8015`）
