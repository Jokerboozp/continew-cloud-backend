-- liquibase formatted sql

-- changeset mulan-task:1
-- comment 启用 PostGIS 空间地理扩展（mulan_task 独立库）
CREATE EXTENSION IF NOT EXISTS postgis;

-- changeset mulan-task:2
-- comment 任务工单与架次域（mulan-task）：多场景任务、工单、架次、巡检告警、媒体成果、报告
CREATE TABLE IF NOT EXISTS "mulan_task" (
    "id"                   int8                     NOT NULL,
    "tenant_id"            int8                     NOT NULL DEFAULT 0,
    "dept_id"              int8                     NOT NULL DEFAULT 0,
    "task_code"            varchar(64)              NOT NULL,
    "task_name"            varchar(128)             NOT NULL,
    "scene_type"           varchar(32)              NOT NULL,
    "task_type"            varchar(32)              NOT NULL,
    "status"               varchar(24)              NOT NULL DEFAULT 'DRAFT',
    "need_airspace"        bool                     NOT NULL DEFAULT false,
    "airspace_approval_id" int8                     DEFAULT NULL,
    "demand_dept_ids"      jsonb                    NOT NULL DEFAULT '[]'::jsonb,
    "plan_start_time"      timestamp                DEFAULT NULL,
    "plan_end_time"        timestamp                DEFAULT NULL,
    "actual_start_time"    timestamp                DEFAULT NULL,
    "actual_end_time"      timestamp                DEFAULT NULL,
    "schedule_rule_json"   jsonb                    NOT NULL DEFAULT '{}'::jsonb,
    "region_geom"          geometry(Geometry, 4326) DEFAULT NULL,
    "scene_ext"            jsonb                    NOT NULL DEFAULT '{}'::jsonb,
    "description"          varchar(500)             DEFAULT NULL,
    "create_user"          int8                     NOT NULL,
    "create_time"          timestamp                NOT NULL,
    "update_user"          int8                     DEFAULT NULL,
    "update_time"          timestamp                DEFAULT NULL,
    "deleted"              int8                     NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_task_code" ON "mulan_task" ("tenant_id", "task_code", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_task_dept_scene" ON "mulan_task" ("dept_id", "scene_type", "status");
CREATE INDEX IF NOT EXISTS "idx_mulan_task_region"     ON "mulan_task" USING GIST ("region_geom");
CREATE INDEX IF NOT EXISTS "idx_mulan_task_scene_ext"  ON "mulan_task" USING GIN ("scene_ext");
COMMENT ON TABLE "mulan_task" IS '多场景巡检任务主表（JSONB scene_ext 统一承载水利/林草/通用场景扩展）';

CREATE TABLE IF NOT EXISTS "mulan_order" (
    "id"                    int8                        NOT NULL,
    "tenant_id"             int8                        NOT NULL DEFAULT 0,
    "dept_id"               int8                        NOT NULL DEFAULT 0,
    "task_id"               int8                        NOT NULL,
    "order_code"            varchar(64)                 NOT NULL,
    "order_name"            varchar(128)                NOT NULL,
    "order_category"        varchar(24)                 NOT NULL DEFAULT 'STANDARD',
    "is_template"           bool                        NOT NULL DEFAULT false,
    "inspect_type"          varchar(24)                 NOT NULL,
    "dock_id"               int8                        DEFAULT NULL,
    "drone_id"              int8                        DEFAULT NULL,
    "pilot_id"              int8                        DEFAULT NULL,
    "route_id"              int8                        DEFAULT NULL,
    "payload_ids"           jsonb                       NOT NULL DEFAULT '[]'::jsonb,
    "custom_route_geom"     geometry(LineStringZ, 4326) DEFAULT NULL,
    "target_anomalies_json" jsonb                       NOT NULL DEFAULT '[]'::jsonb,
    "status"                varchar(24)                 NOT NULL DEFAULT 'UNEXECUTED',
    "actual_start_time"     timestamp                   DEFAULT NULL,
    "actual_end_time"       timestamp                   DEFAULT NULL,
    "description"           varchar(500)                DEFAULT NULL,
    "create_user"           int8                        NOT NULL,
    "create_time"           timestamp                   NOT NULL,
    "update_user"           int8                        DEFAULT NULL,
    "update_time"           timestamp                   DEFAULT NULL,
    "deleted"               int8                        NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_order_code" ON "mulan_order" ("tenant_id", "order_code", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_order_task"       ON "mulan_order" ("task_id", "is_template");
CREATE INDEX IF NOT EXISTS "idx_mulan_order_status"     ON "mulan_order" ("dept_id", "status");
COMMENT ON TABLE "mulan_order" IS '巡检工单表（区分日常模板工单与实体执行工单）';

CREATE TABLE IF NOT EXISTS "mulan_order_sortie" (
    "id"                     int8           NOT NULL,
    "tenant_id"              int8           NOT NULL DEFAULT 0,
    "dept_id"                int8           NOT NULL DEFAULT 0,
    "task_id"                int8           NOT NULL,
    "order_id"               int8           NOT NULL,
    "sortie_no"              int4           NOT NULL DEFAULT 1,
    "drone_id"               int8           NOT NULL,
    "drone_code"             varchar(64)    NOT NULL,
    "dock_id"                int8           DEFAULT NULL,
    "rc_sn"                  varchar(64)    DEFAULT NULL,
    "fh_flight_task_id"      varchar(64)    DEFAULT NULL,
    "fh_live_sync_uuid"      varchar(64)    DEFAULT NULL,
    "stream_token"           varchar(64)    DEFAULT NULL,
    "stream_id"              varchar(128)   DEFAULT NULL,
    "primary_source"         varchar(24)    NOT NULL DEFAULT 'DJI_CLOUD_V2',
    "status"                 varchar(24)    NOT NULL DEFAULT 'PREPARING',
    "prepare_time"           timestamp      NOT NULL,
    "takeoff_time"           timestamp      DEFAULT NULL,
    "land_time"              timestamp      DEFAULT NULL,
    "publish_start_time"     timestamp      DEFAULT NULL,
    "publish_end_time"       timestamp      DEFAULT NULL,
    "flight_duration_sec"    int4           NOT NULL DEFAULT 0,
    "flight_distance_m"      numeric(12, 2) NOT NULL DEFAULT 0,
    "max_rel_alt_m"          numeric(8, 2)  DEFAULT NULL,
    "start_battery_pct"      numeric(5, 2)  DEFAULT NULL,
    "end_battery_pct"        numeric(5, 2)  DEFAULT NULL,
    "reconcile_summary_json" jsonb          DEFAULT NULL,
    "description"            varchar(500)   DEFAULT NULL,
    "create_user"            int8           NOT NULL,
    "create_time"            timestamp      NOT NULL,
    "update_user"            int8           DEFAULT NULL,
    "update_time"            timestamp      DEFAULT NULL,
    "deleted"                int8           NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_sortie_order_no"     ON "mulan_order_sortie" ("order_id", "sortie_no", "deleted");
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_sortie_stream_token" ON "mulan_order_sortie" ("stream_token", "deleted") WHERE "stream_token" IS NOT NULL;
CREATE INDEX IF NOT EXISTS "idx_mulan_sortie_drone_status"       ON "mulan_order_sortie" ("drone_id", "status");
CREATE INDEX IF NOT EXISTS "idx_mulan_sortie_fh_task"            ON "mulan_order_sortie" ("fh_flight_task_id");
COMMENT ON TABLE "mulan_order_sortie" IS '飞行架次台账表（权威三维里程、滞空时长与上云/推流绑定）';

CREATE TABLE IF NOT EXISTS "mulan_inspection_alarm" (
    "id"                  int8                   NOT NULL,
    "tenant_id"           int8                   NOT NULL DEFAULT 0,
    "dept_id"             int8                   NOT NULL DEFAULT 0,
    "alarm_code"          varchar(64)            NOT NULL,
    "task_id"             int8                   DEFAULT NULL,
    "order_id"            int8                   DEFAULT NULL,
    "sortie_id"           int8                   DEFAULT NULL,
    "source_type"         varchar(24)            NOT NULL,
    "alarm_category"      varchar(64)            DEFAULT NULL,
    "severity"            int2                   NOT NULL DEFAULT 2,
    "content"             varchar(1000)          NOT NULL,
    "location"            geometry(PointZ, 4326) DEFAULT NULL,
    "snapshot_object_key" varchar(500)           DEFAULT NULL,
    "handled"             bool                   NOT NULL DEFAULT false,
    "handled_by"          int8                   DEFAULT NULL,
    "handled_at"          timestamp              DEFAULT NULL,
    "handle_note"         varchar(500)           DEFAULT NULL,
    "create_user"         int8                   NOT NULL,
    "create_time"         timestamp              NOT NULL,
    "update_user"         int8                   DEFAULT NULL,
    "update_time"         timestamp              DEFAULT NULL,
    "deleted"             int8                   NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE INDEX IF NOT EXISTS "idx_mulan_insp_alarm_order"    ON "mulan_inspection_alarm" ("order_id", "create_time");
CREATE INDEX IF NOT EXISTS "idx_mulan_insp_alarm_location" ON "mulan_inspection_alarm" USING GIST ("location");
COMMENT ON TABLE "mulan_inspection_alarm" IS '巡检业务与 AI/HMS 告警表';

CREATE TABLE IF NOT EXISTS "mulan_media_asset" (
    "id"              int8                   NOT NULL,
    "tenant_id"       int8                   NOT NULL DEFAULT 0,
    "dept_id"         int8                   NOT NULL DEFAULT 0,
    "order_id"        int8                   DEFAULT NULL,
    "sortie_id"       int8                   DEFAULT NULL,
    "media_source"    varchar(32)            NOT NULL,
    "media_type"      varchar(24)            NOT NULL DEFAULT 'VIDEO',
    "file_unique_key" varchar(255)           NOT NULL,
    "object_key"      varchar(500)           DEFAULT NULL,
    "fh_file_id"      varchar(128)           DEFAULT NULL,
    "duration_sec"    double precision       DEFAULT NULL,
    "shoot_location"  geometry(PointZ, 4326) DEFAULT NULL,
    "captured_at"     timestamp              DEFAULT NULL,
    "create_user"     int8                   NOT NULL,
    "create_time"     timestamp              NOT NULL,
    "update_user"     int8                   DEFAULT NULL,
    "update_time"     timestamp              DEFAULT NULL,
    "deleted"         int8                   NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_media_file_key" ON "mulan_media_asset" ("tenant_id", "file_unique_key", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_media_sortie"         ON "mulan_media_asset" ("sortie_id", "captured_at");
COMMENT ON TABLE "mulan_media_asset" IS '统一媒体成果台账表（录像、航拍原片、全景、正射建图）';

CREATE TABLE IF NOT EXISTS "mulan_task_report" (
    "id"              int8         NOT NULL,
    "tenant_id"       int8         NOT NULL DEFAULT 0,
    "dept_id"         int8         NOT NULL DEFAULT 0,
    "report_type"     varchar(24)  NOT NULL,
    "scene_type"      varchar(32)  DEFAULT NULL,
    "task_id"         int8         DEFAULT NULL,
    "order_ids"       jsonb        NOT NULL DEFAULT '[]'::jsonb,
    "report_title"    varchar(200) NOT NULL,
    "file_object_key" varchar(500) NOT NULL,
    "period_start"    timestamp    DEFAULT NULL,
    "period_end"      timestamp    DEFAULT NULL,
    "create_user"     int8         NOT NULL,
    "create_time"     timestamp    NOT NULL,
    "update_user"     int8         DEFAULT NULL,
    "update_time"     timestamp    DEFAULT NULL,
    "deleted"         int8         NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE INDEX IF NOT EXISTS "idx_mulan_report_dept_type" ON "mulan_task_report" ("dept_id", "report_type", "create_time");
COMMENT ON TABLE "mulan_task_report" IS '巡检报告台账表';
