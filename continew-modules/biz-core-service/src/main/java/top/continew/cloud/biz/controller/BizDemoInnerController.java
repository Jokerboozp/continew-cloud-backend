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

package top.continew.cloud.biz.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.bean.BeanUtil;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.cloud.api.biz.dto.BizDemoDTO;
import top.continew.cloud.biz.mapper.BizDemoMapper;
import top.continew.cloud.biz.model.entity.BizDemoDO;
import top.continew.cloud.common.core.model.CloudResult;

/**
 * 业务示例内部 Feign 接口（仅允许 Same-Token 内部调用，网关拒绝公网转发）
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Hidden
@SaIgnore
@RestController
@RequiredArgsConstructor
@RequestMapping("/inner/biz/demo")
public class BizDemoInnerController {

    private final BizDemoMapper bizDemoMapper;

    /**
     * 根据 ID 查询业务示例详情
     *
     * @param id 主键 ID
     * @return 业务示例 DTO
     */
    @GetMapping("/{id}")
    public CloudResult<BizDemoDTO> getById(@PathVariable("id") Long id) {
        BizDemoDO entity = bizDemoMapper.selectById(id);
        if (entity == null) {
            return CloudResult.fail("404", "业务记录不存在");
        }
        return CloudResult.ok(BeanUtil.copyProperties(entity, BizDemoDTO.class));
    }
}
