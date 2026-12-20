# ContiNew Cloud（木兰低空平台 · Spring Cloud Alibaba + PostgreSQL）10 周高强度同步开发计划（2026-12-20 ～ 2027-02-28）

> **硬截止日期**：**2027-03-01 前全部收官**（2026-12-20 至 2027-02-28，共 **54 个实战日 / 344 小时**）。  
> **技术底座**：**ContiNew Cloud**（基于 ContiNew Admin 4.2.0 / ContiNew Starter 2.17.0 / Spring Boot 3.5.16 + Spring Cloud 2025.0.1 + Spring Cloud Alibaba 2025.0.0.0 + Nacos 3.0.3 + Spring Cloud Gateway WebFlux + Sa-Token 1.45.0 / Same-Token + OpenFeign + Redisson 3.52.0 + Crane4j 2.10.0 + NextDoc4j 1.4.1 / Gateway 1.2.0 + **全量 PostgreSQL 16 / PostGIS**），全仓 25 个模块严格执行 **Enforcer + Spotless + Checkstyle + SpotBugs** 四道静态质量门禁（`./mvnw verify`）与 GitHub Actions 自动 CI。
> **作息约束（严格遵守）**：
> - **周一 ～ 周五**：每天 **6 小时**（建议：`2h backend-lab 闯关验收 + 3.5h continew-cloud 微服务落地与单测 + 0.5h 门禁复盘提交`）
> - **周六**：**固定全休（0 任务）**
> - **周日**：**8 小时**（建议：`3h backend-lab 大课/双课验收 + 4.5h continew-cloud 核心攻坚 + 0.5h 本周复盘推送`）
> - **春节假期**：**2027-02-05（除夕）～ 2027-02-11（初六）共 7 天全休**，不排硬任务。
>
> **配套文件**：
> - 滴答清单直接导入：[`dida365_continew_cloud_10week_plan.csv`](./dida365_continew_cloud_10week_plan.csv)
> - 按周任务清单（无固定日期）：[`study_plan_continew_cloud_10week_plain.txt`](./study_plan_continew_cloud_10week_plain.txt)
> - AI 与工程规范指引：[`../AGENTS.md`](../AGENTS.md)
> - 代码规范与四道门禁说明：[`../style/STYLE.md`](../style/STYLE.md)

---

## Spring AI 实操安排

以下 12 个实战日各从原有项目练习时间中划出 30 分钟，共 6 小时，保持原有休息日和总时长。先用模拟模型练习，实际模型调用单独记录。每次留下去敏后的请求状态、用量变化或失败复现步骤。

- 第一阶段（12/20 至 01/01）跑通注册、鉴权、普通对话与 SSE。
- 第二阶段（01/07 至 02/18）验证多轮历史、按租户和用户隔离、并发与日额度、超时和恢复。
- [服务配置和验收命令](AI_CHAT.md)

## 0. 微服务模块规划与阶段里程碑（每周 38 小时，过年前后端准生产封板！）

### 25 模块分层与 4 大低空业务微服务

| 微服务 / 契约模块 | 端口 / 库名 | 核心职责 |
| :--- | :---: | :--- |
| `continew-gateway` | `8000` / 无库 | 纯 WebFlux 网关：Sa-Token Reactor 鉴权、`/inner/**` 公网拦截、TraceId & Same-Token 注入、Redis 令牌桶限流、NextDoc4j 聚合文档 |
| `continew-server`（`continew-system`） | `8001` / `continew_system` | 原生 ContiNew Admin 系统底座 + 插件 + `/inner/user` `/inner/dict` `/inner/tenant` `/inner/log` + `DataPermissionSessionSyncService` |
| `continew-api-system` / `continew-api-mulan` | 契约库 | OpenFeign 接口、降级工厂、DTO 与 `MulanEventTopics` MQ 领域事件规范 |
| `continew-ai` | `8015` / `continew_ai` | Spring AI 1.1.8 普通对话、SSE、多轮历史、个人与租户额度 |
| `mulan-asset` | `mulan_asset` | 无人机、机巢、载荷、飞手、航线、地标资产台账与 `/inner/mulan/asset/**` 内部契约 |
| `mulan-airspace` | `mulan_airspace` | PostgreSQL 16 + PostGIS 电子围栏、空域审批、越界告警与按月分区飞行遥测 |
| `mulan-task` | `mulan_task` | 任务计划、工单派发、架次管理、过程回放、媒体资产、巡检告警与报告 |
| `mulan-iot` | `mulan_iot` | EMQX 实时总线、设备会话影子、大疆云双向控制回执、ZLM 流媒体 Webhook 与遥测削峰接入 |

> 公共层严格按栈隔离：`continew-common-core`（纯轻量，网关可用）、`continew-common-web`（Same-Token 防绕过 + `CloudContextFilter` + 零 RPC 数据权限 + Crane4j 批量/Redis + 异步批量日志 + `@Idempotent` / `@DistributedLock`）、`continew-common-feign`（`FeignContextInterceptor` + `FeignErrorDecoder`）。

### 10 周里程碑总览

| 阶段 / 周次 | 日期（周六全休） | 有效时长 | ContiNew Cloud 微服务硬交付里程碑 | 覆盖 Lab 核心课 |
| :---: | :---: | :---: | :--- | :--- |
| **W01** | 12/20(日) – 12/25(五) | 38h | 全量 PG16/PostGIS + Redis + Nacos 3.0.3 + Gateway/System 跑通 + `continew-api-mulan` 契约 + `mulan-asset` 完善 + `mulan-iot` 会话/隔离线程池 + `mulan-task` 架次起步 | `R1`、`W2-D1/D4/D5/D6`、`W3-D1/D2/D3/D5`、`W11-D1 + W11-D2`、`W13-D1` |
| **W02** | 12/27(日) – 01/01(五) | 38h | **`mulan-airspace` 微服务 100% 完工**（4 个 Controller + PostGIS + 分区遥测 + Feign 审批）+ `@DeviceCommandAudit` AOP + 跨 Gateway/Feign `X-Trace-Id` 贯通 | `W5-D1/D2/D3/D5`、`W7-D2/D3/D5`、`W11-D6` |
| **W03** | 01/03(日) – 01/08(五) | 38h | **`mulan-task` 微服务核心**（任务/工单/媒体/`replay` 跨服务聚合）+ `RcCredential` + `@Idempotent`/`@DistributedLock`/二级缓存广播/Lua 防乱序 | `W3-D4/D6`、`W5-D4`、`W6-D1/D2/D4/D6/D7` |
| **W04** | 01/10(日) – 01/15(五) | 38h | **`mulan-iot` EMQX 鉴权/实时总线 + 大疆双向控制回执** + 500 遥控器重连抗压 + 批量断线合并 | `W8-D7`、`W9-D1~D7`（全套 MQTT 实战） |
| **W05** | 01/17(日) – 01/22(五) | 38h | **高频遥测削峰全链路 + 幂等微批 + Redis Pipeline + ZLM 3 Hook + Outbox/`MulanEventTopics` + 巡检告警与报告** | `W6-D3`、`W10-D1/D2/D4/D5/D6`、`W12-D3` |
| **W06** | 01/24(日) – 01/29(五) | 38h | **🎯 01/27 代码 100% 封板**：大疆 KMZ/OTA/HMS/建图 + 弱网补传 + 自动建清分区 + `continew-plugin-schedule`（Snail Job）+ **Gateway Redis 令牌桶 & Sentinel 流控** + 全套单测与 `./mvnw verify` 四道门禁 + Micrometer/Actuator | `W3-D7`、`W5-D7`、`W7-D1/D4/D6/D7`、`W12-D1/D5`、`W14-D2` |
| **W07** | 01/31(日) – 02/04(四) | 32h | **过年前准生产封存**：虚拟线程锁/火焰图/ZGC 调优 + 百万遥测慢 SQL 压测 + **OpenFeign 超时/熔断/防重试风暴/优雅下线/Gateway Same-Token 安全加固** | `W2-D3`、`W4-D3/D4/D6/D7`、`W5-D6`、`W10-D7`、`W11-D3/D4/D5/D7`、`W12-D2`、`W14-D1` |
| **春节休假** | **02/05(五) – 02/11(四)** | **0h** | **🧨 除夕至初六完整休假 7 天，安心过年，不排硬任务** | — |
| **W08** | 02/12(五) – 02/19(五) | 44h | **前端全栈联调**（对接 `continew-gateway:8000`：资产/空域/实时大屏/推流录像/控机回放/NextDoc4j）+ Outbox vs Seata 选型与容量估算 + 4 类微服务故障注入演练 + 空库闭卷重建 | `W12-D4/D6/D7`、`W13-D2`、`R11` |
| **W09** | 02/21(日) – 02/28(日) | 40h | **🎯 02/28 正式收官**：Docker Compose 全套 PG/PostGIS + 微服务独立部署 + 架构终稿 + 量化 STAR 简历包 + 全真模拟面试 + `./mvnw verify` 终检打 `v1.0.0` Tag | `W13-D3/D4/D5/D7`、`W14-D3/D4/D5/D6/D7`、`R13` |

---

## 1. 过年前核心冲刺明细（W01–W07：2026-12-20 ～ 2027-02-04）

### W01（12/20 周日 ～ 12/25 周五，38h，周六休）：微服务底座、Same-Token/Feign 契约、资产台账与会话线程池
- [ ] **12/20 (日 8h)** `R1 + W2-D1 + W11-D1 + W11-D2`：启动 `docker/docker-compose.yml`（PostGIS 16 + Redis 7.4 + Nacos 3.0.3），依次拉起 `continew-server`(8001)、`continew-gateway`(8000) 与 `biz-core-service`(8010)，验证 Nacos 注册/配置热更新与 `/doc.html` 聚合文档；在 `mulan-iot` 落地 `TelemetryIngestPipeline` `volatile` 停机开关 + `LongAdder` 计数器 · Spring AI（30 分钟）`continew-ai` / `AiApplication`，起服务并核对 8015、Nacos 与独立库，记录配置来源，不抄密钥
- [ ] **12/21 (一 6h)** `W13-D1`：梳理 `continew-cloud` 25 模块边界与 7 个 PostgreSQL 独立库；完善 `continew-api-mulan` OpenFeign 契约与 `MulanEventTopics` 主题，验证 `continew-gateway` 路由（`/api/mulan/**`）与 `InnerPathBlockGlobalFilter` 拦截公网 `/inner/**` · Spring AI（30 分钟）`continew-ai` / `ChatController`，画出 Gateway → AI → 系统鉴权与模型两条路径，发一次普通对话
- [ ] **12/22 (二 6h)** `W2-D4 + W2-D5`：精读 `CloudContextFilter`（`X-Tenant-Id` / `X-Trace-Id` 恢复与 `finally` 清理）和 `FeignContextInterceptor`；完善 `mulan-asset` 无人机/机巢/载荷台账与 `/inner/mulan/asset/**` 内部接口；在 `mulan-iot` 实现设备 SN 并发索引与匿名回调上下文隔离 · Spring AI（30 分钟）`continew-ai` / `RemoteAiAccessApi`，换用户和租户读取同一个会话，分别记录拒绝结果和模型调用次数
- [ ] **12/23 (三 6h)** `W2-D6`：在 `mulan-iot` 实现 `DroneSessionRegistry`（`open`/`heartbeat`/`close`/`evictExpired`，连接代次防旧断线覆盖新连接）+ 并发单测
- [ ] **12/24 (四 6h)** `W3-D1/D2/D3`：配置 4 大隔离执行器（`mulanTelemetryQueue`、`zlmMediaArchiveExecutor`、`djiExternalApiExecutor`、`reportGenerateExecutor`）及外部 API `Semaphore` 并发限制
- [ ] **12/25 (五 6h)** `W3-D5`：完善 `mulan-task` `OrderSortieController`（CRUD + `/rc/prepare`）+ `@PreDestroy` 遥测管线停机刷盘，全仓 `./mvnw verify -T 4` 四道门禁绿灯

### W02（12/27 周日 ～ 01/01 周五，38h，周六休）：`mulan-airspace` 微服务 100% 完工与全链路 TraceId
- [ ] **12/27 (日 8h)** `W5-D1`：完善 `mulan-airspace` PostGIS 空间查询与 `AirspaceZoneController`（CRUD + `/viewport` GIST + `/check-point` AGL/ASL + `/check-geometry`）
- [ ] **12/28 (一 6h)** `W5-D2 + W5-D5`：落地 `FlightTelemetryController` 3 大分区查询（`/sortie/{id}`、`/order/{id}`、`/drone/{code}/recent`）+ 游标深分页 + `EXPLAIN ANALYZE` 验证 PG 分区裁剪
- [ ] **12/29 (二 6h)** `W5-D3`：落地 `AirspaceApprovalController`（CRUD + `approve`/`reject`/`revoke` 乐观条件更新 + `/task/{taskId}/status`）及供 `mulan-task` 调用的 `/inner/mulan/airspace/**` Feign 审批校验端点
- [ ] **12/30 (三 6h)** `W7-D2`：落地 `AirspaceAlarmController`（CRUD + `/handle` 先落库后推）+ `AirspaceZoneController` `afterCommit` 异步通过 Feign 通知 `mulan-iot` 同步大疆与 `POST /{id}/sync-dji`
- [ ] **12/31 (四 6h)** `W7-D3`：在 `mulan-iot` 编写 `@DeviceCommandAudit` AOP 切面自动落库 `mulan_device_command_log`；补齐 `mulan-airspace` 核心 Service 单元测试
- [ ] **01/01 (五 6h)** `W7-D5 + W11-D6`：贯通 `X-Trace-Id` 跨 `TraceIdGlobalFilter` → `FeignContextInterceptor` → `CloudContextFilter` → 异步线程池/MQTT 回调的透传与 MDC 清理，全仓 `./mvnw verify` 绿灯 · Spring AI（30 分钟）`continew-ai` / `ChatService`，用 curl -N 观察 start、delta、done，核对 Feign 的 TraceId，比较首字与总耗时

### W03（01/03 周日 ～ 01/08 周五，38h，周六休）：`mulan-task` 微服务核心与缓存/分布式锁治理
- [ ] **01/03 (日 8h)** `W6-D1 + W6-D2`：封装 Redis 300 点环/快照 KV/超时 ZSet；在 `mulan-iot` 落地 `RcCredentialController`（CRUD + `/activate` + 短 TTL 空值防穿透）
- [ ] **01/04 (一 6h)** `W6-D6`：接入 `continew-common-web` 的 `@Idempotent` 防重注解；交付 `TaskController` 全套端点（CRUD + `scene_ext` 策略校验 + `publish`/`pause`/`resume`/`terminate`/`execution-dates`）
- [ ] **01/05 (二 6h)** `W6-D4`：交付 `OrderController` 全套端点（CRUD + `dispatch`/`start`/`complete`/`cancel` + `@DistributedLock` 按无人机/机巢起飞互斥锁 + OpenFeign 强校验 `mulan-airspace` 审批状态）
- [ ] **01/06 (三 6h)** `W6-D7`：禁飞区 Caffeine + Redis Pub/Sub 二级缓存失效广播 + 遥测快照 Redis Lua 按 `sample_time_ms`/`rev` 单调递增防乱序覆盖；验证 `RedisDictContainer` 与 `RemoteUserNameContainer` 零 N+1
- [ ] **01/07 (四 6h)** `W5-D4`：终止任务与批量改派按 `id ASC` 固定顺序加锁防死锁；交付 `MediaAssetController`（CRUD + 复用 `continew-starter-storage` S3 `/preview-url` 预签名） · Spring AI（30 分钟）`continew-ai` / `ChatStore`，并发续聊同一会话，核对 409、落库轮数和预留释放，画出两个短事务
- [ ] **01/08 (五 6h)** `W3-D4 + W3-D6`：交付 `OrderSortieController#replay` 跨微服务并行聚合（任务指标 + Feign 查遥测/告警 + 媒体/双源误差，带超时降级）；补齐 `mulan-task` 单元测试

### W04（01/10 周日 ～ 01/15 周五，38h，周六休）：`mulan-iot` EMQX 实时总线与大疆双向控制
- [ ] **01/10 (日 8h)** `W9-D1 + W9-D3`：实现 EMQX 长连接异步发布器、`RealtimeController#grant`（10 分钟短期凭证）及 `EmqxWebhookController` `/authn` & `/authz`（fail-closed）
- [ ] **01/11 (一 6h)** `W9-D4`：实现大疆源头 EMQX 只读订阅（Redisson Active Leader + 自动重订阅）+ `RealtimeController` `/snapshot` & `/gap-fill`
- [ ] **01/12 (二 6h)** `W9-D5`：实现设备轻量状态影子与回执匹配引擎（拦截错设备与终态迟到回执，更新 `mulan_device_command_log`）
- [ ] **01/13 (三 6h)** `W9-D6`：交付 `DjiCloudController` 核心端点（`/isv-auth/webhook`、`/devices/sync`、`/control/flight`、`/control/payload`、`/maintain/dock-cmd`）及 `continew-api-mulan` Feign 契约
- [ ] **01/14 (四 6h)** `W9-D2 + W9-D7`：500 遥控器集中重连压测与 Redis 缓存抗压 + 预留 EMQX `$share` 共享订阅多实例横向扩容开关
- [ ] **01/15 (五 6h)** `W8-D7`：落地批量断线 5s 宽限防抖合并写库（Feign 批量更新 `mulan-asset` 在线状态），防止网络抖动刷爆 PG · Spring AI（30 分钟）`continew-ai` / `ChatService`，在流中断开客户端，检查中断后历史、并发槽及下一次续聊

### W05（01/17 周日 ～ 01/22 周五，38h，周六休）：遥测削峰全链路、ZLM 流媒体与 Outbox
- [ ] **01/17 (日 8h)** `W10-D1 + W10-D2`：按 `droneCode` 分片保序投递 + `mulan-airspace` Feign 批量入库（PG `ON CONFLICT DO NOTHING` 幂等落库）
- [ ] **01/18 (一 6h)** `W10-D4 + W6-D3`：离地门禁 + 1s/200 条微批刷盘 + 毒丸死信隔离 + Redisson `RBatch` Pipeline 批量写快照与 300 点环
- [ ] **01/19 (二 6h)** `W10-D5`：落地 5 秒滑窗双源插值比对（定时驱逐、Feign 回写 `reconcile_summary_json`）+ 热路径与历史写库队列隔离
- [ ] **01/20 (三 6h)** `W10-D6`：串通遥测闯入禁飞区实时落库告警推 EMQX + Feign 回写架次指标 + `A:3,B:3,A:3,A:1` 全链路重启对账
- [ ] **01/21 (四 6h)** `W12-D3`：交付 `ZlmWebhookController` 全套 3 Hook（`/on-publish`、`/on-stream-changed`、`/on-record-mp4` 流式转存 S3）+ 新增 `mulan_outbox_event` 本地消息表补偿（对齐 `MulanEventTopics`）
- [ ] **01/22 (五 6h)** `mulan-task` 收口：交付 `InspectionAlarmController`（CRUD + `/handle` + `/stats`）与 `TaskReportController`（CRUD + `/generate` 异步上传 S3）

### W06（01/24 周日 ～ 01/29 周五，38h，周六休）：🎯 全部业务代码 100% 封板 + 调度/限流/单测监控
- [ ] **01/24 (日 8h)** `W14-D2`：交付 `RcCredentialController#telemetry/batch`（弱网补传）+ `DjiCloudController` 全部剩余端点（KMZ 上传、HMS、OTA 强校验无在飞架次、日志、正射建图）
- [ ] **01/25 (一 6h)** `W5-D7`：在 `mulan-airspace` 实现定时任务：每月提前自动建未来 2 个月 `mulan_flight_telemetry_yyyy_MM` PG 分区 + 超期冷分区 `DETACH` 归档清理
- [ ] **01/26 (二 6h)** `W7-D1 + W7-D4`：通过 `continew-plugin-schedule`（Snail Job）落地 2 大定时任务（每日幂等克隆实体工单 + 机巢到点自动起飞）+ `mulan-iot` `@ConditionalOnProperty` 条件装配与零循环依赖校验
- [ ] **01/27 (三 6h)** `W12-D1 + W12-D5`：核验 `continew-gateway` Redis 令牌桶限流与关键接口 Sentinel 规则 + CosID 统一雪花 ID 策略 → **🎯 业务微服务 100% 代码封板！** · Spring AI（30 分钟）`continew-ai` / `AiLimits`，分别触发个人与租户限额，区分网关限流、并发占用和 Token 日额度
- [ ] **01/28 (四 6h)** `W7-D6`：补齐 `mulan-asset`/`mulan-airspace`/`mulan-task`/`mulan-iot` 全套 JUnit 单元测试，`./mvnw test-compile -Pformat && ./mvnw verify` 四道门禁全绿 · Spring AI（30 分钟）`continew-ai` / `ChatStore`，复验两轮记忆、分页与删除，确认删除不重置当天消费
- [ ] **01/29 (五 6h)** `W7-D7 + W3-D7`：接入 Micrometer 业务与线程池全套监控指标并验证 `AsyncRemoteLogDao` 批量日志上报 + 敏感密钥脱敏审计 · Spring AI（30 分钟）`continew-ai` / `ChatStore`，对比模型 usage 与缺失时的估算，核对 used、estimated、reserved

### W07（01/31 周日 ～ 02/04 周四，32h，准备过年）：JVM/SQL 压测调优与微服务高可用封存
- [ ] **01/31 (日 8h)** `W4-D4 + W4-D7 + W2-D3`：Arthas `trace` 耗时基线 + 并发临界区 `ReentrantLock` 调优 + 5s 滑窗/会话表堆泄漏审计
- [ ] **02/01 (一 6h)** `W4-D6 + W4-D3`：`check-point` CPU 火焰图优化（JTS `PreparedGeometry` 缓存）+ G1 vs ZGC 遥测推送停顿对比
- [ ] **02/02 (二 6h)** `W5-D6 + W10-D7`：PG 百万遥测 + 十万告警慢 SQL 调优 + 产出《遥测微批 + Redis Pipeline 量化压测报告》
- [ ] **02/03 (三 6h)** `W11-D3 + W11-D5 + W11-D7 + W12-D2 + W14-D1`：配齐 OpenFeign 与外部 HTTP 超时预算 + 禁止非幂等重试防重试风暴 + 外部 AI 超时降级与熔断方案推演 + 10s 告警防风暴聚合 + `server.shutdown: graceful` 优雅停机 · Spring AI（30 分钟）`continew-ai` / `ChatService`，注入慢响应，比较普通 504 和流内 error，数清上游请求次数
- [ ] **02/04 (四 6h)** `W11-D4`：加固 `continew-gateway` Same-Token 防绕过与安全白名单、验证 `InnerPathBlockGlobalFilter` 阻断公网 `/inner/**` + 全仓 `./mvnw verify` 回归封存 → **🧨 02/05–02/11 安心过春节！** · Spring AI（30 分钟）`continew-ai` / `InnerAiAccessController`，验证匿名 401、直连 403、无权限拒绝和授权成功，检查 /inner 路径隔离

---

## 2. 年后收官冲刺明细（W08–W09：2027-02-12 ～ 2027-02-28）

### W08（02/12 周五 ～ 02/19 周五，44h，周六 02/13 & 02/20 休）：全栈联调与微服务故障演练
- [ ] **02/12 (五 6h)** 前后端联调（前端对接 `continew-gateway:8000`：资产台账与 PostGIS 空域绘制/校验/审批 + NextDoc4j 聚合调试）
- [ ] **02/14 (日 8h)** 前后端联调（EMQX 实时大屏轨迹、`/gap-fill` 补帧与实时禁飞告警）
- [ ] **02/15 (一 6h)** 前后端联调（任务起飞、ZLM 推流录像、控机回执、过程回放 `replay` 与巡检报告）
- [ ] **02/16 (二 6h)** 微服务治理复盘与 Nacos 3.0.3 多命名空间配置隔离审查（`dev`/`prod` 配置外置与动态刷新实测）
- [ ] **02/17 (三 6h)** `W12-D4 + W13-D2`：产出《ContiNew Cloud 低空平台容量估算表》与《Outbox 本地消息表 vs Seata 分布式事务选型取舍》
- [ ] **02/18 (四 6h)** `W12-D6 + W12-D7`：4 类微服务故障注入演练（AI 宕机/Redis 闪断/下游 Feign 超时/EMQX 重启）+ 《生产排障手册》 · Spring AI（30 分钟）`continew-ai` / `ChatService`，停掉本地模拟模型再恢复，记录失败、额度回收与恢复后的首个成功请求
- [ ] **02/19 (五 6h)** `R11`：空库（PostGIS 16 7 库 + Redis + Nacos）闭卷一键重建全链路冒烟

### W09（02/21 周日 ～ 02/28 周日，40h，周六 02/27 休）：容器化微服务部署与正式收官
- [ ] **02/21 (日 8h)** `W13-D3`：生产凭据环境变量强注入核查 + `./mvnw clean package -T 4` + 基于 `docker/Dockerfile` 与 `docker/docker-compose.yml` 全套微服务独立部署验证
- [ ] **02/22 (一 6h)** `W13-D4/D5/D7`：《ContiNew Cloud 微服务架构设计与 5 大技术取舍终稿》
- [ ] **02/24 (三 6h)** `W14-D3 + W14-D4`：打包压测/火焰图/SQL 证据 + 提炼 4 条量化 STAR 简历亮点
- [ ] **02/25 (四 6h)** `W14-D5 + W14-D6 (R13)`：3 分钟介绍 + 15 分钟微服务架构白板 + 30 分钟深度模拟面试
- [ ] **02/26 (五 6h)** `W14-D7`：全仓门禁终检（`./mvnw verify` + GitHub Actions CI 全绿）与文档清扫
- [ ] **02/28 (日 8h)** 🎯 **正式收官**：核对全部微服务接口与实测证据，打 `v1.0.0` Tag 并推送到 GitHub！
