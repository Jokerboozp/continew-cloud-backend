/*
 * Copyright (c) 2022-present Charles7c Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package top.continew.cloud.common.web.log;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import top.continew.cloud.api.system.dto.RemoteLogRecordDTO;
import top.continew.cloud.api.system.feign.RemoteLogApi;
import top.continew.starter.extension.tenant.context.TenantContextHolder;
import top.continew.starter.log.dao.LogDao;
import top.continew.starter.log.model.LogRecord;
import top.continew.starter.log.model.LogRequest;
import top.continew.starter.log.model.LogResponse;

import jakarta.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 分布式业务微服务异步批量操作日志上报实现
 *
 * <p>覆盖 ContiNew Starter 的 {@link LogDao} 扩展点，将业务服务产生的操作日志
 * 先写入有界内存队列，再由后台定时线程批量推送到 {@code continew-system} 的
 * {@code POST /inner/log/batch} 接口（后续可无侵入替换为 RabbitMQ/RocketMQ）。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
public class AsyncRemoteLogDao implements LogDao {

    private static final int HTTP_BAD_REQUEST = 400;
    private static final int STATUS_SUCCESS = 1;
    private static final int STATUS_FAILURE = 2;

    private final RemoteLogApi remoteLogApi;
    private final int batchSize;
    private final BlockingQueue<RemoteLogRecordDTO> queue;
    private final ScheduledExecutorService scheduler;

    /**
     * 构造异步批量日志上报器
     *
     * @param remoteLogApi  远程日志 Feign 客户端
     * @param batchSize     每批最大条数
     * @param queueCapacity 有界队列容量
     */
    public AsyncRemoteLogDao(RemoteLogApi remoteLogApi, int batchSize, int queueCapacity) {
        this.remoteLogApi = remoteLogApi;
        this.batchSize = Math.max(1, batchSize);
        this.queue = new LinkedBlockingQueue<>(Math.max(100, queueCapacity));
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread thread = new Thread(r, "continew-remote-log-flusher");
            thread.setDaemon(true);
            return thread;
        });
        this.scheduler.scheduleWithFixedDelay(this::flushQuietly, 2, 2, TimeUnit.SECONDS);
    }

    @Override
    public void add(LogRecord logRecord) {
        if (logRecord == null) {
            return;
        }
        RemoteLogRecordDTO dto = convert(logRecord);
        if (!queue.offer(dto)) {
            log.warn("远程操作日志队列已满，丢弃日志：{}", dto.getDescription());
        } else if (queue.size() >= batchSize) {
            scheduler.execute(this::flushQuietly);
        }
    }

    /**
     * 停机前刷新残留日志
     */
    @PreDestroy
    public void shutdown() {
        flushQuietly();
        scheduler.shutdown();
    }

    private void flushQuietly() {
        List<RemoteLogRecordDTO> batch = new ArrayList<>(batchSize);
        queue.drainTo(batch, batchSize);
        if (batch.isEmpty()) {
            return;
        }
        try {
            remoteLogApi.saveBatch(batch);
        } catch (Exception ex) {
            log.warn("批量上报操作日志至 continew-system 失败，count={}，err={}", batch.size(), ex.getMessage());
        }
    }

    private RemoteLogRecordDTO convert(LogRecord record) {
        RemoteLogRecordDTO dto = new RemoteLogRecordDTO();
        dto.setDescription(record.getDescription());
        dto.setModule(record.getModule());
        if (record.getTimeTaken() != null) {
            dto.setTimeTaken(record.getTimeTaken().toMillis());
        }
        if (record.getTimestamp() != null) {
            dto.setCreateTime(
                LocalDateTime.ofInstant(record.getTimestamp(), ZoneId.systemDefault()));
        } else {
            dto.setCreateTime(LocalDateTime.now());
        }
        dto.setTenantId(TenantContextHolder.getTenantId());
        try {
            if (StpUtil.isLogin()) {
                dto.setCreateUser(StpUtil.getLoginIdAsLong());
            }
        } catch (Exception ignored) {
            // 异步或未登录场景忽略操作人
        }
        LogRequest request = record.getRequest();
        if (request != null) {
            dto.setRequestMethod(request.getMethod());
            dto.setRequestUrl(request.getUrl() != null ? request.getUrl().toString() : null);
            dto.setRequestHeaders(JSONUtil.toJsonStr(request.getHeaders()));
            dto.setRequestBody(request.getBody());
            dto.setIp(request.getIp());
            dto.setAddress(request.getAddress());
            dto.setBrowser(request.getBrowser());
            dto.setOs(StrUtil.subBefore(request.getOs(), " or", false));
        }
        LogResponse response = record.getResponse();
        if (response != null) {
            Map<String, String> headers =
                response.getHeaders() != null ? response.getHeaders() : Collections.emptyMap();
            dto.setResponseHeaders(JSONUtil.toJsonStr(headers));
            dto.setResponseBody(response.getBody());
            Integer statusCode = response.getStatus() != null ? response.getStatus() : 500;
            dto.setStatusCode(statusCode);
            dto.setStatus(statusCode >= HTTP_BAD_REQUEST ? STATUS_FAILURE : STATUS_SUCCESS);
        } else {
            dto.setStatusCode(500);
            dto.setStatus(STATUS_FAILURE);
        }
        return dto;
    }
}
