-- liquibase formatted sql
-- changeset continew-cloud:chat_1
CREATE TABLE ai_conversation (
    id UUID PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    title VARCHAR(80) NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ai_owner ON ai_conversation(tenant_id,user_id,updated_at DESC);

-- 用量与正文分开保存，删除对话不会返还已消费的额度。
CREATE TABLE ai_usage_log (
    id UUID PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    conversation_id UUID NOT NULL,
    model VARCHAR(256) NOT NULL,
    started_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    day DATE NOT NULL DEFAULT (now() AT TIME ZONE 'Asia/Shanghai')::date,
    state VARCHAR(16) NOT NULL DEFAULT 'pending',
    tokens BIGINT NOT NULL,
    estimated BOOLEAN NOT NULL DEFAULT true
);
CREATE INDEX ai_daily ON ai_usage_log(tenant_id,day,user_id);
CREATE INDEX ai_pending ON ai_usage_log(tenant_id,started_at) WHERE state='pending';

CREATE TABLE ai_message (
    id UUID PRIMARY KEY REFERENCES ai_usage_log(id),
    conversation_id UUID NOT NULL REFERENCES ai_conversation(id) ON DELETE CASCADE,
    question TEXT NOT NULL,
    answer TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX ai_history ON ai_message(conversation_id,created_at DESC);
