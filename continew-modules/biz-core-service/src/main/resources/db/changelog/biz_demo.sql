-- liquibase formatted sql
-- changeset continew-cloud:biz_demo_1
CREATE TABLE IF NOT EXISTS biz_demo (
    id          BIGINT       NOT NULL,
    code        VARCHAR(64)  NOT NULL,
    name        VARCHAR(128) NOT NULL,
    status      VARCHAR(16)  NOT NULL DEFAULT '1',
    remark      VARCHAR(500),
    create_user BIGINT       NOT NULL,
    create_time TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tenant_id   BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT pk_biz_demo PRIMARY KEY (id)
);

CREATE UNIQUE INDEX IF NOT EXISTS uk_biz_demo_tenant_code ON biz_demo (tenant_id, code);
COMMENT ON TABLE biz_demo IS '核心业务微服务示例表';
