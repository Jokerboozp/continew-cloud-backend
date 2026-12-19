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

package top.continew.admin.mulan.task.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.mulan.task.model.entity.OrderSortieDO;
import top.continew.admin.mulan.task.service.OrderSortieService;

import java.util.List;

/**
 * 飞行架次台账 API（骨架）
 *
 * @author mulan
 * @since 4.2.0
 */
@Tag(name = "木兰任务调度 - 飞行架次 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/mulan/sorties")
public class OrderSortieController {

    private final OrderSortieService orderSortieService;

    /**
     * 查询飞行架次列表（骨架占位）
     *
     * @return 架次列表
     */
    @Operation(summary = "查询飞行架次列表", description = "骨架接口：后续接入权威三维里程、滞空时长与过程回放聚合")
    @SaCheckPermission("mulan:sortie:list")
    @GetMapping
    public List<OrderSortieDO> list() {
        return orderSortieService.list();
    }
}
