-- liquibase formatted sql

-- changeset system:cleanup-removed-modules-1
-- comment 清理已下线模块（通知公告、消息中心、租户套餐、代码生成）的数据表、字段与初始化数据
DROP TABLE IF EXISTS "sys_notice_log";
DROP TABLE IF EXISTS "sys_notice";
DROP TABLE IF EXISTS "sys_message_log";
DROP TABLE IF EXISTS "sys_message";
DROP TABLE IF EXISTS "tenant_package_menu";
DROP TABLE IF EXISTS "tenant_package";
DROP TABLE IF EXISTS "gen_field_config";
DROP TABLE IF EXISTS "gen_config";

DROP INDEX IF EXISTS "idx_tenant_package_id";
ALTER TABLE "tenant" DROP COLUMN IF EXISTS "package_id";

DELETE FROM "sys_role_menu"
WHERE "menu_id" IN (1090, 1091, 1092, 1093, 1094, 1095, 1096, 3020, 3021, 3022, 3023, 3024, 3025, 9000, 9010, 9011, 9012, 9013, 9014);

DELETE FROM "sys_menu"
WHERE "id" IN (1090, 1091, 1092, 1093, 1094, 1095, 1096, 3020, 3021, 3022, 3023, 3024, 3025, 9000, 9010, 9011, 9012, 9013, 9014);

DELETE FROM "sys_dict_item" WHERE "dict_id" IN (SELECT "id" FROM "sys_dict" WHERE "code" = 'notice_type');
DELETE FROM "sys_dict" WHERE "code" = 'notice_type';

DELETE FROM "databasechangelog" WHERE "filename" LIKE '%plugin_generator.sql%';

-- changeset system:cleanup-removed-modules-2
-- comment 清理非账号密码登录（第三方登录、邮箱/手机登录）表与客户端认证配置
DROP TABLE IF EXISTS "sys_user_social";
UPDATE "sys_client" SET "auth_type" = '["ACCOUNT"]' WHERE "client_id" = 'ef51c9a3e9046c4f2ea45142c8a8344a';

-- changeset system:cleanup-removed-modules-3
-- comment 清理站点默认配置与存储配置中的 ContiNew 品牌信息
UPDATE "sys_option" SET "default_value" = '木兰低空平台' WHERE "code" = 'SITE_TITLE';
UPDATE "sys_option" SET "value" = NULL WHERE "code" = 'SITE_TITLE' AND "value" ILIKE '%continew%';
UPDATE "sys_option" SET "default_value" = '木兰低空平台管理系统' WHERE "code" = 'SITE_DESCRIPTION';
UPDATE "sys_option" SET "value" = NULL WHERE "code" = 'SITE_DESCRIPTION' AND "value" ILIKE '%continew%';
UPDATE "sys_option" SET "default_value" = 'Copyright © 2026 木兰低空平台 版权所有' WHERE "code" = 'SITE_COPYRIGHT';
UPDATE "sys_option" SET "value" = NULL WHERE "code" = 'SITE_COPYRIGHT' AND "value" ILIKE '%continew%';
UPDATE "sys_option" SET "default_value" = NULL WHERE "code" = 'MAIL_USERNAME' AND "default_value" = 'charles7c@126.com';
UPDATE "sys_storage" SET "bucket_name" = 'C:/mulan-platform/data/file/' WHERE "bucket_name" = 'C:/continew-admin/data/file/';
UPDATE "sys_storage" SET "domain" = 'http://localhost:8000/file/' WHERE "domain" = 'http://api.continew.top/file/';
