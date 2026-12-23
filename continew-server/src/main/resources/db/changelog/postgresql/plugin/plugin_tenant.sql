-- liquibase formatted sql

-- changeset 小熊:1
-- validCheckSum: 9:795666e0d34ed42393c34aa8c088203c
-- comment 初始化租户插件数据表
-- 初始化表结构
CREATE TABLE IF NOT EXISTS "tenant" (
    "id"             int8         NOT NULL,
    "name"           varchar(30)  NOT NULL,
    "code"           varchar(30)  NOT NULL,
    "domain"         varchar(255) DEFAULT NULL,
    "expire_time"    timestamp    DEFAULT NULL,
    "description"    varchar(200) DEFAULT NULL,
    "status"         int2         NOT NULL DEFAULT 1,
    "admin_user"     int8         DEFAULT NULL,
    "admin_username" varchar(64)  DEFAULT NULL,
    "create_user"    int8         NOT NULL,
    "create_time"    timestamp    NOT NULL,
    "update_user"    int8         DEFAULT NULL,
    "update_time"    timestamp    DEFAULT NULL,
    "deleted"        int8         NOT NULL DEFAULT 0,
    PRIMARY KEY ("id")
);
CREATE UNIQUE INDEX "uk_tenant_code"  ON "tenant" ("code", "deleted");
CREATE INDEX "idx_tenant_admin_user"  ON "tenant" ("admin_user");
CREATE INDEX "idx_tenant_create_user" ON "tenant" ("create_user");
CREATE INDEX "idx_tenant_update_user" ON "tenant" ("update_user");
CREATE INDEX "idx_tenant_deleted"     ON "tenant" ("deleted");
COMMENT ON COLUMN "tenant"."id"             IS 'ID';
COMMENT ON COLUMN "tenant"."name"           IS '名称';
COMMENT ON COLUMN "tenant"."code"           IS '编码';
COMMENT ON COLUMN "tenant"."domain"         IS '域名';
COMMENT ON COLUMN "tenant"."expire_time"    IS '过期时间';
COMMENT ON COLUMN "tenant"."description"    IS '描述';
COMMENT ON COLUMN "tenant"."status"         IS '状态（1：启用；2：禁用）';
COMMENT ON COLUMN "tenant"."admin_user"     IS '管理员用户';
COMMENT ON COLUMN "tenant"."admin_username" IS '管理员用户名';
COMMENT ON COLUMN "tenant"."create_user"    IS '创建人';
COMMENT ON COLUMN "tenant"."create_time"    IS '创建时间';
COMMENT ON COLUMN "tenant"."update_user"    IS '修改人';
COMMENT ON COLUMN "tenant"."update_time"    IS '修改时间';
COMMENT ON COLUMN "tenant"."deleted"        IS '是否已删除（0：否；id：是）';
COMMENT ON TABLE "tenant" IS '租户表';

-- 为已有表增加租户字段
ALTER TABLE "sys_dept" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_dept"."tenant_id" IS '租户ID';
CREATE INDEX "idx_dept_tenant_id" ON "sys_dept" ("tenant_id");

ALTER TABLE "sys_role" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_role"."tenant_id" IS '租户ID';
CREATE INDEX "idx_role_tenant_id" ON "sys_role" ("tenant_id");

ALTER TABLE "sys_user" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_user"."tenant_id" IS '租户ID';
CREATE INDEX "idx_user_tenant_id" ON "sys_user" ("tenant_id");

ALTER TABLE "sys_user_password_history" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_user_password_history"."tenant_id" IS '租户ID';
CREATE INDEX "idx_uph_tenant_id" ON "sys_user_password_history" ("tenant_id");

ALTER TABLE "sys_user_role" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_user_role"."tenant_id" IS '租户ID';
CREATE INDEX "idx_user_role_tenant_id" ON "sys_user_role" ("tenant_id");

ALTER TABLE "sys_role_menu" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_role_menu"."tenant_id" IS '租户ID';
CREATE INDEX "idx_role_menu_tenant_id" ON "sys_role_menu" ("tenant_id");

ALTER TABLE "sys_role_dept" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_role_dept"."tenant_id" IS '租户ID';
CREATE INDEX "idx_role_dept_tenant_id" ON "sys_role_dept" ("tenant_id");

ALTER TABLE "sys_log" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_log"."tenant_id" IS '租户ID';
CREATE INDEX "idx_log_tenant_id" ON "sys_log" ("tenant_id");

ALTER TABLE "sys_file" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_file"."tenant_id" IS '租户ID';
CREATE INDEX "idx_file_tenant_id" ON "sys_file" ("tenant_id");

ALTER TABLE "sys_app" ADD COLUMN "tenant_id" int8 NOT NULL DEFAULT 0;
COMMENT ON COLUMN "sys_app"."tenant_id" IS '租户ID';
CREATE INDEX "idx_app_tenant_id" ON "sys_app" ("tenant_id");

-- 调整唯一索引
DROP INDEX IF EXISTS "uk_dept_name_parent_id";
CREATE UNIQUE INDEX "uk_dept_name_parent_id" ON "sys_dept" ("name", "parent_id", "deleted", "tenant_id");

DROP INDEX IF EXISTS "uk_role_name", "uk_role_code";
CREATE UNIQUE INDEX "uk_role_name" ON "sys_role" ("name", "deleted", "tenant_id");
CREATE UNIQUE INDEX "uk_role_code" ON "sys_role" ("code", "deleted", "tenant_id");

DROP INDEX IF EXISTS "uk_user_username", "uk_user_email", "uk_user_phone";
CREATE UNIQUE INDEX "uk_user_username" ON "sys_user" ("username", "deleted", "tenant_id");
CREATE UNIQUE INDEX "uk_user_email" ON "sys_user" ("email", "deleted", "tenant_id");
CREATE UNIQUE INDEX "uk_user_phone" ON "sys_user" ("phone", "deleted", "tenant_id");

DROP INDEX IF EXISTS "uk_app_access_key";
CREATE UNIQUE INDEX "uk_app_access_key" ON "sys_app" ("access_key", "deleted", "tenant_id");

-- 初始化默认菜单
INSERT INTO "sys_menu" ("id", "title", "parent_id", "type", "path", "name", "component", "redirect", "icon", "is_external", "is_cache", "is_hidden", "permission", "sort", "status", "create_user", "create_time")
VALUES
(3000, '租户管理', 0, 1, '/tenant', 'Tenant', 'Layout', '/tenant/management', 'user-group', false, false, false, NULL, 6, 1, 1, NOW()),

(3010, '租户管理', 3000, 2, '/tenant/management', 'TenantManagement', 'tenant/management/index', NULL, 'user-group', false, false, false, NULL, 1, 1, 1, NOW()),
(3011, '列表', 3010, 3, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'tenant:management:list', 1, 1, 1, NOW()),
(3012, '详情', 3010, 3, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'tenant:management:get', 2, 1, 1, NOW()),
(3013, '新增', 3010, 3, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'tenant:management:create', 3, 1, 1, NOW()),
(3014, '修改', 3010, 3, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'tenant:management:update', 4, 1, 1, NOW()),
(3015, '删除', 3010, 3, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'tenant:management:delete', 5, 1, 1, NOW()),
(3016, '修改租户管理员密码', 3010, 3, NULL, NULL, NULL, NULL, NULL, false, false, false, 'tenant:management:updateAdminUserPwd', 6, 1, 1, NOW());

-- changeset luoqiz:2
-- comment 调整租户关联表主键及用户角色唯一索引
DROP INDEX IF EXISTS "idx_user_role_tenant_id";
DROP INDEX IF EXISTS "idx_role_menu_tenant_id";
DROP INDEX IF EXISTS "idx_role_dept_tenant_id";

ALTER TABLE "sys_role_menu"
    DROP CONSTRAINT "sys_role_menu_pkey",
    ADD CONSTRAINT "sys_role_menu_pkey" PRIMARY KEY ("tenant_id", "role_id", "menu_id");
ALTER TABLE "sys_role_dept"
    DROP CONSTRAINT "sys_role_dept_pkey",
    ADD CONSTRAINT "sys_role_dept_pkey" PRIMARY KEY ("tenant_id", "role_id", "dept_id");

DROP INDEX IF EXISTS "uk_user_id_role_id";
CREATE UNIQUE INDEX "uk_user_id_role_id" ON "sys_user_role" ("tenant_id", "user_id", "role_id");

