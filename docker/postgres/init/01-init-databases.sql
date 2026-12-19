-- 初始化 ContiNew Cloud 双库（系统底座库 + 业务模板库）
SELECT 'CREATE DATABASE continew_system'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'continew_system')\gexec

SELECT 'CREATE DATABASE continew_biz'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'continew_biz')\gexec
