-- 初始化 ContiNew Cloud 多微服务独立库（含木兰低空平台 4 个业务库）
SELECT 'CREATE DATABASE continew_system'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'continew_system')\gexec

SELECT 'CREATE DATABASE continew_ai'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'continew_ai')\gexec

SELECT 'CREATE DATABASE continew_biz'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'continew_biz')\gexec

SELECT 'CREATE DATABASE mulan_asset'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'mulan_asset')\gexec

SELECT 'CREATE DATABASE mulan_airspace'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'mulan_airspace')\gexec

SELECT 'CREATE DATABASE mulan_task'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'mulan_task')\gexec

SELECT 'CREATE DATABASE mulan_iot'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'mulan_iot')\gexec

\c mulan_airspace
CREATE EXTENSION IF NOT EXISTS postgis;
