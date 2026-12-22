# AGENTS.md

本文件为在 `continew-cloud` 仓库中工作的 AI 编程智能体（Claude Code、Codex、Cursor、Antigravity 等）提供工程规范与架构红线指引。所有架构判断、类名、配置键与命令均以本仓库实际代码为唯一事实源。

## AI 贡献准则

- **严格遵守技术栈隔离（最高红线）**：`continew-gateway` 是纯 WebFlux 响应式网关，**严禁**引入 `continew-common-web`、`continew-common-admin`、`spring-boot-starter-web`、MyBatis-Plus 或任何 JDBC 驱动；网关仅允许依赖 `continew-common-core`。
- **严禁跨库直连与循环调 Feign**：业务微服务各自维护独立 PostgreSQL 库，禁止直连 `continew_system` 或其他服务的数据库；禁止在 `for` / `stream` 循环内逐条调用 OpenFeign（必须走批量接口或 Redis / Caffeine 缓存）。
- **第三方依赖版本不由子模块管理**：所有第三方依赖版本统一由父 POM（`top.continew.starter:continew-starter:2.17.0`）与根 POM `dependencyManagement`（Spring Cloud `2025.0.1`、Spring Cloud Alibaba `2025.0.0.0`、NextDoc4j Gateway `1.2.0`）供给，禁止在子模块 POM 中硬编码版本号。
- **内部模块依赖统一写 `${project.groupId}`**：子模块依赖内部构件时 groupId 一律使用 `${project.groupId}`，版本由根 POM `dependencyManagement`（`${revision}`）统一供给；`<parent>` 与项目自身坐标保持字面量。
- **新增模块必须在两处注册**：对应父目录 POM 的 `<modules>`，以及根 POM 的 `<dependencyManagement>`；若为对外提供接口的新业务微服务，需同步在 `continew-gateway/src/main/resources/application.yml` 增加路由、在 `docker/postgres/init/01-init-databases.sql` 增加建库语句，并在 `docker/nacos/` 提供配置模板。
- **数据库结构变更必须走 Liquibase（全量 PostgreSQL 16+ / PostGIS）**：系统底座脚本位于 `continew-server/src/main/resources/db/changelog/postgresql/`；各业务微服务脚本位于各自模块的 `src/main/resources/db/changelog/`，禁止手工改库不留脚本。
- **禁止硬编码敏感凭据**：密码、JWT 密钥、AK/SK 等不得硬编码进源码或生产配置。生产环境配置一律使用无默认值的环境变量占位符（如 `${DB_PWD}`、`${REDIS_PWD}`、`${NACOS_PWD}`）；本地 `dev` 配置可保留开发默认值以便开箱启动。
- **优先使用注解驱动（能用注解就用注解）**：在自定义业务模块与云扩展模块中，凡是 Spring / Jakarta / 框架已提供标准注解的能力，一律优先用注解声明而非手写样板或硬编码获取：
  - 依赖注入与配置绑定优先使用 `@Resource`（或 `@Autowired`）、`@Value`、`@ConfigurationProperties`，不再使用 `@RequiredArgsConstructor` + `private final` 样板写法，禁止保留无 `final` 字段的空 `@RequiredArgsConstructor`；
  - Bean 注册、生命周期、参数校验、事务、异步、定时、事件监听、鉴权、幂等、分布式锁、字段填充等能力，优先使用 `@Component` / `@Service` / `@PostConstruct` / `@Validated` / `@Transactional` / `@Async` / `@Scheduled` / `@EventListener` / `@SaCheckPermission` / `@Idempotent` / `@DistributedLock` / `@AutoOperate` 等声明式注解，避免不必要的手动 `new` 装配或 `SpringUtil.getBean(...)`；
  - 仅枚举类、普通值对象/实体，以及需按条件装配或动态传参的 `@AutoConfiguration` `@Bean` 工厂和单测直构类保留构造器。
- **只做外科手术式改动**：除非明确要求，不对 `continew-system`、`continew-plugin`、`continew-common-admin` 中的 ContiNew 原生底座代码做无关重构。

## 项目概述

**ContiNew Cloud** 是基于 ContiNew Admin 4.2.0（`continew-starter:2.17.0` / Spring Boot `3.5.16`）构建的 **「保底座、拆业务」最小 Spring Cloud Alibaba 微服务架构**，全量采用 **PostgreSQL 16+ / PostGIS**，包含系统底座、统一网关、Spring AI 对话服务以及木兰低空平台 4 个业务微服务。

- **当前版本**：`1.0.0`（`${revision}` 统一管理）
- **主分支**：`main`
- **运行与编译基线**：JDK 17 LTS（字节码上限 17，兼容 JDK 21 运行）
- **构建工具**：Maven 3.9+（项目根目录自带 `./mvnw` / `mvnw.cmd`）
- **核心套件**：Spring Boot `3.5.16` | Spring Cloud `2025.0.1` | Spring Cloud Alibaba `2025.0.0.0`（Nacos Client `3.0.3` / Sentinel `1.8.9`）| Sa-Token `1.45.0` | MyBatis-Plus `3.5.17` | Crane4j `2.10.0` | Redisson `3.52.0` | NextDoc4j `1.4.1`（Gateway `1.2.0`）

## 核心架构与 23 模块拓扑

根 `pom.xml` 通过 `flatten-maven-plugin` 统一解析 `${revision}`，全仓按「公共层 → 契约层 → 网关 / 系统底座 / 业务微服务」自底向上分层：

| 模块 | 端口 / 服务名 | 职责与边界 |
| :--- | :--- | :--- |
| `continew-common/continew-common-core` | 库模块 | 纯轻量核心（零 WebMVC / MP 依赖）：`CloudHeaderConstants`、`CloudServiceConstants`、`CloudResult`、`DataPermissionContextDTO` |
| `continew-common/continew-common-admin` | 库模块 | 原 ContiNew Admin 公共基类与工具（`BaseController` / `BaseDO` / `BaseService` / `common.api` 等），供系统底座、插件与复用 CRUD 基类的业务模块引入 |
| `continew-common/continew-common-web` | 库模块 | Servlet 微服务公共自动配置：Same-Token 防绕过、`CloudContextFilter`、零 RPC 数据权限、跨服务 Crane4j 容器、异步批量日志、`@Idempotent`、`@DistributedLock` |
| `continew-common/continew-common-feign` | 库模块 | OpenFeign 统一配置：`FeignContextInterceptor`（透传 `Same-Token` / `X-Tenant-Id` / `Authorization` / `X-Trace-Id`）与 `FeignErrorDecoder` |
| `continew-api/continew-api-system` | 契约模块 | 系统底座内部 Feign 契约（`RemoteUserApi` / `RemoteDictApi` / `RemoteLogApi` / `RemoteAiAccessApi`）、DTO 与 FallbackFactory |
| `continew-api/continew-api-mulan` | 契约模块 | 木兰低空业务域跨服务契约（`MulanAssetFeignClient`、`DroneBasicDTO`、`MulanEventTopics` MQ 主题规范） |
| `continew-gateway` | `8000` / `continew-gateway` | 纯 WebFlux 统一入口：Sa-Token Reactor 鉴权、`/inner/**` 公网拦截、TraceId 与 Same-Token 注入、Redis 令牌桶限流、全局 JSON 异常处理、NextDoc4j 聚合文档 |
| `continew-system` + `continew-plugin/*` | 库模块 | 原 ContiNew Admin 核心域（auth / system）与 4 个插件（open / tenant / schedule / generator） |
| `continew-server` | `8001` / `continew-system` | 系统底座可执行服务：Nacos 注册、暴露 `/inner/user` / `/inner/dict` / `/inner/log` / `/inner/ai/principal`、提供 `DataPermissionSessionSyncService` |
| `continew-modules/continew-ai` | `8015` / `continew-ai` | Spring AI 1.1.8、普通与流式对话、历史和额度（库 `continew_ai`）。由 `RemoteAiAccessApi` 核验身份，先完成鉴权再调用模型。 |
| `continew-modules/mulan-asset` | `mulan-asset` | 木兰低空资源台账微服务（机巢 / 无人机 / 载荷 / 飞手 / 航线 / 地标，库 `mulan_asset`） |
| `continew-modules/mulan-airspace` | `mulan-airspace` | 木兰空域管理与电子围栏微服务（PostGIS 空间索引与遥测分区，库 `mulan_airspace`） |
| `continew-modules/mulan-task` | `mulan-task` | 木兰飞行任务与架次调度微服务（库 `mulan_task`） |
| `continew-modules/mulan-iot` | `mulan-iot` | 木兰无人机物联接入微服务（库 `mulan_iot`） |

## 五大核心微服务机制（改动前必读）

1. **网关路由与防绕过（Gateway WebFlux + Same-Token 双向校验）**
   - Spring Cloud `2025.0.x` 必须使用新前缀 `spring.cloud.gateway.server.webflux.*`（旧 `spring.cloud.gateway.routes` 会静默失效），并保持 `discovery.locator.enabled: false`。
   - 网关 3 个全局过滤器按顺序执行：`InnerPathBlockGlobalFilter`（最高优先级，直接 403 拦截所有公网 `/inner/**` 请求）→ `TraceIdGlobalFilter`（生成/透传 `X-Trace-Id`）→ `SameTokenGlobalFilter`（清除客户端伪造头并注入合法 `SaSameUtil.getToken()`）。
   - 下游 Servlet 微服务由 `CloudWebAutoConfiguration` 自动注册 `SaServletFilter` 强制校验 `SaSameUtil.checkCurrentRequestToken()`（可通过 `continew.cloud.web.same-token-enabled` 控制）。内部 Feign 接口统一以 `/inner/**` 开头并标注 `@SaIgnore` + `@Hidden`（豁免用户登录拦截，但受 Same-Token 强制保护）。身份校验接口 `/inner/ai/principal` 是例外，禁止加 `@SaIgnore`。

2. **跨服务上下文透传与防线程池污染**
   - 发起方：`FeignContextInterceptor` 自动注入 `Same-Token`、`X-Tenant-Id`（取 `TenantContextHolder.getTenantId()`）、`Authorization`、`X-Trace-Id`。
   - 接收方：`CloudContextFilter`（`Ordered.HIGHEST_PRECEDENCE + 10`）从请求头恢复 `TenantContext` 与 `MDC(traceId)`，并在 `finally` 中**强制调用 `TenantContextHolder.clear()` 与 `MDC.remove("traceId")`**，杜绝 Tomcat 线程池复用导致的跨租户串号。

3. **零 RPC 数据权限与免 N+1 Crane4j**
   - 数据权限：`continew-server` 通过 `DataPermissionSessionSyncService` 将 `DataPermissionContextDTO`（角色范围与可见部门集合）同步至共享 Sa-Token Redis Session；业务微服务通过 `CloudRedisDataPermissionProvider` 直接读取 Redis 完成 SQL 拦截。
   - 字典翻译：`RedisDictContainer`（容器名 `RedisDict`）优先直读共享 Redis 键 `sys:dict:{code}`，未命中时回源 `RemoteDictApi` 并回填缓存。
   - 用户姓名填充：`RemoteUserNameContainer`（容器名 `RemoteUserName`）采用 Caffeine 本地缓存（默认 60s）+ `POST /inner/user/names` 批量 Feign，单页 100 条记录最多触发 1 次批量调用。

4. **分布式操作日志、幂等防重与分布式锁**
   - 操作日志：`continew-server` 保留本地 `DatabaseLogDao`；业务微服务自动装配 `AsyncRemoteLogDao`，通过有界队列 + 后台定时线程批量上报至 `POST /inner/log/batch`。
   - 幂等与锁：业务接口可直接使用 `@Idempotent`（支持 `X-Idempotency-Key` 头与 SpEL）与 `@DistributedLock`（Redisson 互斥锁，支持看门狗自动续期），由 `CloudWebAutoConfiguration` 在存在 `RedissonClient` 时自动启用。

5. **Nacos 3.x 分层配置（禁止 `bootstrap.yml`）**
   - 全部服务通过 `application.yml` 中的 `spring.config.import` 按序加载：`optional:nacos:application-common.yml` → `optional:nacos:application-db.yml` → `optional:nacos:${spring.application.name}.yml`。
   - 基础设施一键编排见 `docker/docker-compose.yml`（`postgis/postgis:16-3.4-alpine` + `redis:7.4-alpine` + `nacos/nacos-server:v3.0.3` 单机模式），Nacos 模板见 `docker/nacos/`。

### 分层目录约定

新增或修改业务微服务时遵循统一分层：

| 子包 | 职责 |
| :--- | :--- |
| `controller` | 对外 REST API（及 `/inner/**` 内部 Feign 提供端 Controller） |
| `service` / `service.impl` | 业务接口与实现 |
| `mapper` | MyBatis-Plus Mapper（XML 放 `src/main/resources/mapper/`） |
| `model.entity` / `query` / `req` / `resp` | 实体 / 查询 / 请求 / 响应 |
| `enums` / `constant` / `util` / `config` | 枚举 / 常量 / 工具 / 配置 |
| `container` | Crane4j 自定义容器 |

## 构建、验证与提交前门禁

```bash
# 完整构建与四道静态门禁 + 全量单元测试（提交 Java/POM 改动前必须通过）
./mvnw verify -T 4

# 自动修复代码格式（被 Spotless 拦截时使用：格式化 -> 清理无用 import -> 补 License Header）
./mvnw test-compile -Pformat -T 4

# 仅验证单个模块及其上游依赖
./mvnw -pl :continew-gateway -am verify

# 清理构建产物与 .flattened-pom.xml
./mvnw clean
```

### 四道静态质量门禁（全仓强制生效）

提交 Java 源码或 POM 变更前，**必须**确保 `./mvnw verify` 全绿通过：

1. **Enforcer**（`validate`）：Maven `[3.9, 4)`、JDK `17+`、禁止 POM 重复依赖版本、依赖字节码上限 Java 17。
2. **Spotless**（`validate`）：基于 `style/ocn-eclipse-formatter.xml` 强制 4 空格缩进、100 字符行宽、清理无用 import、去除行尾空白、为直接以 `package` 开头的原创 Java 文件补齐 MITNC-1.0 文件头。
3. **Checkstyle**（`validate`）：基于 `style/ocn-checkstyle.xml`（阿里巴巴 P3C 语义规则）检查源码与测试源码，校验 MITNC-1.0 和 Apache-2.0 两种文件头。
4. **SpotBugs**（`verify`）：`effort=Max`、`threshold=High` 字节码缺陷扫描，排除规则见 `style/ocn-spotbugs-exclude.xml`。

> **无需跑门禁**：仅修改 `*.md`、`application*.yml`、`docker/**` 或 `.github/workflows/**` 时不触发 Java 静态门禁，可直接提交。

## 代码风格（OCN-CodeStyle / 阿里巴巴 Java 开发手册）

全部风格配置位于 `style/` 目录（详见 [style/STYLE.md](style/STYLE.md)）：

| 规则 | 要求 |
| :--- | :--- |
| 缩进与行宽 | **4 空格**（禁用 Tab），单行最多 **100 字符**（Eclipse Formatter 强制） |
| import 顺序 | **静态导入** → 空行 → **第三方包** → 空行 → **`java.* / javax.* / jakarta.*`**；组内字典序排列，禁止星号导入（`CustomImportOrder` 强制，Spotless 不自动排序） |
| 控制流与空行 | `if / else / for / while / do-while` 必须带大括号；连续空行最多 1 行 |
| Javadoc 注释 | 类注释必须含 `@author` 与 `@since`（版本号如 `1.0.0`，禁止日期）；public 方法必须带 Javadoc；方法级禁止 `@author` |
| 重载与全限定名 | 同组重载方法必须相邻声明；禁止在代码正文内联全限定类名 |
| License Header | 新增原创 Java 文件使用 MITNC-1.0，保留已有 Apache-2.0 文件头和第三方版权声明，详见 [style/STYLE.md](style/STYLE.md) |
| 注解优先 | 自定义模块中能用注解表达的能力一律优先使用注解（`@Resource` / `@Value` / `@ConfigurationProperties` 注入与绑定，`@Validated` / `@Transactional` / `@Async` / `@SaCheckPermission` / `@Idempotent` / `@DistributedLock` / `@AutoOperate` 等声明式能力），避免 `@RequiredArgsConstructor` + `private final` 样板与无必要的手动 `new` / `SpringUtil.getBean(...)`（枚举、值对象、条件 `@Bean` 工厂与单测直构类除外） |
| Lombok 约定 | 见根目录 `lombok.config`：禁用 `@val`、`@Log4j`、`@Log4j2`，统一使用 `@Slf4j` |

## Git 与 CI 约定

- **提交信息规范**：遵循 Conventional Commits 1.0.0：`<type>(<scope>): <subject>`（如 `feat(gateway): 新增令牌桶限流`、`fix(mulan-airspace): 修复围栏空间相交查询`），支持中文描述。
- **GitHub Actions CI**：[.github/workflows/ci.yml](.github/workflows/ci.yml) 在每次推送到 `main`、`dev`、`feat/**`、`fix/**` 或向 `main` 提 PR 时自动运行 `mvn -B -T 1C verify`。
- **忽略产物**：`.flattened-pom.xml` 与 `target/` 已加入 `.gitignore`，禁止提交到仓库。
