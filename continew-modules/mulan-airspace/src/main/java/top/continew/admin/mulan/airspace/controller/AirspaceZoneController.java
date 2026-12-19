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

package top.continew.admin.mulan.airspace.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.mulan.airspace.model.entity.AirspaceZoneDO;
import top.continew.admin.mulan.airspace.service.AirspaceZoneService;

import java.util.List;

/**
 * 空域与电子围栏管理 API（骨架）
 *
 * @author mulan
 * @since 4.2.0
 */
@Tag(name = "木兰空域监管 - 空域与围栏 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/mulan/airspace/zones")
public class AirspaceZoneController {

    private final AirspaceZoneService airspaceZoneService;

    /**
     * 查询空域与电子围栏列表（骨架占位）
     *
     * @return 空域列表
     */
    @Operation(summary = "查询空域列表", description = "骨架接口：后续接入 PostGIS 视口相交查询、双高程围栏判定与大疆硬件飞行区同步")
    @SaCheckPermission("mulan:airspace:zone:list")
    @GetMapping
    public List<AirspaceZoneDO> list() {
        return airspaceZoneService.list();
    }
}
