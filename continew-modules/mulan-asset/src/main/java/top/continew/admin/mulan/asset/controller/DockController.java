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

package top.continew.admin.mulan.asset.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.common.base.controller.BaseController;
import top.continew.admin.mulan.asset.model.query.DockQuery;
import top.continew.admin.mulan.asset.model.req.DockReq;
import top.continew.admin.mulan.asset.model.resp.DockCoverageResp;
import top.continew.admin.mulan.asset.model.resp.DockResp;
import top.continew.admin.mulan.asset.service.DockService;
import top.continew.starter.extension.crud.annotation.CrudRequestMapping;
import top.continew.starter.extension.crud.enums.Api;

import java.util.List;

/**
 * 机巢台账管理 API
 *
 * @author mulan
 * @since 5.0.0
 */
@Tag(name = "木兰资源台账 - 机巢 API")
@RestController
@CrudRequestMapping(value = "/mulan/asset/dock",
    api = {Api.PAGE, Api.LIST, Api.GET, Api.CREATE, Api.UPDATE, Api.BATCH_DELETE})
public class DockController
    extends BaseController<DockService, DockResp, DockResp, DockQuery, DockReq> {

    /**
     * 按目标坐标点匹配覆盖机巢（PostGIS ST_DWithin 球面距离检索）
     *
     * @param longitude 目标经度（WGS84）
     * @param latitude  目标纬度（WGS84）
     * @param dockType  可选机巢类型（FIXED / MOBILE）
     * @return 覆盖目标点的启用机巢列表（按距离升序）
     */
    @Operation(summary = "查询覆盖目标点的机巢", description = "基于 PostGIS ST_DWithin 按服务半径匹配目标点位，按球面距离升序返回")
    @SaCheckPermission("mulan:asset:dock:list")
    @GetMapping("/covering")
    public List<DockCoverageResp> listCoveringDocks(@Parameter(description = "目标经度（WGS84）",
        required = true) @RequestParam Double longitude,
        @Parameter(description = "目标纬度（WGS84）",
            required = true) @RequestParam Double latitude,
        @Parameter(description = "可选机巢类型（FIXED / MOBILE）") @RequestParam(
            required = false) String dockType) {
        return baseService.listCoveringDocks(longitude, latitude, dockType);
    }
}
