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

package top.continew.cloud.api.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import top.continew.cloud.api.biz.dto.BizDemoDTO;
import top.continew.cloud.api.biz.fallback.RemoteBizDemoFallbackFactory;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * 核心业务模板远程 Feign 接口
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@FeignClient(contextId = "remoteBizDemoApi", value = CloudServiceConstants.BIZ_CORE_SERVICE,
    fallbackFactory = RemoteBizDemoFallbackFactory.class)
public interface RemoteBizDemoApi {

    /**
     * 根据 ID 查询业务示例信息
     *
     * @param id 主键 ID
     * @return 业务示例 DTO
     */
    @GetMapping("/inner/biz/demo/{id}")
    CloudResult<BizDemoDTO> getById(@PathVariable("id") Long id);
}
