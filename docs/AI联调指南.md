# Spring AI 对话服务与联调

本指南中的命令在 `continew-cloud-backend` 根目录执行，模拟模型命令在 `backend-lab` 根目录执行。两仓独立构建。只练习对话、会话与用量，不需要向量库或付费账号。

## 1. 启动测试环境

1. 启动项目使用的 PostgreSQL 16、Redis 和 Nacos。全新数据卷由 `docker/postgres/init/01-init-databases.sql` 建库。已有数据卷请在 PostgreSQL 管理连接中单独执行下方建库语句，不要清空卷。AI 服务使用有该库建表权限的账号。
2. 在后端执行 `./mvnw verify -T 4`。启动新版 `continew-server` 和 `continew-gateway`，共用相同 Redis 实例、库号和 JWT 密钥。系统库 Liquibase 在「系统管理 → 用户管理」下新增按钮权限「AI 对话」(`ai:chat:use`)。给测试角色授权后重新登录。不要把身份查询加入免登录白名单。
3. 在另一个终端进入 `backend-lab`，执行 `node scripts/mock-ai.mjs`，保持窗口打开。模拟端点只监听本机，输出调用序号、模式和上下文提问数。它只模拟模型，仍需通过系统登录与网关鉴权。

```sql
CREATE DATABASE continew_ai;
```

在后端终端设置数据库密码 `DB_PWD`，按需设置 `DB_USER`、`DB_HOST`、`DB_PORT`、`AI_DB_NAME` 和 `NACOS_ADDR`、`NACOS_USER`、`NACOS_PWD`、`NACOS_NAMESPACE`。Nacos 可导入 `docker/nacos/continew-ai.yml`。在本机用以下配置启动 AI 服务。

```bash
export AI_BASE_URL=http://127.0.0.1:18446 AI_MODEL=mock AI_API_KEY=mock
export AI_TIMEOUT_SECONDS=4
java -jar continew-modules/continew-ai/target/continew-ai-1.0.0.jar
```

确认 Nacos 中出现 `continew-ai`（默认 8015），并检查 `curl http://localhost:8015/actuator/health`。模型连通性要用下一节单独验证。真实模型必须使用可信的 OpenAI 兼容端点，替换上述三个模型变量并恢复合理超时。请求地址由 `AI_BASE_URL` 和 `AI_CHAT_PATH`（默认 `/v1/chat/completions`）组成，避免重复拼接 `/v1`。模型不支持 stream_options 时设置 `AI_STREAM_USAGE=false`。密钥通过部署环境注入，勿写入 Nacos 模板、提交记录或练习答案。消息会明文存入 AI 库且会将近期上下文发给模型，只提交获准处理的内容。

## 2. 发起和续接对话

在客户端终端通过环境变量提供测试账号的 `ACCESS_TOKEN`（不带 Bearer 前缀）和实际 `TENANT_ID`。下面的命令使用 Bash，先发普通消息，再把回复里的 conversationId 填入 CID。

```bash
base=http://localhost:8000/api/ai
headers=(-H "Authorization: Bearer ${ACCESS_TOKEN}" -H "X-Tenant-Id: ${TENANT_ID}" -H 'Content-Type: application/json')
curl -sS "${headers[@]}" "$base/chat" -d '{"message":"第一轮"}'
read -r CID
curl -N "${headers[@]}" "$base/chat/stream" -d "{\"conversationId\":\"$CID\",\"message\":\"第二轮\"}"
curl -sS "${headers[@]}" "$base/conversations?limit=20&offset=0"
curl -sS "${headers[@]}" "$base/conversations/$CID/messages?limit=20&offset=0"
curl -sS "${headers[@]}" "$base/usage"
```

- `POST /chat` 和 `POST /chat/stream` 共用请求结构。message 为 1～4000 个非空白输入字符，省略 conversationId 新建会话。默认带入最近 6 个完整问答，按从旧到新的顺序发送，历史与新问题的估算输入预算为 24000。
- 普通回复的 data 含 conversationId、answer、tokens、estimated。流式先收 start（会话 ID），再收 delta（text），收到 done 才代表已落库。已开始的流可能返回 error，此时 HTTP 仍为 200。前端使用带授权头的 POST fetch 读取 SSE，避免自动重放。代理需关闭响应缓冲。
- 两个 GET 列表均按最新在前分页，limit 为 1～100。每条消息代表一轮完整问答。仅限本人访问。验证完可用 `curl -X DELETE "${headers[@]}" "$base/conversations/$CID"` 删除自己的练习会话，正文级联清除，保留用量账本。
- `GET /usage` 仅返回本人上海自然日的使用量 used、其中估算量 estimated、预留量 reserved、成功轮数 requests、活跃调用数 active、个人日额度 dailyLimit 与并发上限 concurrencyLimit。

## 3. 额度、故障与验收

| 场景 | 复验操作 | 观察点 |
| --- | --- | --- |
| 成功与记忆 | 按上节发送两轮 | 模拟端点看到 1、2 条用户消息。每轮固定模拟 20 Token，历史两轮，used 增加 40 |
| 身份边界 | 去掉登录凭证，直连 8015，换租户头或换有权限的另一账号读会话 | 网关 401，直连 403，租户不符拒绝，其他用户读取返回 404，模型调用数不增加 |
| 并发与预算 | 一端发流，另一端同时续聊同一会话，另用测试环境下调个人或租户日额度并重启 | 进行中的会话返回 409，额度不足返回 429。区分网关按 IP 的请求限流与服务内额度 |
| 缺失用量 | 消息为 `/estimate` | 估算标记为 true，记录差值，不当作供应商账单 |
| 上游错误 | 消息为 `/fail` 或 `/slow` | 模拟 503 或延迟 7 秒。4 秒超时配置下普通请求分别为 502、504，流内显示 error。核对没有自动重试 |
| 截断 | 流式发送 `/cut` | 只有部分输出，不能出现 done；历史不新增半轮，并发槽释放 |
| 删除与复测 | 删除后用原 ID 再查询 | 历史不可见，用量保留，另开会话仍能提问 |

默认每人每日 50000、每租户每日 500000 Token，个人和租户最多同时 2、10 个请求。用 `AI_USER_DAILY`、`AI_TENANT_DAILY`、`AI_USER_CONCURRENCY`、`AI_TENANT_CONCURRENCY` 管理，`AI_MAX_OUTPUT` 默认 1024，`AI_HISTORY_TURNS` 默认 6，`AI_TIMEOUT_SECONDS` 默认 60（1～120）。多实例使用相同配置，变更后统一重启。

按租户取得 PostgreSQL 事务级咨询锁，按 UTF-8 字节和消息开销估算输入，加输出上限预留。事务提交后才请求模型。成功时优先按上游总量结算，缺失则估算。无输出失败释放预留，已经输出的中断按预留额保守记账。服务异常退出超过 3 分钟的预留在该租户下次申请或查询时回收并发槽并计入估算量。估算可能偏离真实账单，实际用量超过预留时后续请求受限。模型调用与数据库提交无法形成单个事务，请勿对超时请求自动重试。

## 4. 读代码顺序

从 `continew-modules/continew-ai` 的 ChatController 开始，跟到 `continew-api-system` 的 RemoteAiAccessApi 与 `continew-server` 的 InnerAiAccessController。系统服务校验登录、权限、租户和 Same-Token，仅返回可信身份。ChatStore.reserve 在请求线程组装上下文，ChatService 负责 ChatClient 调用和流事件，ChatStore.complete 或 fail 负责结算。分别记录模型端点、身份服务、数据库和网关的故障现象，保留脱敏证据。
