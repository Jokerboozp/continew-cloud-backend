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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import top.continew.admin.common.base.controller.BaseController;
import top.continew.admin.mulan.asset.model.query.LandmarkQuery;
import top.continew.admin.mulan.asset.model.req.LandmarkReq;
import top.continew.admin.mulan.asset.model.resp.LandmarkCoverageClipResp;
import top.continew.admin.mulan.asset.model.resp.LandmarkResp;
import top.continew.admin.mulan.asset.service.LandmarkService;
import top.continew.starter.extension.crud.annotation.CrudRequestMapping;
import top.continew.starter.extension.crud.enums.Api;

/**
 * 空间地标与行业要素管理 API（河道、林区、起降点等）
 *
 * @author mulan
 * @since 5.0.0
 */
@Tag(name = "木兰资源台账 - 空间地标与行业要素 API")
@RestController
@CrudRequestMapping(value = "/mulan/asset/landmark",
    api = {Api.PAGE, Api.LIST, Api.GET, Api.CREATE, Api.UPDATE, Api.BATCH_DELETE})
public class LandmarkController
    extends
    BaseController<LandmarkService, LandmarkResp, LandmarkResp, LandmarkQuery, LandmarkReq> {

    /**
     * 使用机巢服务覆盖圆裁剪地标/河道/林区几何（PostGIS ST_Intersection）
     *
     * @param id     空间要素 ID
     * @param dockId 机巢 ID
     * @return 裁剪结果（含 GeoJSON）
     */
    @Operation(summary = "计算机巢对空间要素的覆盖裁剪",
        description = "基于 PostGIS ST_Intersection + 球面缓冲区计算指定机巢对河道/林区的有效覆盖区域")
    @SaCheckPermission("mulan:asset:landmark:get")
    @GetMapping("/{id}/clip-by-dock/{dockId}")
    public LandmarkCoverageClipResp clipByDockCoverage(@Parameter(description = "空间要素 ID",
        required = true) @PathVariable Long id,
        @Parameter(description = "机巢 ID",
            required = true) @PathVariable Long dockId) {
        return baseService.clipByDockCoverage(id, dockId);
    }
}
