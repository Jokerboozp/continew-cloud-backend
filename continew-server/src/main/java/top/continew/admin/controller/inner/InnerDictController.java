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

package top.continew.admin.controller.inner;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.json.JSONUtil;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.common.api.system.DictItemApi;
import top.continew.cloud.api.system.dto.RemoteDictItemDTO;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;
import top.continew.starter.extension.crud.model.resp.LabelValueResp;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

/**
 * 内部字典查询与共享 Redis 缓存回填接口
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Hidden
@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/inner/dict")
public class InnerDictController {

    private static final Duration DICT_CACHE_TTL = Duration.ofHours(2);

    private final DictItemApi dictItemApi;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 按字典编码查询字典项，并同步刷新共享 Redis 键 {@code sys:dict:{code}}
     *
     * @param code 字典编码
     * @return 字典项列表
     */
    @GetMapping("/{code}")
    public CloudResult<List<RemoteDictItemDTO>> listByCode(@PathVariable("code") String code) {
        List<LabelValueResp> rawItems = dictItemApi.listByDictCode(code);
        if (rawItems == null || rawItems.isEmpty()) {
            return CloudResult.ok(Collections.emptyList());
        }
        List<RemoteDictItemDTO> items = rawItems.stream()
            .map(item -> new RemoteDictItemDTO(
                item.getLabel(),
                item.getValue() != null ? String.valueOf(item.getValue()) : null,
                item.getExtra() != null ? String.valueOf(item.getExtra()) : null))
            .toList();
        stringRedisTemplate.opsForValue().set(
            CloudServiceConstants.REDIS_DICT_KEY_PREFIX + code,
            JSONUtil.toJsonStr(items),
            DICT_CACHE_TTL);
        return CloudResult.ok(items);
    }
}
