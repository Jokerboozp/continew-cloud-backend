-- liquibase formatted sql
-- changeset continew-cloud:ai_permission_1
-- 用户管理下的按钮权限，仅显式授权的角色可用。
INSERT INTO sys_menu (id, title, parent_id, type, permission, sort, status, create_user, create_time)
VALUES (801501, 'AI 对话', 1010, 3, 'ai:chat:use', 90, 1, 1, CURRENT_TIMESTAMP);
