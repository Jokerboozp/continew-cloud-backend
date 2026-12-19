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
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.tenant.mapper.TenantMapper;
import top.continew.admin.tenant.model.entity.TenantDO;
import top.continew.cloud.api.system.dto.RemoteTenantDTO;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * 内部租户信息查询接口
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Hidden
@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/inner/tenant")
public class InnerTenantController {

    private final TenantMapper tenantMapper;

    /**
     * 根据租户 ID 查询租户信息
     *
     * @param id 租户 ID
     * @return 租户 DTO
     */
    @GetMapping("/{id}")
    public CloudResult<RemoteTenantDTO> getById(@PathVariable("id") Long id) {
        TenantDO tenant = tenantMapper.selectById(id);
        if (tenant == null) {
            return CloudResult.fail("404", "租户不存在");
        }
        RemoteTenantDTO dto = new RemoteTenantDTO();
        dto.setId(tenant.getId());
        dto.setCode(tenant.getCode());
        dto.setName(tenant.getName());
        dto.setStatus(tenant.getStatus() != null ? tenant.getStatus().getValue() : null);
        return CloudResult.ok(dto);
    }
}
