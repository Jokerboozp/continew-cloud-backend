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
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.common.base.controller.BaseController;
import top.continew.admin.mulan.asset.model.query.RouteQuery;
import top.continew.admin.mulan.asset.model.req.RouteReq;
import top.continew.admin.mulan.asset.model.resp.RouteResp;
import top.continew.admin.mulan.asset.service.RouteService;
import top.continew.starter.extension.crud.annotation.CrudRequestMapping;
import top.continew.starter.extension.crud.enums.Api;

import java.util.List;

/**
 * 航线台账管理 API
 *
 * @author mulan
 * @since 5.0.0
 */
@Tag(name = "木兰资源台账 - 航线 API")
@RestController
@CrudRequestMapping(value = "/mulan/asset/route",
    api = {Api.PAGE, Api.LIST, Api.GET, Api.CREATE, Api.UPDATE, Api.BATCH_DELETE})
public class RouteController
    extends BaseController<RouteService, RouteResp, RouteResp, RouteQuery, RouteReq> {

    /**
     * 查询与目标区域多边形相交的启用航线（PostGIS ST_Intersects）
     *
     * @param regionGeoJson 区域多边形 GeoJSON 文本
     * @return 相交航线列表
     */
    @Operation(summary = "查询区域相交航线", description = "基于 PostGIS ST_Intersects 检索经过指定任务区域的启用航线")
    @SaCheckPermission("mulan:asset:route:list")
    @PostMapping("/intersecting")
    public List<RouteResp> listIntersectingRoutes(@RequestBody String regionGeoJson) {
        return baseService.listIntersectingRoutes(regionGeoJson);
    }
}
