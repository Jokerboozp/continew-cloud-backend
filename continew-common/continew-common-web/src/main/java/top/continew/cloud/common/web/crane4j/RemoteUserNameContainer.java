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

package top.continew.cloud.common.web.crane4j;

import cn.crane4j.core.container.Container;
import cn.hutool.core.collection.CollUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import top.continew.cloud.api.system.feign.RemoteUserApi;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 跨服务用户姓名 Crane4j 批量填充容器
 *
 * <p>采用 Caffeine 本地短缓存（默认 60s）+ {@code POST /inner/user/names} 批量 Feign，
 * 确保 100 条分页数据最多触发 1 次批量远程调用，杜绝循环 N+1。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
public class RemoteUserNameContainer implements Container<Long> {

    private final RemoteUserApi remoteUserApi;
    private final Cache<Long, String> localCache;

    /**
     * 构造远程用户姓名容器
     *
     * @param remoteUserApi 远程用户 Feign 客户端
     * @param ttlSeconds    本地缓存过期时间（秒）
     * @param maxSize       本地缓存最大容量
     */
    public RemoteUserNameContainer(RemoteUserApi remoteUserApi, long ttlSeconds, long maxSize) {
        this.remoteUserApi = remoteUserApi;
        this.localCache = Caffeine.newBuilder()
            .expireAfterWrite(Duration.ofSeconds(ttlSeconds))
            .maximumSize(maxSize)
            .build();
    }

    @Override
    public String getNamespace() {
        return CloudServiceConstants.CONTAINER_REMOTE_USER_NAME;
    }

    @Override
    public Map<Long, ?> get(Collection<Long> keys) {
        if (CollUtil.isEmpty(keys)) {
            return Collections.emptyMap();
        }
        Map<Long, String> result = new HashMap<>(keys.size());
        Set<Long> missingIds = new HashSet<>();
        for (Long key : keys) {
            if (key == null) {
                continue;
            }
            String cached = localCache.getIfPresent(key);
            if (cached != null) {
                result.put(key, cached);
            } else {
                missingIds.add(key);
            }
        }
        if (!missingIds.isEmpty()) {
            try {
                CloudResult<Map<Long, String>> remoteResp =
                    remoteUserApi.listNicknamesByIds(missingIds);
                if (remoteResp != null && remoteResp.isSuccess() && remoteResp.getData() != null) {
                    remoteResp.getData().forEach((id, name) -> {
                        if (id != null && name != null) {
                            localCache.put(id, name);
                            result.put(id, name);
                        }
                    });
                }
            } catch (Exception ex) {
                log.warn("批量查询远程用户昵称失败，ids={}，err={}", missingIds, ex.getMessage());
            }
        }
        return result;
    }
}
