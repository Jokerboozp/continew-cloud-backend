/*
 * Copyright (c) 2026 Jokerboozp
 * SPDX-License-Identifier: LicenseRef-MITNC-1.0
 */

package top.continew.cloud.ai;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import top.continew.cloud.api.system.dto.AiPrincipal;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 同租户的额度预留、结算和删除串行执行。数据库锁不会跨越模型调用。
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Repository
@RequiredArgsConstructor
class ChatStore {

    private static final String TODAY = "(now() AT TIME ZONE 'Asia/Shanghai')::date";
    private final JdbcTemplate db;
    private final AiLimits limits;

    record Turn(AiPrincipal owner, UUID conversationId, UUID id, String question,
        List<Message> context, int inputEstimate, boolean created) {
    }

    record Quota(long used, long reserved, long estimated, long requests, long active,
        long dailyLimit, int concurrencyLimit) {
    }

    record Reply(UUID conversationId, String answer, long tokens, boolean estimated) {
    }

    private void lock(AiPrincipal owner) {
        db.queryForObject("SELECT pg_advisory_xact_lock(?)", Object.class, owner.tenantId());
        // 进程异常退出后回收并发槽，保守地保留未知消耗，避免重启绕过配额。
        db.update("""
            UPDATE ai_usage_log SET state='expired'
            WHERE tenant_id=? AND state='pending' AND started_at < now() - interval '3 minutes'
            """, owner.tenantId());
    }

    private void checkConversation(AiPrincipal owner, UUID id, boolean requireIdle) {
        List<Boolean> busy = db.queryForList("""
            SELECT EXISTS (SELECT 1 FROM ai_usage_log l WHERE l.conversation_id=c.id
                AND l.tenant_id=c.tenant_id AND l.state='pending')
            FROM ai_conversation c WHERE c.id=? AND c.tenant_id=? AND c.user_id=?
            """, Boolean.class, id, owner.tenantId(), owner.userId());
        if (busy.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "对话不存在");
        }
        if (requireIdle && busy.get(0)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "本轮对话尚未完成");
        }
    }

    private Quota quota(AiPrincipal owner, boolean personal) {
        // 跨午夜请求仍占用并发槽；额度归属于发起日。
        String sql =
            """
                SELECT COALESCE(sum(tokens) FILTER (WHERE today AND state IN ('done','expired','partial')),0),
                    COALESCE(sum(tokens) FILTER (WHERE today AND state='pending'),0),
                    COALESCE(sum(tokens) FILTER (WHERE today AND state IN ('done','expired','partial') AND estimated),0),
                    count(*) FILTER (WHERE today AND state='done'), count(*) FILTER (WHERE state='pending')
                FROM (SELECT tokens,estimated,state,day=%s AS today FROM ai_usage_log
                    WHERE tenant_id=? AND (day=%s OR state='pending') AND (? OR user_id=?)) totals
                """
                .formatted(TODAY, TODAY);
        return db.queryForObject(sql,
            (rs, i) -> new Quota(rs.getLong(1), rs.getLong(2), rs.getLong(3),
                rs.getLong(4), rs.getLong(5), personal ? limits.userDaily() : limits.tenantDaily(),
                personal ? limits.userConcurrency() : limits.tenantConcurrency()),
            owner.tenantId(), !personal, owner.userId());
    }

    @Transactional
    Quota usage(AiPrincipal owner) {
        lock(owner);
        return quota(owner, true);
    }

    private void ensureAvailable(Quota quota, long reserve) {
        if (quota.active() >= quota.concurrencyLimit()
            || quota.used() + quota.reserved() + reserve > quota.dailyLimit()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "个人或租户并发数或今日额度不足");
        }
    }

    static int estimate(String text) {
        return text.getBytes(StandardCharsets.UTF_8).length + 12;
    }

    @Transactional
    Turn reserve(AiPrincipal owner, UUID conversation, String question) {
        lock(owner);
        boolean created = conversation == null;
        UUID id = created ? UUID.randomUUID() : conversation;
        if (created) {
            db.update(
                "INSERT INTO ai_conversation(id,tenant_id,user_id,title) VALUES (?,?,?,left(?,60))",
                id, owner.tenantId(), owner.userId(), question);
        } else {
            checkConversation(owner, id, true);
        }
        List<Message> context = new ArrayList<>();
        int input = estimate(question);
        for (Map<String, Object> row : history(owner, id, limits.historyTurns(), 0)) {
            String prompt = (String) row.get("question");
            String answer = (String) row.get("answer");
            int size = estimate(prompt) + estimate(answer);
            if (input + size > 24000) {
                break;
            }
            input += size;
            context.add(new AssistantMessage(answer));
            context.add(new UserMessage(prompt));
        }
        Collections.reverse(context);
        context.add(new UserMessage(question));
        int reserve = input + limits.maxOutput();
        ensureAvailable(quota(owner, true), reserve);
        ensureAvailable(quota(owner, false), reserve);
        UUID request = UUID.randomUUID();
        db.update("""
            INSERT INTO ai_usage_log(id,tenant_id,user_id,conversation_id,model,tokens)
            VALUES (?,?,?,?,?,?)
            """, request, owner.tenantId(), owner.userId(), id, limits.model(), reserve);
        return new Turn(owner, id, request, question, context, input, created);
    }

    @Transactional
    Reply complete(Turn turn, String answer, long reported) {
        lock(turn.owner());
        long used = reported > 0 ? reported : turn.inputEstimate() + estimate(answer);
        int changed = db.update("""
            UPDATE ai_usage_log SET state='done',tokens=?,estimated=?
            WHERE id=? AND state='pending'
            """, used, reported <= 0, turn.id());
        if (changed != 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "对话预留已失效");
        }
        db.update("INSERT INTO ai_message(id,conversation_id,question,answer) VALUES (?,?,?,?)",
            turn.id(), turn.conversationId(), turn.question(), answer);
        db.update("UPDATE ai_conversation SET updated_at=now() WHERE id=?", turn.conversationId());
        return new Reply(turn.conversationId(), answer, used, reported <= 0);
    }

    @Transactional
    void fail(Turn turn, boolean partial) {
        lock(turn.owner());
        int changed = db.update("""
            UPDATE ai_usage_log SET state=?,tokens=CASE WHEN ? THEN tokens ELSE 0 END
            WHERE id=? AND state='pending'
            """, partial ? "partial" : "failed", partial, turn.id());
        if (changed == 1 && turn.created()) {
            db.update("DELETE FROM ai_conversation WHERE id=?", turn.conversationId());
        }
    }

    List<Map<String, Object>> conversations(AiPrincipal owner, int limit, int offset) {
        return db.queryForList("""
            SELECT id,title,updated_at AS "updatedAt" FROM ai_conversation
            WHERE tenant_id=? AND user_id=? ORDER BY updated_at DESC,id LIMIT ? OFFSET ?
            """, owner.tenantId(), owner.userId(), limit, offset);
    }

    List<Map<String, Object>> history(AiPrincipal owner, UUID id, int limit, int offset) {
        checkConversation(owner, id, false);
        return db.queryForList("""
            SELECT m.id,m.question,m.answer,m.created_at AS "createdAt",l.model,l.tokens,l.estimated
            FROM ai_message m JOIN ai_usage_log l ON m.id=l.id
            WHERE m.conversation_id=? AND l.tenant_id=? AND l.user_id=?
            ORDER BY m.created_at DESC,m.id LIMIT ? OFFSET ?
            """, id, owner.tenantId(), owner.userId(), limit, offset);
    }

    @Transactional
    void delete(AiPrincipal owner, UUID id) {
        lock(owner);
        checkConversation(owner, id, true);
        db.update("DELETE FROM ai_conversation WHERE id=? AND tenant_id=? AND user_id=?",
            id, owner.tenantId(), owner.userId());
    }
}
