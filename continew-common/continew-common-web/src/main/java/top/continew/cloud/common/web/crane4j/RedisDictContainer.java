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
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import top.continew.cloud.api.system.dto.RemoteDictItemDTO;
import top.continew.cloud.api.system.feign.RemoteDictApi;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 基于共享 Redis 的 Crane4j 字典翻译容器
 *
 * <p>优先直接读取 {@code sys:dict:{code}} 共享 Redis 缓存（1ms 内完成、零 Feign 开销），
 * 仅在缓存未命中时回源 {@link RemoteDictApi} 并回填缓存。</p>
 *
 * <p>Key 格式支持 {@code dictCode:dictValue}，返回对应字典标签。</p>
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Slf4j
@RequiredArgsConstructor
public class RedisDictContainer implements Container<String> {

    private static final Duration FALLBACK_TTL = Duration.ofMinutes(30);

    private final StringRedisTemplate stringRedisTemplate;
    private final RemoteDictApi remoteDictApi;

    @Override
    public String getNamespace() {
        return CloudServiceConstants.CONTAINER_REDIS_DICT;
    }

    @Override
    public Map<String, ?> get(Collection<String> keys) {
        if (CollUtil.isEmpty(keys)) {
            return Collections.emptyMap();
        }
        Map<String, List<RemoteDictItemDTO>> dictCache = new HashMap<>();
        Map<String, String> result = new HashMap<>(keys.size());
        for (String compositeKey : keys) {
            if (StrUtil.isBlank(compositeKey) || !compositeKey.contains(":")) {
                continue;
            }
            String dictCode = StrUtil.subBefore(compositeKey, ":", false);
            String dictValue = StrUtil.subAfter(compositeKey, ":", false);
            List<RemoteDictItemDTO> items =
                dictCache.computeIfAbsent(dictCode, this::loadDictItems);
            items.stream()
                .filter(item -> StrUtil.equals(item.getValue(), dictValue))
                .findFirst()
                .ifPresent(item -> result.put(compositeKey, item.getLabel()));
        }
        return result;
    }

    private List<RemoteDictItemDTO> loadDictItems(String dictCode) {
        String redisKey = CloudServiceConstants.REDIS_DICT_KEY_PREFIX + dictCode;
        try {
            String cachedJson = stringRedisTemplate.opsForValue().get(redisKey);
            if (StrUtil.isNotBlank(cachedJson)) {
                return JSONUtil.toList(cachedJson, RemoteDictItemDTO.class);
            }
        } catch (Exception ex) {
            log.warn("读取 Redis 字典缓存失败，key={}，err={}", redisKey, ex.getMessage());
        }
        if (remoteDictApi == null) {
            return Collections.emptyList();
        }
        try {
            CloudResult<List<RemoteDictItemDTO>> resp = remoteDictApi.listByCode(dictCode);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                List<RemoteDictItemDTO> items = resp.getData();
                stringRedisTemplate.opsForValue().set(redisKey, JSONUtil.toJsonStr(items),
                    FALLBACK_TTL);
                return items;
            }
        } catch (Exception ex) {
            log.warn("回源查询远程字典失败，code={}，err={}", dictCode, ex.getMessage());
        }
        return Collections.emptyList();
    }
}
