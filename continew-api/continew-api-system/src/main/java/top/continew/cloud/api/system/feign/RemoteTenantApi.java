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
import top.continew.cloud.api.system.dto.RemoteTenantDTO;
import top.continew.cloud.api.system.fallback.RemoteTenantFallbackFactory;
import top.continew.cloud.common.core.constant.CloudServiceConstants;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * 系统租户远程 Feign 接口
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@FeignClient(contextId = "remoteTenantApi", value = CloudServiceConstants.SYSTEM_SERVICE,
    fallbackFactory = RemoteTenantFallbackFactory.class)
public interface RemoteTenantApi {

    /**
     * 根据租户 ID 查询租户信息
     *
     * @param id 租户 ID
     * @return 租户信息
     */
    @GetMapping("/inner/tenant/{id}")
    CloudResult<RemoteTenantDTO> getById(@PathVariable("id") Long id);
}
