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

import cn.crane4j.annotation.AutoOperate;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.cloud.biz.mapper.BizDemoMapper;
import top.continew.cloud.biz.model.entity.BizDemoDO;
import top.continew.cloud.biz.model.req.BizDemoReq;
import top.continew.cloud.biz.model.resp.BizDemoResp;
import top.continew.cloud.common.core.model.CloudResult;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 核心业务模板控制器
 *
 * @author Jokerboozp
 * @since 1.0.0
 */
@Tag(name = "核心业务模板 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/biz/demo")
public class BizDemoController {

    private final BizDemoMapper bizDemoMapper;

    /**
     * 查询业务示例列表（通过 Crane4j 自动批量填充创建人昵称）
     *
     * @return 业务示例列表
     */
    @Operation(summary = "查询业务示例列表")
    @SaCheckPermission("biz:demo:list")
    @AutoOperate(type = BizDemoResp.class, on = "data")
    @GetMapping
    public CloudResult<List<BizDemoResp>> list() {
        List<BizDemoDO> list = bizDemoMapper.selectList(
            new LambdaQueryWrapper<BizDemoDO>().orderByDesc(BizDemoDO::getCreateTime));
        return CloudResult.ok(BeanUtil.copyToList(list, BizDemoResp.class));
    }

    /**
     * 新增业务示例
     *
     * @param req 请求参数
     * @return 新增主键 ID
     */
    @Operation(summary = "新增业务示例")
    @SaCheckPermission("biz:demo:create")
    @PostMapping
    public CloudResult<Long> create(@Valid @RequestBody BizDemoReq req) {
        BizDemoDO entity = new BizDemoDO();
        entity.setCode(req.getCode());
        entity.setName(req.getName());
        entity.setRemark(req.getRemark());
        entity.setStatus("1");
        entity.setCreateUser(StpUtil.isLogin() ? StpUtil.getLoginIdAsLong() : 1L);
        entity.setCreateTime(LocalDateTime.now());
        bizDemoMapper.insert(entity);
        return CloudResult.ok(entity.getId());
    }
}
