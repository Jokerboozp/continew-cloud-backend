-- liquibase formatted sql

-- changeset mulan-airspace:1
-- comment 启用 PostGIS 空间地理扩展（mulan_airspace 独立库）
CREATE EXTENSION IF NOT EXISTS postgis;

-- changeset mulan-airspace:2
-- comment 空域与围栏监管域（mulan-airspace）：空域/电子围栏、空域审批、空域告警、按月分区遥测轨迹表
CREATE TABLE IF NOT EXISTS "mulan_airspace_zone" (
    "id"              int8                     NOT NULL,
    "tenant_id"       int8                     NOT NULL DEFAULT 0,
    "dept_id"         int8                     NOT NULL DEFAULT 0,
    "zone_code"       varchar(64)              NOT NULL,
    "zone_name"       varchar(128)             NOT NULL,
    "zone_type"       varchar(32)              NOT NULL,
    "source_type"     varchar(24)              NOT NULL DEFAULT 'CUSTOM',
    "geom"            geometry(Geometry, 4326) DEFAULT NULL,
    "lower_alt_m"     double precision         NOT NULL DEFAULT 0,
    "upper_alt_m"     double precision         NOT NULL DEFAULT 120,
    "alt_mode"        varchar(16)              NOT NULL DEFAULT 'AGL',
    "enter_alert"     bool                     NOT NULL DEFAULT true,
    "leave_alert"     bool                     NOT NULL DEFAULT false,
    "fh_area_id"      varchar(64)              DEFAULT NULL,
    "fh_sync_status"  int2                     NOT NULL DEFAULT 0,
    "fh_sync_time"    timestamp                DEFAULT NULL,
    "effective_start" timestamp                DEFAULT NULL,
    "effective_end"   timestamp                DEFAULT NULL,
    "status"          int2                     NOT NULL DEFAULT 1,
    "description"     varchar(500)             DEFAULT NULL,
    "create_user"     int8                     NOT NULL,
    "create_time"     timestamp                NOT NULL,
    "update_user"     int8                     DEFAULT NULL,
    "update_time"     timestamp                DEFAULT NULL,
    "deleted"         int8                     NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_zone_code" ON "mulan_airspace_zone" ("tenant_id", "zone_code", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_zone_fh_area"    ON "mulan_airspace_zone" ("fh_area_id");
CREATE INDEX IF NOT EXISTS "idx_mulan_zone_geom"       ON "mulan_airspace_zone" USING GIST ("geom");
COMMENT ON TABLE "mulan_airspace_zone" IS '空域与电子围栏表（PostGIS 空间索引 + 大疆硬件飞行区同步）';

CREATE TABLE IF NOT EXISTS "mulan_airspace_approval" (
    "id"              int8                     NOT NULL,
    "tenant_id"       int8                     NOT NULL DEFAULT 0,
    "dept_id"         int8                     NOT NULL DEFAULT 0,
    "approval_code"   varchar(64)              NOT NULL,
    "task_id"         int8                     DEFAULT NULL,
    "applicant_id"    int8                     NOT NULL,
    "drone_id"        int8                     DEFAULT NULL,
    "pilot_id"        int8                     DEFAULT NULL,
    "apply_geom"      geometry(Geometry, 4326) DEFAULT NULL,
    "lower_alt_m"     double precision         NOT NULL DEFAULT 0,
    "upper_alt_m"     double precision         NOT NULL DEFAULT 120,
    "plan_start_time" timestamp                NOT NULL,
    "plan_end_time"   timestamp                NOT NULL,
    "approval_status" varchar(24)              NOT NULL DEFAULT 'PENDING',
    "reviewer_id"     int8                     DEFAULT NULL,
    "review_comment"  varchar(500)             DEFAULT NULL,
    "reviewed_at"     timestamp                DEFAULT NULL,
    "create_user"     int8                     NOT NULL,
    "create_time"     timestamp                NOT NULL,
    "update_user"     int8                     DEFAULT NULL,
    "update_time"     timestamp                DEFAULT NULL,
    "deleted"         int8                     NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_approval_code" ON "mulan_airspace_approval" ("tenant_id", "approval_code", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_approval_task"       ON "mulan_airspace_approval" ("task_id");
CREATE INDEX IF NOT EXISTS "idx_mulan_approval_geom"       ON "mulan_airspace_approval" USING GIST ("apply_geom");
COMMENT ON TABLE "mulan_airspace_approval" IS '空域飞行计划审批表';

CREATE TABLE IF NOT EXISTS "mulan_airspace_alarm" (
    "id"              int8                   NOT NULL,
    "tenant_id"       int8                   NOT NULL DEFAULT 0,
    "dept_id"         int8                   NOT NULL DEFAULT 0,
    "alarm_code"      varchar(64)            NOT NULL,
    "alarm_type"      varchar(32)            NOT NULL,
    "zone_id"         int8                   DEFAULT NULL,
    "drone_code"      varchar(64)            NOT NULL,
    "peer_drone_code" varchar(64)            DEFAULT NULL,
    "sortie_id"       int8                   DEFAULT NULL,
    "location"        geometry(PointZ, 4326) DEFAULT NULL,
    "distance_3d_m"   double precision       DEFAULT NULL,
    "severity"        int2                   NOT NULL DEFAULT 2,
    "alarm_message"   varchar(500)           NOT NULL,
    "handled"         bool                   NOT NULL DEFAULT false,
    "handled_by"      int8                   DEFAULT NULL,
    "handled_at"      timestamp              DEFAULT NULL,
    "create_user"     int8                   NOT NULL,
    "create_time"     timestamp              NOT NULL,
    "update_user"     int8                   DEFAULT NULL,
    "update_time"     timestamp              DEFAULT NULL,
    "deleted"         int8                   NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE INDEX IF NOT EXISTS "idx_mulan_air_alarm_dept_time" ON "mulan_airspace_alarm" ("dept_id", "create_time");
CREATE INDEX IF NOT EXISTS "idx_mulan_air_alarm_drone"     ON "mulan_airspace_alarm" ("drone_code", "create_time");
CREATE INDEX IF NOT EXISTS "idx_mulan_air_alarm_location"  ON "mulan_airspace_alarm" USING GIST ("location");
COMMENT ON TABLE "mulan_airspace_alarm" IS '空域安全告警表（禁飞闯入、电子围栏、双机防碰撞）';

-- 高频遥测轨迹表：PostgreSQL 原生 RANGE 分区（按 sample_time_ms 毫秒时间戳），彻底解决单表膨胀
CREATE TABLE IF NOT EXISTS "mulan_flight_telemetry" (
    "id"                 int8                   NOT NULL,
    "tenant_id"          int8                   NOT NULL DEFAULT 0,
    "dept_id"            int8                   NOT NULL DEFAULT 0,
    "drone_id"           int8                   DEFAULT NULL,
    "drone_code"         varchar(64)            NOT NULL,
    "order_id"           int8                   DEFAULT NULL,
    "sortie_id"          int8                   DEFAULT NULL,
    "data_source"        varchar(24)            NOT NULL DEFAULT 'DJI_CLOUD_V2',
    "is_primary"         bool                   NOT NULL DEFAULT true,
    "source_session_id"  int8                   NOT NULL,
    "seq_no"             int4                   NOT NULL,
    "sample_time_ms"     int8                   NOT NULL,
    "geom"               geometry(PointZ, 4326) NOT NULL,
    "altitude_asl_m"     double precision       DEFAULT NULL,
    "altitude_ellip_m"   double precision       DEFAULT NULL,
    "altitude_rel_m"     double precision       DEFAULT NULL,
    "speed_horizontal_m" double precision       DEFAULT NULL,
    "speed_vertical_m"   double precision       DEFAULT NULL,
    "azimuth_deg"        double precision       DEFAULT NULL,
    "pitch_deg"          double precision       DEFAULT NULL,
    "roll_deg"           double precision       DEFAULT NULL,
    "battery_pct"        double precision       DEFAULT NULL,
    "is_flying"          bool                   NOT NULL DEFAULT true,
    "create_time"        timestamp              NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY ("id", "sample_time_ms")
) PARTITION BY RANGE ("sample_time_ms");

CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_telemetry_session_seq"
    ON "mulan_flight_telemetry" ("data_source", "source_session_id", "seq_no", "sample_time_ms");
CREATE INDEX IF NOT EXISTS "idx_mulan_telemetry_sortie_time"
    ON "mulan_flight_telemetry" ("sortie_id", "is_primary", "sample_time_ms");
CREATE INDEX IF NOT EXISTS "idx_mulan_telemetry_drone_time"
    ON "mulan_flight_telemetry" ("drone_code", "sample_time_ms");
CREATE INDEX IF NOT EXISTS "idx_mulan_telemetry_geom"
    ON "mulan_flight_telemetry" USING GIST ("geom");
COMMENT ON TABLE "mulan_flight_telemetry" IS '高频飞控遥测轨迹表（按 sample_time_ms 原生范围分区 + PostGIS PointZ）';

CREATE TABLE IF NOT EXISTS "mulan_flight_telemetry_2026_12"
    PARTITION OF "mulan_flight_telemetry"
    FOR VALUES FROM (1796083200000) TO (1798761600000);
CREATE TABLE IF NOT EXISTS "mulan_flight_telemetry_2027_01"
    PARTITION OF "mulan_flight_telemetry"
    FOR VALUES FROM (1798761600000) TO (1801440000000);
CREATE TABLE IF NOT EXISTS "mulan_flight_telemetry_default"
    PARTITION OF "mulan_flight_telemetry" DEFAULT;
