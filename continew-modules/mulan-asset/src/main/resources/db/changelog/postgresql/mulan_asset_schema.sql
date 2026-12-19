-- liquibase formatted sql

-- changeset mulan-asset:1
-- comment 启用 PostGIS 空间地理扩展（mulan_asset 独立库）
CREATE EXTENSION IF NOT EXISTS postgis;

-- changeset mulan-asset:2
-- comment 低空资源台账域（mulan-asset）：机巢、无人机、载荷、飞手、航线、空间地标
CREATE TABLE IF NOT EXISTS "mulan_dock" (
    "id"                int8                    NOT NULL,
    "tenant_id"         int8                    NOT NULL DEFAULT 0,
    "dept_id"           int8                    NOT NULL DEFAULT 0,
    "dock_sn"           varchar(64)             NOT NULL,
    "dock_name"         varchar(100)            NOT NULL,
    "dock_type"         varchar(16)             NOT NULL DEFAULT 'FIXED',
    "model_code"        varchar(64)             DEFAULT NULL,
    "fh_workspace_id"   varchar(64)             DEFAULT NULL,
    "location"          geometry(Point, 4326)   DEFAULT NULL,
    "altitude_asl_m"    double precision        DEFAULT NULL,
    "coverage_radius_m" double precision        NOT NULL DEFAULT 5000,
    "online_status"     int2                    NOT NULL DEFAULT 0,
    "status"            int2                    NOT NULL DEFAULT 1,
    "ext_json"          jsonb                   NOT NULL DEFAULT '{}'::jsonb,
    "description"       varchar(500)            DEFAULT NULL,
    "create_user"       int8                    NOT NULL,
    "create_time"       timestamp               NOT NULL,
    "update_user"       int8                    DEFAULT NULL,
    "update_time"       timestamp               DEFAULT NULL,
    "deleted"           int8                    NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_dock_sn" ON "mulan_dock" ("tenant_id", "dock_sn", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_dock_dept"     ON "mulan_dock" ("dept_id");
CREATE INDEX IF NOT EXISTS "idx_mulan_dock_location" ON "mulan_dock" USING GIST ("location");
COMMENT ON TABLE "mulan_dock" IS '机巢台账表（PostGIS 点位与服务半径）';

CREATE TABLE IF NOT EXISTS "mulan_drone" (
    "id"              int8         NOT NULL,
    "tenant_id"       int8         NOT NULL DEFAULT 0,
    "dept_id"         int8         NOT NULL DEFAULT 0,
    "drone_sn"        varchar(64)  NOT NULL,
    "drone_code"      varchar(64)  NOT NULL,
    "drone_name"      varchar(100) NOT NULL,
    "model_code"      varchar(64)  DEFAULT NULL,
    "dock_id"         int8         DEFAULT NULL,
    "pilot_id"        int8         DEFAULT NULL,
    "control_id"      varchar(64)  DEFAULT NULL,
    "fh_workspace_id" varchar(64)  DEFAULT NULL,
    "online_status"   int2         NOT NULL DEFAULT 0,
    "status"          int2         NOT NULL DEFAULT 1,
    "ext_json"        jsonb        NOT NULL DEFAULT '{}'::jsonb,
    "description"     varchar(500) DEFAULT NULL,
    "create_user"     int8         NOT NULL,
    "create_time"     timestamp    NOT NULL,
    "update_user"     int8         DEFAULT NULL,
    "update_time"     timestamp    DEFAULT NULL,
    "deleted"         int8         NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_drone_sn"   ON "mulan_drone" ("tenant_id", "drone_sn", "deleted");
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_drone_code" ON "mulan_drone" ("tenant_id", "drone_code", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_drone_dept"       ON "mulan_drone" ("dept_id");
CREATE INDEX IF NOT EXISTS "idx_mulan_drone_dock"       ON "mulan_drone" ("dock_id");
CREATE INDEX IF NOT EXISTS "idx_mulan_drone_control"    ON "mulan_drone" ("control_id");
COMMENT ON TABLE "mulan_drone" IS '无人机台账表';

CREATE TABLE IF NOT EXISTS "mulan_payload" (
    "id"           int8         NOT NULL,
    "tenant_id"    int8         NOT NULL DEFAULT 0,
    "dept_id"      int8         NOT NULL DEFAULT 0,
    "payload_sn"   varchar(64)  NOT NULL,
    "payload_name" varchar(100) NOT NULL,
    "payload_type" varchar(32)  NOT NULL,
    "drone_id"     int8         DEFAULT NULL,
    "status"       int2         NOT NULL DEFAULT 1,
    "spec_json"    jsonb        NOT NULL DEFAULT '{}'::jsonb,
    "description"  varchar(500) DEFAULT NULL,
    "create_user"  int8         NOT NULL,
    "create_time"  timestamp    NOT NULL,
    "update_user"  int8         DEFAULT NULL,
    "update_time"  timestamp    DEFAULT NULL,
    "deleted"      int8         NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_payload_sn" ON "mulan_payload" ("tenant_id", "payload_sn", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_payload_drone"    ON "mulan_payload" ("drone_id");
COMMENT ON TABLE "mulan_payload" IS '挂载载荷台账表';

CREATE TABLE IF NOT EXISTS "mulan_pilot" (
    "id"                  int8         NOT NULL,
    "tenant_id"           int8         NOT NULL DEFAULT 0,
    "dept_id"             int8         NOT NULL DEFAULT 0,
    "user_id"             int8         DEFAULT NULL,
    "pilot_name"          varchar(64)  NOT NULL,
    "license_no"          varchar(64)  DEFAULT NULL,
    "license_level"       varchar(32)  DEFAULT NULL,
    "license_expire_date" date         DEFAULT NULL,
    "phone"               varchar(32)  DEFAULT NULL,
    "status"              int2         NOT NULL DEFAULT 1,
    "description"         varchar(500) DEFAULT NULL,
    "create_user"         int8         NOT NULL,
    "create_time"         timestamp    NOT NULL,
    "update_user"         int8         DEFAULT NULL,
    "update_time"         timestamp    DEFAULT NULL,
    "deleted"             int8         NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE INDEX IF NOT EXISTS "idx_mulan_pilot_dept" ON "mulan_pilot" ("dept_id");
CREATE INDEX IF NOT EXISTS "idx_mulan_pilot_user" ON "mulan_pilot" ("user_id");
COMMENT ON TABLE "mulan_pilot" IS '飞手台账表';

CREATE TABLE IF NOT EXISTS "mulan_route" (
    "id"                     int8                         NOT NULL,
    "tenant_id"              int8                         NOT NULL DEFAULT 0,
    "dept_id"                int8                         NOT NULL DEFAULT 0,
    "route_code"             varchar(64)                  NOT NULL,
    "route_name"             varchar(128)                 NOT NULL,
    "route_source"           varchar(24)                  NOT NULL DEFAULT 'DJI_CLOUD',
    "fh_workspace_id"        varchar(64)                  DEFAULT NULL,
    "fh_wayline_id"          varchar(64)                  DEFAULT NULL,
    "kmz_object_key"         varchar(500)                 DEFAULT NULL,
    "geom"                   geometry(LineStringZ, 4326)  DEFAULT NULL,
    "waypoint_count"         int4                         NOT NULL DEFAULT 0,
    "length_m"               double precision             NOT NULL DEFAULT 0,
    "estimated_duration_sec" int4                         NOT NULL DEFAULT 0,
    "status"                 int2                         NOT NULL DEFAULT 1,
    "ext_json"               jsonb                        NOT NULL DEFAULT '{}'::jsonb,
    "description"            varchar(500)                 DEFAULT NULL,
    "create_user"            int8                         NOT NULL,
    "create_time"            timestamp                    NOT NULL,
    "update_user"            int8                         DEFAULT NULL,
    "update_time"            timestamp                    DEFAULT NULL,
    "deleted"                int8                         NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_route_code"    ON "mulan_route" ("tenant_id", "route_code", "deleted");
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_route_wayline" ON "mulan_route" ("fh_workspace_id", "fh_wayline_id", "deleted") WHERE "fh_wayline_id" IS NOT NULL;
CREATE INDEX IF NOT EXISTS "idx_mulan_route_geom"          ON "mulan_route" USING GIST ("geom");
COMMENT ON TABLE "mulan_route" IS '航线台账表（PostGIS 3D LineStringZ + 大疆 KMZ 映射）';

CREATE TABLE IF NOT EXISTS "mulan_landmark" (
    "id"              int8                     NOT NULL,
    "tenant_id"       int8                     NOT NULL DEFAULT 0,
    "dept_id"         int8                     NOT NULL DEFAULT 0,
    "landmark_code"   varchar(64)              NOT NULL,
    "landmark_name"   varchar(128)             NOT NULL,
    "category"        varchar(32)              NOT NULL,
    "geom"            geometry(Geometry, 4326) DEFAULT NULL,
    "properties_json" jsonb                    NOT NULL DEFAULT '{}'::jsonb,
    "status"          int2                     NOT NULL DEFAULT 1,
    "description"     varchar(500)             DEFAULT NULL,
    "create_user"     int8                     NOT NULL,
    "create_time"     timestamp                NOT NULL,
    "update_user"     int8                     DEFAULT NULL,
    "update_time"     timestamp                DEFAULT NULL,
    "deleted"         int8                     NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX IF NOT EXISTS "uk_mulan_landmark_code" ON "mulan_landmark" ("tenant_id", "landmark_code", "deleted");
CREATE INDEX IF NOT EXISTS "idx_mulan_landmark_geom"       ON "mulan_landmark" USING GIST ("geom");
COMMENT ON TABLE "mulan_landmark" IS '空间地标与行业对象表（河道、林区、起降点等 PostGIS 要素）';
