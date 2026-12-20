# ContiNew Cloud

[![CI](https://github.com/Jokerboozp/continew-cloud-backend/actions/workflows/ci.yml/badge.svg)](https://github.com/Jokerboozp/continew-cloud-backend/actions/workflows/ci.yml)

**ContiNew Cloud** 是基于 [ContiNew Admin 4.2.0](https://github.com/continew-org/continew-admin)（ContiNew Starter 2.17.0 / Spring Boot 3.5）构建的 **「保底座、拆业务」最小 Spring Cloud Alibaba 微服务架构**，全量采用 **PostgreSQL 16+** 数据库，完整保留 ContiNew 代码规范（Enforcer + Spotless + Checkstyle + SpotBugs 四道静态质量门禁）与 Starter 开发体验。

## 核心技术栈

| 分类 | 组件名称 | 版本 | 说明 |
| --- | --- | --- | --- |
| 运行基线 | JDK | 17 LTS（兼容 JDK 21） | 字节码基线 Java 17 |
| 构建工具 | Maven | 3.9+ | 继承 `style/ocn-checkstyle.xml` 等四道静态门禁 |
| 框架底座 | ContiNew Admin / Starter | 4.2.0 / 2.17.0 | 保留原生系统底座与 Starter 生态 |
| 基础框架 | Spring Boot | 3.5.16 | ContiNew Starter 2.17.0 原生对齐 |
| 微服务套件 | Spring Cloud | 2025.0.1 | Northfields 发布列车（支持 Gateway WebFlux 新前缀） |
| 阿里生态 | Spring Cloud Alibaba | 2025.0.0.0 | 内置 Nacos Client 3.0.3 + Sentinel 1.8.9 |
| 网关组件 | Spring Cloud Gateway | WebFlux | `spring-cloud-starter-gateway-server-webflux` |
| 服务调用 | OpenFeign + LoadBalancer | BOM 管理 | 统一透传 `Same-Token` / `X-Tenant-Id` / `Authorization` / `X-Trace-Id` |
| 认证鉴权 | Sa-Token | 1.45.0 | 网关 `SaReactorFilter` + 下游 `SaServletFilter` Same-Token 双向防绕过 |
| 持久层 | MyBatis-Plus + Liquibase | 3.5.17 | 全量 PostgreSQL 16+，独立分库 |
| 数据填充 | Crane4j + Caffeine + Redis | 2.10.0 | 字典直读 Redis，用户姓名 Caffeine 60s + 批量 Feign 免 N+1 |
| 接口文档 | SpringDoc + NextDoc4j | 1.4.1 / Gateway 1.2.0 | 网关统一聚合文档 `http://localhost:8000/doc.html` |
| 基础设施 | PostgreSQL 16 + Redis 7.4 + Nacos 3.0.3 | Docker Compose | 单机一键启动，无 MySQL 依赖 |

## 模块结构

```text
continew-cloud
├── pom.xml                           # 根父工程：BOM 锁定、四道静态质量门禁
├── style/                            # ContiNew 官方代码规范（Checkstyle / Spotless / SpotBugs）
├── continew-common                   # 公共基础层（严格隔离 WebFlux 与 Servlet 栈）
│   ├── continew-common-core          # 纯轻量：常量、CloudResult、DataPermissionContextDTO（供 Gateway + 全服务引入）
│   ├── continew-common-admin         # 原 ContiNew Admin 公共模块（供系统底座与插件零侵入复用）
│   ├── continew-common-web           # Servlet 微服务公共层：Same-Token 防绕过、租户/Trace 恢复、跨服务 Crane4j、异步批量日志
│   └── continew-common-feign         # OpenFeign 拦截器（Same-Token / 租户 / Token / TraceId 透传）与错误解码器
├── continew-api                      # 跨服务契约层（仅放 Feign Client、降级工厂与 DTO）
│   ├── continew-api-system           # RemoteUserApi / RemoteDictApi / RemoteTenantApi / RemoteLogApi
│   ├── continew-api-biz              # RemoteBizDemoApi 业务契约示例
│   └── continew-api-mulan            # 木兰低空业务跨服务契约（MulanAssetFeignClient / DroneBasicDTO）
├── continew-gateway                  # 独立网关服务 [8000]（纯 WebFlux + Sa-Token Reactor + NextDoc4j 聚合）
├── continew-system                   # 原 ContiNew Admin 系统核心域
├── continew-plugin                   # 原 ContiNew Admin 插件集合（open / tenant / schedule / generator）
├── continew-server                   # 系统底座启动服务 [8001]（Nacos 注册为 continew-system，暴露 /inner/**）
├── continew-modules                  # 独立演进的业务微服务目录
│   ├── continew-ai                   # Spring AI 对话服务 [8015]（多轮对话、SSE、Token 配额）
│   ├── biz-core-service              # 业务微服务模板 [8010]（PostgreSQL + Feign + Crane4j + 异步日志）
│   ├── mulan-asset                   # 木兰低空资源台账服务（机巢 / 无人机 / 载荷 / 飞手 / 航线 / 地标）
│   ├── mulan-airspace                # 木兰空域与电子围栏服务（PostGIS 空间索引与按月分区遥测）
│   ├── mulan-task                    # 木兰飞行任务与架次调度服务
│   └── mulan-iot                     # 木兰无人机物联接入服务
└── docker/                           # PostgreSQL 16 + Redis 7.4 + Nacos 3.0.3 编排与配置模板
```

## 快速开始

### 1. 启动基础设施（PostgreSQL 16 + Redis 7.4 + Nacos 3.0.3）

```bash
cd docker
docker compose up -d
```

PostgreSQL 启动后会自动初始化 `continew_system`（系统底座库）、`continew_biz`（业务模板库）、`continew_ai`（AI 对话库）及四个木兰业务库。如需启用 Nacos 共享配置，可将 `docker/nacos/` 下的 `application-common.yml` 与 `application-db.yml` 导入 Nacos 控制台（`http://127.0.0.1:8080`）。

### 2. 编译与四道静态门禁校验

```bash
# 全仓构建、单元测试 + Enforcer / Spotless / Checkstyle / SpotBugs 校验
mvn verify

# 如遇格式检查不通过，一键自动格式化修复
mvn compile -Pformat
```

### 3. 启动顺序

1. `continew-server`（系统底座，端口 `8001`，Nacos 服务名 `continew-system`）
2. `biz-core-service`（业务微服务模板，端口 `8010`，Nacos 服务名 `biz-core-service`）
3. `continew-gateway`（统一网关入口，端口 `8000`，聚合文档 `http://localhost:8000/doc.html`）
4. [continew-ai](docs/AI_CHAT.md)（可选，端口 `8015`，通过 `/api/ai/**` 访问，支持本地模拟模型）

## 配套文档与学习计划

- 配套前端仓库：[continew-cloud-front](https://github.com/Jokerboozp/continew-cloud-front)
- [AGENTS.md](AGENTS.md)：AI 编程规范与架构红线
- [10 周微服务实战冲刺计划](docs/CONTINEW_CLOUD_10WEEK_SPRINT_PLAN.md)（含 [滴答清单 CSV](docs/dida365_continew_cloud_10week_plan.csv) 与 [按周任务清单（无固定日期）](docs/study_plan_continew_cloud_10week_plain.txt)）

## 许可证

本项目的原创内容采用 [MITNC-1.0（MIT + NO CLAUDE）](LICENSE)。该协议对 Anthropic 及其关联方等设有限制，详见第 2 条。

ContiNew Admin 的上游代码保留 [Apache-2.0 许可证及版权声明](LICENSES/Apache-2.0.txt)。另有许可声明的文件和第三方组件遵循各自的许可证。
