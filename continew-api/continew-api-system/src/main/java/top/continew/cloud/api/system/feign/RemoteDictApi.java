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

package top.continew.cloud.api.system.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import top.continew.cloud.api.system.dto.RemoteDictItemDTO;
import top.continew.cloud.api.system.fallback.RemoteDictFallbackFactory;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

import java.util.List;

/**
 * 系统字典远程 Feign 接口（缓存未命中时的回源兜底）
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@FeignClient(contextId = "remoteDictApi", value = CloudServiceConstants.SYSTEM_SERVICE,
    fallbackFactory = RemoteDictFallbackFactory.class)
public interface RemoteDictApi {

    /**
     * 根据字典编码查询字典项列表
     *
     * @param code 字典编码
     * @return 字典项列表
     */
    @GetMapping("/inner/dict/{code}")
    CloudResult<List<RemoteDictItemDTO>> listByCode(@PathVariable("code") String code);
}
