-- liquibase formatted sql

-- changeset mulan-iot:1
-- comment 物联接入与流媒体域（mulan-iot）：遥控器动态鉴权凭证、设备指令审计日志
CREATE TABLE IF NOT EXISTS "mulan_rc_credential" (
    "id"                 int8         NOT NULL,
    "tenant_id"          int8         NOT NULL DEFAULT 0,
    "dept_id"            int8         NOT NULL DEFAULT 0,
    "rc_sn"              varchar(64)  NOT NULL,
    "drone_id"           int8         DEFAULT NULL,
    "device_secret_hash" varchar(128) NOT NULL,
    "app_version"        varchar(32)  DEFAULT NULL,
    "last_active_at"     timestamp    DEFAULT NULL,
    "status"             int2         NOT NULL DEFAULT 1,
    "description"        varchar(500) DEFAULT NULL,
    "create_user"        int8         NOT NULL,
    "create_time"        timestamp    NOT NULL,
    "update_user"        int8         DEFAULT NULL,
    "update_time"        timestamp    DEFAULT NULL,
    "deleted"            int8         NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_rc_sn" ON "mulan_rc_credential" ("tenant_id", "rc_sn", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_rc_dept"     ON "mulan_rc_credential" ("dept_id");
COMMENT ON TABLE "mulan_rc_credential" IS '遥控器设备动态鉴权凭证表（密文摘要存储，明文不落库）';

CREATE TABLE IF NOT EXISTS "mulan_device_command_log" (
    "id"               int8         NOT NULL,
    "tenant_id"        int8         NOT NULL DEFAULT 0,
    "dept_id"          int8         NOT NULL DEFAULT 0,
    "device_sn"        varchar(64)  NOT NULL,
    "command_type"     varchar(64)  NOT NULL,
    "channel"          varchar(24)  NOT NULL,
    "request_payload"  jsonb        NOT NULL DEFAULT '{}'::jsonb,
    "response_payload" jsonb        DEFAULT NULL,
    "exec_status"      varchar(24)  NOT NULL DEFAULT 'SENT',
    "error_message"    varchar(500) DEFAULT NULL,
    "duration_ms"      int4         DEFAULT NULL,
    "create_user"      int8         NOT NULL,
    "create_time"      timestamp    NOT NULL,
    PRIMARY KEY ("id")
);
CREATE INDEX IF NOT EXISTS "idx_mulan_cmd_device_time" ON "mulan_device_command_log" ("device_sn", "create_time");
COMMENT ON TABLE "mulan_device_command_log" IS '无人机与机巢控制指令审计日志表';
